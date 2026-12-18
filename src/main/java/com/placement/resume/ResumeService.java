package com.placement.resume;

import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {

    public String extractText(MultipartFile file) throws IOException {

        // Convert uploaded PDF into a format PDFBox can read
        try (PDDocument document =
                Loader.loadPDF(file.getBytes())) {

            // Extract text from the PDF
            PDFTextStripper pdfStripper = new PDFTextStripper();

            return pdfStripper.getText(document);
        }
    }
}
