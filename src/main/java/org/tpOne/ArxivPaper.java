package org.tpOne;


import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.pdf.PDFParser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class ArxivPaper {
    private int paperId;
    private String paperURL;
    private String onlinePDFLink;
    private String localPDFpath;
    private String title;
    private String authors;
    private String abstractText;
    private String paperContent;


    //constructor
    public ArxivPaper(int paperId, String paperURL, String onlinePDFLink, String title, String authors, String abstractText) {
        this.paperId = paperId;
        this.paperURL = paperURL;
        this.onlinePDFLink = onlinePDFLink;
        this.title = title;
        this.authors = authors;
        this.abstractText = abstractText;
        this.localPDFpath = null;
        this.paperContent = null;
    }

    // TODO: Downloads the PDF from the online link and saves it to the local path
    public void downloadPDF() throws IOException {
        if (onlinePDFLink == null || onlinePDFLink.isEmpty()) {
            throw new IOException("Online PDF link is not set");
        }

        // Create directory if it doesn't exist
        File downloadDir = new File("downloaded_pdfs");
        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }
        // Generate local file path
        String fileName = "paper_" + paperId + ".pdf";
        this.localPDFpath = downloadDir.getPath() + File.separator + fileName;

        // Download the file
        URL url = new URL(onlinePDFLink);
        HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
        int responseCode = httpConn.getResponseCode();

        // Check if successful connection
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try(InputStream inputStream = httpConn.getInputStream();){
                FileOutputStream outputStream = new FileOutputStream(localPDFpath);
                byte[] buffer = new byte[4096];
                int bytesRead = -1;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                System.out.println("PDF downloaded to: " + localPDFpath);
            }
        } else {
            throw new IOException("Failed to download PDF. HTTP response code: " + responseCode);
        }

        httpConn.disconnect();
    }

    /**
     * Extracts text content from the downloaded PDF file using Apache Tika
     * Handles missing Unicode mappings gracefully (common in mathematical PDFs)
     */
    public void extractContentFromPDF() throws IOException, TikaException, SAXException {
        if (localPDFpath == null || localPDFpath.isEmpty()) {
            throw new IOException("Local PDF path is not set");
        }

        File pdfFile = new File(localPDFpath);
        if (!pdfFile.exists()) {
            throw new FileNotFoundException("PDF file not found at: " + localPDFpath);
        }

        // Use -1 for unlimited content length to avoid truncation
        BodyContentHandler handler = new BodyContentHandler(-1);
        Metadata metadata = new Metadata();
        ParseContext pcontext = new ParseContext();

        // Configure PDF parser to be more lenient with font issues
        PDFParser pdfparser = new PDFParser();

        try (InputStream stream = new FileInputStream(pdfFile)) {
            pdfparser.parse(stream, handler, metadata, pcontext);
            this.paperContent = handler.toString().trim();

            // Check if extraction was successful
            if (this.paperContent.isEmpty()) {
                System.out.println("Warning: Extracted content is empty for paper " + paperId);
                this.paperContent = "Content extraction failed - PDF may contain only images or unsupported fonts.";
            } else {
                // Clean up common extraction artifacts
                this.paperContent = cleanExtractedText(this.paperContent);
                System.out.println("Extracted content from PDF (" + this.paperContent.length() + " characters).");
            }
        } catch (SAXException e) {
            // Handle content size limit exceptions
            if (e.getMessage() != null && e.getMessage().contains("limit")) {
                System.out.println("Warning: PDF content exceeded size limit, partial extraction completed.");
                this.paperContent = handler.toString().trim();
            } else {
                throw e;
            }
        }
    }

    /**
     * Cleans extracted text from common PDF extraction artifacts
     */
    private String cleanExtractedText(String text) {
        if (text == null) return "";

        // Replace multiple newlines with double newline
        text = text.replaceAll("\n{3,}", "\n\n");

        // Remove excessive spaces
        text = text.replaceAll(" {2,}", " ");

        // Replace Unicode replacement character (used for missing glyphs)
        text = text.replace("\uFFFD", "");

        return text.trim();
    }

    // Getters and Setters
    public int getPaperId() {
        return paperId;
    }

    public void setPaperId(int paperId) {
        this.paperId = paperId;
    }

    public String getPaperURL() {
        return paperURL;
    }

    public void setPaperURL(String paperURL) {
        this.paperURL = paperURL;
    }

    public String getOnlinePDFLink() {
        return onlinePDFLink;
    }

    public void setOnlinePDFLink(String onlinePDFLink) {
        this.onlinePDFLink = onlinePDFLink;
    }

    public String getLocalPDFpath() {
        return localPDFpath;
    }

    public void setLocalPDFpath(String localPDFpath) {
        this.localPDFpath = localPDFpath;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        this.abstractText = abstractText;
    }

    public String getPaperContent() {
        return paperContent;
    }

    public void setPaperContent(String paperContent) {
        this.paperContent = paperContent;
    }

    @Override
    public String toString() {
        return "ArxivPaper{" +
                "paperId=" + paperId +
                ", title='" + title + '\'' +
                ", authors='" + authors + '\'' +
                ", paperURL='" + paperURL + '\'' +
                ", onlinePDFLink='" + onlinePDFLink + '\'' +
                '}';
    }
}
