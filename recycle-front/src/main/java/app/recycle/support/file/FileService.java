package app.recycle.support.file;

import app.recycle.core.enums.AcceptableFileType;
import app.recycle.core.enums.FileUploadType;
import app.recycle.core.exception.UnAcceptableFileException;
import app.recycle.support.file.dto.FileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileService {

    private final UploadFileRepository uploadFileRepository;

    @Value("${path.upload.public:${user.home}/upload/public}")
    private String publicUploadPath;

    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize; // 기본 10MB

    // 실행 가능 파일 확장자 차단 목록
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            "exe", "bat", "cmd", "sh", "ps1", "vbs", "vbe", "js", "jse",
            "wsf", "wsh", "msc", "msi", "msp", "com", "scr", "pif", "jar",
            "php", "asp", "aspx", "jsp", "cgi", "pl", "py", "rb"
    );

    public Optional<UploadFile> getFile(String id) {
        return uploadFileRepository.findById(id);
    }

    public List<UploadFile> getFilesByOwner(String ownerType, String ownerId) {
        return uploadFileRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    public List<FileResponse> getFileResponsesByOwner(String ownerType, String ownerId) {
        return getFilesByOwner(ownerType, ownerId).stream()
                .map(FileResponse::from)
                .collect(Collectors.toList());
    }

    public Map<String, String> getThumbnailUrls(String ownerType, List<String> ownerIds) {
        if (ownerIds.isEmpty()) return Collections.emptyMap();
        List<UploadFile> files = uploadFileRepository.findByOwnerTypeAndOwnerIdIn(ownerType, ownerIds);
        return files.stream()
                .filter(this::isImageFile)
                .collect(Collectors.toMap(
                        UploadFile::getOwnerId,
                        f -> "/content-disposition/inline" + f.getPath() + "/" + f.getName(),
                        (first, second) -> first
                ));
    }

    private boolean isImageFile(UploadFile file) {
        if (file.getName() == null) return false;
        String name = file.getName().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                || name.endsWith(".gif") || name.endsWith(".webp") || name.endsWith(".svg");
    }

    @Transactional
    public UploadFile save(MultipartFile file, FileUploadType type) throws IOException {
        validateFile(file);

        String id = UUID.randomUUID().toString();
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);
        String storedFilename = id + (extension.isEmpty() ? "" : "." + extension);

        // 날짜 기반 하위 디렉토리 (subPath/yyyyMM)
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String relativePath = type.getSubPath() + "/" + dateDir;

        // 저장 경로 생성
        Path uploadPath = Paths.get(publicUploadPath, relativePath);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 파일 저장
        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath);

        // 메타데이터 저장 (path는 상대경로)
        UploadFile uploadFile = new UploadFile(
                id,
                type,
                relativePath,
                storedFilename,
                originalFilename,
                file.getSize(),
                null,  // ownerType - 저장 후 syncFiles에서 설정
                null   // ownerId
        );

        return uploadFileRepository.save(uploadFile);
    }

    @Transactional
    public UploadFile save(MultipartFile file, FileUploadType type, AcceptableFileType... allowedTypes) throws IOException {
        validateFileType(file, allowedTypes);
        return save(file, type);
    }

    @Transactional
    public void syncFiles(String ownerType, String ownerId, String fileMappingId) {
        List<String> newFileIds = parseFileMappingIds(fileMappingId);

        List<UploadFile> currentFiles = uploadFileRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
        Set<String> currentFileIds = currentFiles.stream()
                .map(UploadFile::getId)
                .collect(Collectors.toSet());

        // 제거된 파일: 현재 연결되어 있지만 새 목록에 없는 파일 → soft delete
        List<String> removedIds = currentFileIds.stream()
                .filter(id -> !newFileIds.contains(id))
                .collect(Collectors.toList());
        if (!removedIds.isEmpty()) {
            String userId = getCurrentUserId();
            removedIds.forEach(id -> uploadFileRepository.softDeleteById(userId, id));
        }

        // 새로 추가된 파일: 새 목록에 있지만 현재 연결되어 있지 않은 파일 → owner 설정
        List<String> addedIds = newFileIds.stream()
                .filter(id -> !currentFileIds.contains(id))
                .collect(Collectors.toList());
        if (!addedIds.isEmpty()) {
            uploadFileRepository.updateOwner(ownerType, ownerId, addedIds);
        }
    }

    @Transactional
    public void removeFilesByOwner(String ownerType, String ownerId) {
        uploadFileRepository.softDeleteByOwner(getCurrentUserId(), ownerType, ownerId);
    }

    @Transactional
    public void remove(String id) {
        uploadFileRepository.softDeleteById(getCurrentUserId(), id);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new UnAcceptableFileException("파일이 없습니다.");
        }

        if (file.getSize() > maxFileSize) {
            throw new UnAcceptableFileException(
                    String.format("파일 크기가 너무 큽니다. 최대 %dMB까지 업로드 가능합니다.",
                            maxFileSize / 1024 / 1024));
        }

        String extension = getExtension(file.getOriginalFilename()).toLowerCase();
        if (BLOCKED_EXTENSIONS.contains(extension)) {
            log.warn("실행 가능 파일 업로드 시도 차단: {}", file.getOriginalFilename());
            throw new UnAcceptableFileException("해당 파일 형식은 업로드할 수 없습니다: " + extension);
        }

        String contentType = file.getContentType();
        if (contentType != null && (
                contentType.contains("executable") ||
                contentType.contains("x-msdownload") ||
                contentType.contains("x-msdos-program"))) {
            log.warn("실행 가능 MIME 타입 파일 업로드 시도 차단: {} ({})", file.getOriginalFilename(), contentType);
            throw new UnAcceptableFileException("해당 파일 형식은 업로드할 수 없습니다.");
        }
    }

    private void validateFileType(MultipartFile file, AcceptableFileType... allowedTypes) {
        if (allowedTypes == null || allowedTypes.length == 0) {
            return;
        }

        String extension = getExtension(file.getOriginalFilename()).toLowerCase();
        String contentType = file.getContentType();

        for (AcceptableFileType allowedType : allowedTypes) {
            if (allowedType.getExtensions().contains(extension)) {
                return;
            }
            if (contentType != null && allowedType.getMimeTypes().contains(contentType)) {
                return;
            }
        }

        log.warn("허용되지 않은 파일 타입: {} (확장자: {}, MIME: {})",
                file.getOriginalFilename(), extension, contentType);
        throw new UnAcceptableFileException("허용되지 않은 파일 형식입니다: " + extension);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    private List<String> parseFileMappingIds(String fileMappingId) {
        if (!StringUtils.hasText(fileMappingId)) {
            return Collections.emptyList();
        }
        return Arrays.stream(fileMappingId.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    private String getCurrentUserId() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
