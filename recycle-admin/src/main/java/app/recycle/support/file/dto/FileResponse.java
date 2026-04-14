package app.recycle.support.file.dto;

import app.recycle.support.file.FileUploadType;
import app.recycle.support.file.UploadFile;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileResponse {
    private String id;
    private FileUploadType type;
    private String path;
    private String name;
    private String originName;
    private Long fileLength;
    private String referURL;
    private String attachmentURL;

    public static FileResponse from(UploadFile file) {
        return FileResponse.builder()
                .id(file.getId())
                .type(file.getType())
                .path(file.getPath())
                .name(file.getName())
                .originName(file.getOriginName())
                .fileLength(file.getFileLength())
                .referURL("/content-disposition/inline" + file.getPath() + "/" + file.getName())
                .attachmentURL("/content-disposition/attachment/" + file.getId())
                .build();
    }
}
