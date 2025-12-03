package org.tpOne;

/**
 * Represents a search result with document info and relevance score
 */
public class SearchResult {
    private int documentId;
    private double score;
    private ArxivPaper paper;

    public SearchResult(int documentId, double score, ArxivPaper paper) {
        this.documentId = documentId;
        this.score = score;
        this.paper = paper;
    }

    public int getDocumentId() {
        return documentId;
    }

    public double getScore() {
        return score;
    }

    public ArxivPaper getPaper() {
        return paper;
    }

    @Override
    public String toString() {
        return String.format("Doc ID: %d | Score: %.4f | Title: %s",
                documentId, score, paper != null ? paper.getTitle() : "N/A");
    }

    public String toDetailedString() {
        if (paper == null) {
            return toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append(String.format("Document ID: %d\n", documentId));
        sb.append(String.format("Relevance Score: %.4f\n", score));
        sb.append(String.format("Title: %s\n", paper.getTitle()));
        sb.append(String.format("Authors: %s\n", paper.getAuthors()));
        sb.append(String.format("URL: %s\n", paper.getPaperURL()));

        if (paper.getAbstractText() != null && !paper.getAbstractText().isEmpty()) {
            String abstractPreview = paper.getAbstractText().substring(0,
                    Math.min(200, paper.getAbstractText().length()));
            sb.append(String.format("Abstract: %s...\n", abstractPreview));
        }

        sb.append("===========================================\n");

        return sb.toString();
    }
}

