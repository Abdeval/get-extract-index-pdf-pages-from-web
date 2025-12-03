package org.tpOne;

import java.util.*;

/**
 * Manages indexing for all fields of ArXiv papers
 */
public class Indexer {
    private InvertedIndex titleIndex;
    private InvertedIndex authorsIndex;
    private InvertedIndex abstractIndex;
    private InvertedIndex contentIndex;

    // Store paper references
    private Map<Integer, ArxivPaper> paperMap;

    public Indexer() {
        this.titleIndex = new InvertedIndex("title");
        this.authorsIndex = new InvertedIndex("authors");
        this.abstractIndex = new InvertedIndex("abstract");
        this.contentIndex = new InvertedIndex("paperContent");
        this.paperMap = new HashMap<>();
    }

    /**
     * Index all papers from the list
     * @param papers List of ArxivPaper objects to index
     */
    public void indexAllPapers(List<ArxivPaper> papers) {
        System.out.println("\n=== Starting Indexation Process ===");

        for (ArxivPaper paper : papers) {
            indexPaper(paper);
        }

        // Print statistics
        titleIndex.printStatistics();
        authorsIndex.printStatistics();
        abstractIndex.printStatistics();
        contentIndex.printStatistics();

        System.out.println("\n=== Indexation Complete ===");
    }

    /**
     * Index a single paper across all fields
     */
    public void indexPaper(ArxivPaper paper) {
        int docId = paper.getPaperId();

        // Store paper reference
        paperMap.put(docId, paper);

        // Index each field
        if (paper.getTitle() != null && !paper.getTitle().isEmpty()) {
            titleIndex.indexDocument(docId, paper.getTitle());
        }

        if (paper.getAuthors() != null && !paper.getAuthors().isEmpty()) {
            authorsIndex.indexDocument(docId, paper.getAuthors());
        }

        if (paper.getAbstractText() != null && !paper.getAbstractText().isEmpty()) {
            abstractIndex.indexDocument(docId, paper.getAbstractText());
        }

        if (paper.getPaperContent() != null && !paper.getPaperContent().isEmpty()) {
            contentIndex.indexDocument(docId, paper.getPaperContent());
        }

        System.out.println("Indexed paper " + docId + ": " + paper.getTitle().substring(0, Math.min(50, paper.getTitle().length())));
    }

    /**
     * Activity 3: Retrieve documents from a specific field
     * @param queryTerms The search terms
     * @param field The field to search in (title, authors, abstract, paperContent)
     * @return Map of document ID to relevance score
     */
    public Map<Integer, Double> retrieve_from_field(String[] queryTerms, String field) {
        InvertedIndex index = getIndexForField(field);
        if (index == null) {
            System.err.println("Invalid field: " + field);
            return new HashMap<>();
        }

        Map<Integer, Double> scores = new HashMap<>();

        // For each query term
        for (String term : queryTerms) {
            term = term.toLowerCase().trim();
            List<PostingEntry> postingList = index.getPostingList(term);

            // For each document containing the term
            for (PostingEntry entry : postingList) {
                int docId = entry.getDocumentId();
                double tfidf = index.calculateTFIDF(term, docId);

                scores.put(docId, scores.getOrDefault(docId, 0.0) + tfidf);
            }
        }

        return scores;
    }

    /**
     * Activity 4: Simple search with field weights
     * Uses TF-IDF with field coefficients:
     * - title: 1.0
     * - authors: 1.0
     * - abstract: 0.5
     * - paperContent: 0.2
     *
     * @param queryTerms The search terms
     * @return Sorted list of document IDs by relevance
     */
    public List<SearchResult> simpleSearch(String[] queryTerms) {
        // Field weights (coefficients)
        Map<String, Double> fieldWeights = new HashMap<>();
        fieldWeights.put("title", 1.0);
        fieldWeights.put("authors", 1.0);
        fieldWeights.put("abstract", 0.5);
        fieldWeights.put("paperContent", 0.2);

        // Aggregate scores from all fields
        Map<Integer, Double> aggregatedScores = new HashMap<>();

        for (Map.Entry<String, Double> entry : fieldWeights.entrySet()) {
            String field = entry.getKey();
            double weight = entry.getValue();

            Map<Integer, Double> fieldScores = retrieve_from_field(queryTerms, field);

            for (Map.Entry<Integer, Double> scoreEntry : fieldScores.entrySet()) {
                int docId = scoreEntry.getKey();
                double score = scoreEntry.getValue() * weight;

                aggregatedScores.put(docId, aggregatedScores.getOrDefault(docId, 0.0) + score);
            }
        }

        // Convert to SearchResult list and sort
        List<SearchResult> results = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : aggregatedScores.entrySet()) {
            int docId = entry.getKey();
            double score = entry.getValue();
            ArxivPaper paper = paperMap.get(docId);
            results.add(new SearchResult(docId, score, paper));
        }

        // Sort by score (descending)
        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        return results;
    }

    /**
     * Get the appropriate index for a field name
     */
    private InvertedIndex getIndexForField(String field) {
        switch (field.toLowerCase()) {
            case "title":
                return titleIndex;
            case "authors":
                return authorsIndex;
            case "abstract":
                return abstractIndex;
            case "papercontent":
            case "content":
                return contentIndex;
            default:
                return null;
        }
    }

    // Getters
    public InvertedIndex getTitleIndex() {
        return titleIndex;
    }

    public InvertedIndex getAuthorsIndex() {
        return authorsIndex;
    }

    public InvertedIndex getAbstractIndex() {
        return abstractIndex;
    }

    public InvertedIndex getContentIndex() {
        return contentIndex;
    }

    public Map<Integer, ArxivPaper> getPaperMap() {
        return paperMap;
    }
}

