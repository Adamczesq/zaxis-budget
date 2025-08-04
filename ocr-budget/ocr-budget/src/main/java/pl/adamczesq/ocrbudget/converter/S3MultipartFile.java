package pl.adamczesq.ocrbudget.converter;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

public class S3MultipartFile implements MultipartFile {
    private final byte[] content;
    private final String fileName;
    private final String contentType;
    private final long size;

    public S3MultipartFile(ResponseInputStream<GetObjectResponse> s3Stream, String s3Key) throws IOException {
        this.content = s3Stream.readAllBytes();
        this.fileName = s3Key;
        this.contentType = ((GetObjectResponse)s3Stream.response()).contentType();
        this.size = ((GetObjectResponse)s3Stream.response()).contentLength();
        s3Stream.close();
    }

    public String getName() {
        return this.fileName;
    }

    public String getOriginalFilename() {
        return this.fileName;
    }

    public String getContentType() {
        return this.contentType;
    }

    public boolean isEmpty() {
        return this.content == null || this.content.length == 0;
    }

    public long getSize() {
        return this.size;
    }

    public byte[] getBytes() throws IOException {
        return this.content;
    }

    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(this.content);
    }

    public void transferTo(File dest) throws IOException, IllegalStateException {
        Files.write(dest.toPath(), this.content, new OpenOption[0]);
    }
}