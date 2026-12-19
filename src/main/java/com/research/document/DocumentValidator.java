package com.research.document;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.tika.Tika;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
public class DocumentValidator {

    private final LimitsProperties limitsProperties;
    private final Tika tika = new Tika();

    public record ValidatedUpload(
            SourceType sourceType,
            String mimeType,
            Long sizeBytes,
            String checksumSha256
    ){}

    public ValidatedUpload validate(MultipartFile file) throws Exception {

        if (file.isEmpty()){
            throw new Exception("Uploaded file is empty");
        }

        if (file.getSize() > limitsProperties.maxFileBytes()){
            throw new Exception("The uploaded file is too large");
        }

        if (!"pdf".equals(extensionOf(file.getOriginalFilename()))){
            throw new Exception("The uploaded file is not PDF file");
        }

        String detectedMime = detectMime(file);

        if (!"application/pdf".equals(detectedMime)){
            throw new Exception("The file`s content doesn`t match its extension");
        }

        assertReadablePdf(file);

        String checksum = sha256(file);

        return new ValidatedUpload(
                SourceType.PDF,
                detectedMime,
                file.getSize(),
                checksum
        );
    }

    private String extensionOf(String filename) {

        if (filename == null || !filename.contains(".")){
            return "";
        }
        return filename.substring(
                filename.lastIndexOf(".") + 1
        ).toLowerCase();
    }

    public String detectMime(MultipartFile file) throws Exception {
        try(InputStream in = file.getInputStream()) {
            return tika.detect(in, file.getOriginalFilename());

        }catch (IOException e){
            throw new Exception("This file is not supported");
        }
    }

    private void assertReadablePdf(MultipartFile file) throws Exception {
        try {
            byte[] bytes = file.getBytes();

            try( PDDocument document = Loader.loadPDF(bytes)) {

                if (document.isEncrypted()) {
                    throw new Exception("This pdf is password protected");
                }
                if (document.getNumberOfPages() > limitsProperties.maxPdfPages()) {
                    throw new Exception("This pdf is greater that :" + limitsProperties.maxPdfPages() + "pages"
                    );
                }
            }
        }catch (InvalidPasswordException e) {
            throw new Exception("This pdf is password protected", e);
        }catch (IOException e) {
             throw new Exception("This pdf is password protected");
         }
    }

    private String sha256(MultipartFile file) throws Exception {
        try(InputStream in = file.getInputStream()) {

            MessageDigest digest = MessageDigest.getInstance(
                    "SHA-256"
            );

            try (DigestInputStream digestInputStream = new DigestInputStream(
                    in, digest
            )){
               digestInputStream.transferTo(
                       OutputStream.nullOutputStream()
               );
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (IOException | NoSuchAlgorithmException e) {
            throw new Exception("Could not read uploaded file");
        }
    }


}
