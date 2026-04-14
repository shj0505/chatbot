package app.recycle.support.file;

import app.recycle.core.enums.AcceptableFileType;
import app.recycle.core.enums.FileStorageType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@Getter
@RequiredArgsConstructor
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum FileUploadType {
    OG_IMAGE(FileStorageType.LOCAL, "/ogImage", Set.of(AcceptableFileType.IMAGE)),
    EDITOR_IMAGE(FileStorageType.LOCAL, "/editorImage", Set.of(AcceptableFileType.IMAGE)),
    EXAMPLE_REP(FileStorageType.LOCAL, "/exampleBoard", Set.of(AcceptableFileType.IMAGE)),
    EXAMPLE_PUBLIC(
            FileStorageType.LOCAL,
            "/exampleBoard",
            Set.of(AcceptableFileType.IMAGE, AcceptableFileType.EXCEL, AcceptableFileType.PPT,
                    AcceptableFileType.HWP, AcceptableFileType.WORD, AcceptableFileType.CSV,
                    AcceptableFileType.TXT, AcceptableFileType.PDF, AcceptableFileType.ZIP)),
    EXAMPLE_PRIVATE(
            FileStorageType.LOCAL,
            "/exampleBoard",
            Set.of(AcceptableFileType.IMAGE, AcceptableFileType.EXCEL, AcceptableFileType.PPT,
                    AcceptableFileType.HWP, AcceptableFileType.WORD, AcceptableFileType.CSV,
                    AcceptableFileType.TXT, AcceptableFileType.PDF, AcceptableFileType.ZIP)),
    PROFILE_IMG(FileStorageType.LOCAL, "/profileImage", Set.of(AcceptableFileType.IMAGE));

    private final FileStorageType fileStorageType;
    private final String subPath;
    private final Set<AcceptableFileType> acceptableFileTypes;

    public String getName() {
        return name();
    }
}
