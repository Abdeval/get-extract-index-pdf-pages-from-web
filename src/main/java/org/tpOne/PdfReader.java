package org.tpOne;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

public class PdfReader {
    public static String extractTextFromPdf(String pdfPath) throws IOException {
        File file = new File(pdfPath);
        PDDocument document = PDDocument.load(file);
        PDFTextStripper pdfStripper = new PDFTextStripper();
        String text = pdfStripper.getText(document);
        document.close();
        return text;
    }

    public static void main(String[] args) {
        try {
            String pdfPath = "src/main/resources/instructions.pdf";
            String text = extractTextFromPdf(pdfPath);
            System.out.println("=== PDF CONTENT ===");
            System.out.println(text);
        } catch (IOException e) {
            System.err.println("Error reading PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

