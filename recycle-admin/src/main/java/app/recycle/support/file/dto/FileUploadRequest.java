package app.recycle.support.file.dto;

import app.recycle.support.file.FileUploadType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FileUploadRequest {
    private FileUploadType fileUploadType;
}
