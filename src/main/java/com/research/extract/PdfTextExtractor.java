package com.research.extract;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class PdfTextExtractor {

    public ExtractionResult extract(InputStream inputStream) throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        inputStream.transferTo(buffer);
        byte[] bytes = buffer.toByteArray();

        try (PDDocument document = Loader.loadPDF(bytes)){

        }catch (InvalidPasswordException e){
            throw new IOException("Pdf is password protected", e);
        }


        return null;
    }
}
