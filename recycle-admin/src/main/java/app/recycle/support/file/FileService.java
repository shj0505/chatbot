package app.recycle.support.file;

import app.recycle.support.file.dto.FileResponse;
import lombok.RequiredArgsConstructor;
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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileService {

    private final UploadFileRepository uploadFileRepository;

    @Value("${path.upload.public:${user.home}/upload/public}")
    private String publicUploadPath;

    public Optional<UploadFile> getFile(String id) {
        return uploadFileRepository.findById(id);
    }

    public List<UploadFile> getFilesByOwner(String ownerType, String ownerId) {
        return uploadFileRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    /**
     * 리스트 화면용: 소유자 ID 목록에 대해 첫 번째 이미지 파일의 referURL을 반환
     * @return Map&lt;ownerId, referURL&gt;
     */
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

    public List<FileResponse> getFileResponsesByOwner(String ownerType, String ownerId) {
        return getFilesByOwner(ownerType, ownerId).stream()
                .map(FileResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public UploadFile save(MultipartFile file, FileUploadType type) throws IOException {
        String id = UUID.randomUUID().toString();
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String storedFilename = id + extension;

        // 날짜 기반 하위 디렉토리 (원본과 동일: subPath/yyyyMM)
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

        // 메타데이터 저장 (path는 상대경로, name은 파일명만)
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

    /**
     * 파일-소유자 동기화: 제출된 fileMappingId 기준으로 연결/해제 처리
     * - 새로 추가된 파일: ownerType/ownerId 설정
     * - 제거된 파일: soft delete
     */
    @Transactional
    public void syncFiles(String ownerType, String ownerId, String fileMappingId) {
        List<String> newFileIds = parseFileMappingIds(fileMappingId);

        // 현재 연결된 파일 목록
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

    /**
     * 소유자의 모든 파일 soft delete (게시글 삭제 시)
     */
    @Transactional
    public void removeFilesByOwner(String ownerType, String ownerId) {
        uploadFileRepository.softDeleteByOwner(getCurrentUserId(), ownerType, ownerId);
    }

    @Transactional
    public void remove(String id) {
        uploadFileRepository.softDeleteById(getCurrentUserId(), id);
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
