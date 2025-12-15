package org.tpOne;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Web scraper for extracting paper information from ArXiv
 */
public class ArxivScraper {
    private static final String ARXIV_BASE_URL = "https://arxiv.org";
    private List<ArxivPaper> listofArxivPapers;

    public ArxivScraper() {
        this.listofArxivPapers = new ArrayList<>();
    }

    /**
     * Extracts all papers data from the ArXiv new papers page
     * @param url The URL to scrape (e.g., https://arxiv.org/list/cs/new)
     * @return List of ArxivPaper objects
     */
    public List<ArxivPaper> extractAllPapersData(String url) throws IOException {
        System.out.println("Connecting to Arxiv: " + url);

        // Connect to the URL AND GET THE HTML document
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .timeout(30000)
                .get();

        // Select all paper entries
        Elements paperElements = doc.select("dl > dd");
        Elements titleElements = doc.select("dl > dt");

        System.out.println("Found " + paperElements.size() + " pappers");

        int paperId = 1;

        for (int i = 0; i < paperElements.size(); i++) {
            Element paperElement = paperElements.get(i);
            Element titleElement = titleElements.get(i);

            try {
                // Extract paper URL and PDF link from dt element
                Element absLink = titleElement.selectFirst("a[title=Abstract]");
                Element pdfLink = titleElement.selectFirst("a[title=Download PDF]");

                if (absLink == null || pdfLink == null) {
                    continue;
                }

                String paperURL = ARXIV_BASE_URL + absLink.attr("href");
                String onlinePDFLink = ARXIV_BASE_URL + pdfLink.attr("href");

                // Extract title
                Element titleDiv = paperElement.selectFirst("div.list-title");
                String title = "";
                if (titleDiv != null) {
                    title = titleDiv.text().replace("Title:", "").trim();
                }

                // Extract authors
                Element authorsDiv = paperElement.selectFirst("div.list-authors");
                String authors = "";
                if (authorsDiv != null) {
                    authors = authorsDiv.text().replace("Authors:", "").trim();
                }

                // Extract abstract (optional field)
                Element abstractPara = paperElement.selectFirst("p.mathjax");
                String abstractText = "";
                if (abstractPara != null) {
                    abstractText = abstractPara.text().trim();
                }

                // Create ArxivPaper object
                ArxivPaper paper = new ArxivPaper(paperId++, paperURL, onlinePDFLink, title, authors, abstractText);
                listofArxivPapers.add(paper);

                System.out.println("Extracted: " + paper.getTitle().substring(0, Math.min(50, paper.getTitle().length())) + "...");

            } catch (Exception e) {
                System.err.println("Error extracting paper at index " + i + ": " + e.getMessage());
            }
        }

        System.out.println("\nTotal papers extracted: " + listofArxivPapers.size());
        return listofArxivPapers;
    }

    /**
     * Process N papers: download PDFs and extract content
     * @param n Number of papers to process
     */

    public void processNPapers(int n) {
        int count = Math.min(n, listofArxivPapers.size());
        System.out.println("\nProcessing first " + count + " pappers...");

        for(int i = 0; i < count; i++) {
            ArxivPaper paper = listofArxivPapers.get(i);
            System.out.println("\n[" + (i + 1) + "/" + count + "] Processing paper: " + paper.getPaperId());

            try {
                // Download PDF
                System.out.println("Downloading PDF...");
                paper.downloadPDF();

                // Extract content from PDF
                System.out.println("Extracting content...");
                paper.extractContentFromPDF();

                System.out.println("Successfully processed paper " + paper.getPaperId());

            } catch (Exception e) {
                System.err.println("Error processing paper " + paper.getPaperId() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("\nFinished processing " + count + " papers");
    }

    public List<ArxivPaper> getListofArxivPapers() {
        return listofArxivPapers;
    }

    public static void main(String[] args) throws IOException {
        ArxivScraper scraper = new ArxivScraper();
        List<ArxivPaper> papers = scraper.extractAllPapersData("https://arxiv.org/list/cs/new");
        scraper.processNPapers(3); // Process first 3 papers as a test
    }
}
