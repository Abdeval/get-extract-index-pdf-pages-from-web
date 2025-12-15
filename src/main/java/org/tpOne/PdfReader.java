package org.tpOne;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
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

    public static void extractImagesFromPdf(String pdfPath, String outputDir) throws IOException {
        File file = new File(pdfPath);
        PDDocument document = PDDocument.load(file);

        File outputFolder = new File(outputDir);
        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }

        int pageNum = 0;
        int imageNum = 0;

        for (PDPage page : document.getPages()) {
            pageNum++;
            if (page.getResources() != null && page.getResources().getXObjectNames() != null) {
                for (var name : page.getResources().getXObjectNames()) {
                    PDXObject xObject = page.getResources().getXObject(name);

                    if (xObject instanceof PDImageXObject) {
                        PDImageXObject image = (PDImageXObject) xObject;
                        BufferedImage bufferedImage = image.getImage();
                        String fileName = String.format("%s/image_page%d_%d.png", outputDir, pageNum, imageNum++);
                        ImageIO.write(bufferedImage, "PNG", new File(fileName));
                        System.out.println("Extracted image: " + fileName);
                    }
                }
            }
        }

        document.close();
        System.out.println("Total images extracted: " + imageNum);
    }

    public static void main(String[] args) {
        try {
            String pdfPath = "src/main/resources/instructions.pdf";
            String outputDir = "src/main/resources/extracted_images";

            String text = extractTextFromPdf(pdfPath);
            System.out.println("=== PDF CONTENT ===");
            System.out.println(text);

            System.out.println("\n=== EXTRACTING IMAGES ===");
            extractImagesFromPdf(pdfPath, outputDir);

        } catch (IOException e) {
            System.err.println("Error reading PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
