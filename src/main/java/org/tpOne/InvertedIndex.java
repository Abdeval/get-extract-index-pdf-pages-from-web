package org.tpOne;

import java.util.*;

/**
 * Represents a posting list entry for a term
 */
class PostingEntry {
    private int documentId;
    private int termFrequency;
    private List<Integer> positions;

    public PostingEntry(int documentId) {
        this.documentId = documentId;
        this.termFrequency = 0;
        this.positions = new ArrayList<>();
    }

    public void addPosition(int position) {
        positions.add(position);
        termFrequency++;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getTermFrequency() {
        return termFrequency;
    }

    public List<Integer> getPositions() {
        return positions;
    }
}

/**
 * Inverted Index implementation for a specific field
 */
public class InvertedIndex {
    private String fieldName;
    // Lexicon: term -> term info
    private Map<String, Integer> lexicon; // term -> term ID
    private Map<Integer, String> inverseLexicon; // term ID -> term

    // Posting lists: term -> list of documents containing the term
    private Map<String, List<PostingEntry>> postingLists;

    // Document index: document ID -> document length (number of terms)
    private Map<Integer, Integer> docIndex;

    // Statistics
    private int totalDocuments;
    private int termIdCounter;

    public InvertedIndex(String fieldName) {
        this.fieldName = fieldName;
        this.lexicon = new HashMap<>();
        this.inverseLexicon = new HashMap<>();
        this.postingLists = new HashMap<>();
        this.docIndex = new HashMap<>();
        this.totalDocuments = 0;
        this.termIdCounter = 0;
    }

    /**
     * Index a document (add its terms to the inverted index)
     * @param documentId The document ID
     * @param content The content to index
     */
    public void indexDocument(int documentId, String content) {
        if (content == null || content.isEmpty()) {
            return;
        }

        // Tokenize and normalize the content
        List<String> tokens = tokenize(content);

        // Update document length
        docIndex.put(documentId, tokens.size());
        totalDocuments++;

        // Track term positions in the document
        int position = 0;

        for (String token : tokens) {
            // Add term to lexicon if not exists
            if (!lexicon.containsKey(token)) {
                lexicon.put(token, termIdCounter);
                inverseLexicon.put(termIdCounter, token);
                termIdCounter++;
                postingLists.put(token, new ArrayList<>());
            }

            // Get or create posting list for this term
            List<PostingEntry> postingList = postingLists.get(token);

            // Find or create posting entry for this document
            PostingEntry entry = null;
            for (PostingEntry pe : postingList) {
                if (pe.getDocumentId() == documentId) {
                    entry = pe;
                    break;
                }
            }

            if (entry == null) {
                entry = new PostingEntry(documentId);
                postingList.add(entry);
            }

            entry.addPosition(position);
            position++;
        }
    }

    /**
     * Tokenize and normalize text
     */
    private List<String> tokenize(String text) {
        // Convert to lowercase and split by non-alphanumeric characters
        String[] tokens = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+");

        List<String> result = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isEmpty() && token.length() > 2) { // Filter out very short tokens
                result.add(token);
            }
        }
        return result;
    }

    /**
     * Get posting list for a term
     */
    public List<PostingEntry> getPostingList(String term) {
        term = term.toLowerCase();
        return postingLists.getOrDefault(term, new ArrayList<>());
    }

    /**
     * Get document frequency (number of documents containing the term)
     */
    public int getDocumentFrequency(String term) {
        term = term.toLowerCase();
        return postingLists.getOrDefault(term, new ArrayList<>()).size();
    }

    /**
     * Get term frequency in a specific document
     */
    public int getTermFrequency(String term, int documentId) {
        term = term.toLowerCase();
        List<PostingEntry> postingList = postingLists.get(term);
        if (postingList == null) return 0;

        for (PostingEntry entry : postingList) {
            if (entry.getDocumentId() == documentId) {
                return entry.getTermFrequency();
            }
        }
        return 0;
    }

    /**
     * Get document length (total number of terms in document)
     */
    public int getDocumentLength(int documentId) {
        return docIndex.getOrDefault(documentId, 0);
    }

    /**
     * Get total number of documents in the index
     */
    public int getTotalDocuments() {
        return totalDocuments;
    }

    /**
     * Calculate IDF (Inverse Document Frequency) for a term
     */
    public double calculateIDF(String term) {
        int df = getDocumentFrequency(term);
        if (df == 0) return 0.0;
        return Math.log((double) totalDocuments / df);
    }

    /**
     * Calculate TF-IDF score for a term in a document
     */
    public double calculateTFIDF(String term, int documentId) {
        int tf = getTermFrequency(term, documentId);
        if (tf == 0) return 0.0;

        double idf = calculateIDF(term);
        return tf * idf;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Map<String, List<PostingEntry>> getPostingLists() {
        return postingLists;
    }

    public Set<String> getVocabulary() {
        return lexicon.keySet();
    }

    /**
     * Print index statistics
     */
    public void printStatistics() {
        System.out.println("\n=== Index Statistics for field: " + fieldName + " ===");
        System.out.println("Total documents: " + totalDocuments);
        System.out.println("Vocabulary size: " + lexicon.size());
        System.out.println("Total posting entries: " + postingLists.values().stream()
                .mapToInt(List::size).sum());
    }
}

