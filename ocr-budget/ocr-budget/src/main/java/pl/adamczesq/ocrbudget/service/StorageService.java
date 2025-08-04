package pl.adamczesq.ocrbudget.service;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;
import lombok.Generated;

import lombok.Getter;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.adamczesq.ocrbudget.config.FileStorageProperties;
import pl.adamczesq.ocrbudget.config.S3Config;
import pl.adamczesq.ocrbudget.converter.S3MultipartFile;
import pl.adamczesq.ocrbudget.model.Invoice;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.FileImageOutputStream;
import javax.imageio.stream.ImageOutputStream;

@Service
public class StorageService {
    @Getter
    private final Path fileStorageLocation;
    private final S3Client s3Client;
    private final S3Config s3Config;

    @Autowired
    public StorageService(S3Client s3Client, final S3Config s3Config, FileStorageProperties fileStorageProperties) {
        this.s3Config = s3Config;
        this.s3Client = s3Client;
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir()).toAbsolutePath().normalize();

        try {
            Files.createDirectories(fileStorageLocation);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void uploadFile(MultipartFile file, Invoice invoice) throws IOException {
        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String key = UUID.randomUUID() + extension;
        invoice.setFileKey(key);
        invoice.setImageKey(key);
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(s3Config.getBucket())
                .key(key)
                .build();
        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        if (extension.equalsIgnoreCase(".pdf")) {
            InputStream imageStream = createPreview(file);
            String imageKey = "image-" + key;
            PutObjectRequest putObjectRequestImage = PutObjectRequest.builder()
                    .bucket(s3Config.getBucket())
                    .key(imageKey)
                    .build();
            s3Client.putObject(putObjectRequestImage, RequestBody.fromInputStream(imageStream, imageStream.readAllBytes().length));
            invoice.setImageKey(imageKey);
        }

    }

    public MultipartFile downloadFile(String key) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest
                .builder()
                .bucket(s3Config.getBucket())
                .key(key)
                .build();
        return new S3MultipartFile(s3Client.getObject(getObjectRequest), key);
    }

    public void deleteFile(String key) {
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(s3Config.getBucket())
                .key(key)
                .build();
        s3Client.deleteObject(deleteObjectRequest);
    }

    public InputStream createPreview(MultipartFile file) throws IOException {
        String fileName = storeFile(file);
        if (fileName.endsWith("pdf")) {
            Path resolvedPath = getFileStorageLocation().resolve(fileName);
            try {
                File fromPDF = generateImageFromPDF(resolvedPath.toFile().toString());
                return Files.newInputStream(fromPDF.toPath());
            } catch (Exception e) {
                throw new RuntimeException("Błąd przetwarzania pliku. | File processing error.");
            }
        } else {
            return file.getInputStream();
        }
    }

    private File generateImageFromPDF(String filename) {
        File file = new File(filename);
        float compression = 0.7f;
        long maxFileSizePerPage = 524288;
        int dpi = 200;

        try (PDDocument document = Loader.loadPDF(file)) {
            long sizePerPage = Files.size(file.toPath()) / document.getNumberOfPages();
            if (sizePerPage > maxFileSizePerPage) {
                dpi = 100;
                compression = 0.5f;
            }

            PDFRenderer pdfRenderer = new PDFRenderer(document);
            BufferedImage concatImage = null;
            Graphics2D g2d = null;
            int heightCurr = 0;

            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                BufferedImage bim = pdfRenderer.renderImageWithDPI(page, dpi, ImageType.RGB);
                PDPage pdPage = document.getPage(page);
                int rotation = pdPage.getRotation();

                boolean isLandscape = pdPage.getMediaBox().getWidth() > pdPage.getMediaBox().getHeight();

                if (rotation != 0 || isLandscape) {
                    int width = bim.getWidth();
                    int height = bim.getHeight();
                    BufferedImage rotatedImage = new BufferedImage(height, width, BufferedImage.TYPE_INT_RGB); // GITARA! Dont change it!
                    Graphics2D g = rotatedImage.createGraphics();
                    AffineTransform at = new AffineTransform();
                    at.translate(height / 2.0, width / 2.0);
                    if (rotation != 0) {
                        at.rotate(Math.toRadians(rotation));
                    } else {
                        at.rotate(Math.toRadians(90));
                    }
                    at.translate(-width / 2.0, -height / 2.0);
                    g.setTransform(at);
                    g.drawImage(bim, 0, 0, null);
                    g.dispose();
                    bim = rotatedImage;
                }

                if (concatImage == null) {
                    concatImage = new BufferedImage(bim.getWidth(), bim.getHeight() * document.getNumberOfPages(), BufferedImage.TYPE_INT_RGB);
                    g2d = concatImage.createGraphics();
                }
                g2d.drawImage(bim, 0, heightCurr, null);
                heightCurr += bim.getHeight();
            }
            if (g2d != null) {
                g2d.dispose();
            }

            File fromPdf = File.createTempFile("fromPdf", ".jpg");

            try (ImageOutputStream outputStream = new FileImageOutputStream(fromPdf)) {
                ImageWriter jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
                ImageWriteParam jpgWriteParam = jpgWriter.getDefaultWriteParam();
                jpgWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                jpgWriteParam.setCompressionQuality(compression);
                jpgWriter.setOutput(outputStream);
                IIOImage outputImage = new IIOImage(Objects.requireNonNull(concatImage), null, null);
                jpgWriter.write(null, outputImage, jpgWriteParam);
                jpgWriter.dispose();
            }
            return fromPdf;
        } catch (Exception e) {
            throw new RuntimeException("PDF file processing error", e);
        }
    }

    public String storeFile(MultipartFile file) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "." + extension;
        fileName = fileName.toLowerCase();
        if (fileName.contains("..")) {
            throw new RuntimeException("Sorry! Filename contains invalid path sequence " + fileName);
        } else {
            Path targetLocation = fileStorageLocation.resolve(fileName);
            try {
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                return fileName;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}