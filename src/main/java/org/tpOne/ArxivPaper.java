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

/**
 * Represents an ArXiv paper with its metadata and content
 */
public class ArxivPaper {
    private int paperId;
    private String paperURL;
    private String onlinePDFLink;
    private String localPDFpath;
    private String title;
    private String authors;
    private String abstractText;
    private String paperContent;

    // Constructor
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

    /**
     * Downloads the PDF file from the online link to local storage
     */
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
            try (InputStream inputStream = httpConn.getInputStream();
                 FileOutputStream outputStream = new FileOutputStream(localPDFpath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                System.out.println("PDF downloaded successfully: " + fileName);
            }
        } else {
            throw new IOException("Failed to download PDF. HTTP response code: " + responseCode);
        }

        httpConn.disconnect();
    }

    /**
     * Extracts text content from the downloaded PDF file using Apache Tika
     */
    public void extractContentfromPDF() throws IOException, TikaException, SAXException {
        if (localPDFpath == null || localPDFpath.isEmpty()) {
            throw new IOException("Local PDF path is not set. Please download the PDF first.");
        }

        File pdfFile = new File(localPDFpath);
        if (!pdfFile.exists()) {
            throw new IOException("PDF file not found at: " + localPDFpath);
        }

        try (InputStream stream = new FileInputStream(pdfFile)) {
            // Create a handler to receive the parsed content
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 means no limit on content size
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();

            // Create PDF parser
            PDFParser pdfParser = new PDFParser();
            pdfParser.parse(stream, handler, metadata, context);

            // Extract the text content
            this.paperContent = handler.toString();
            System.out.println("Content extracted from PDF: " + localPDFpath);
        }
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

