package org.tpOne;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application for ArXiv Information Retrieval System
 * Implements all 4 activities from the TP instructions
 */
public class Main {
    private static final String ARXIV_URL = "https://arxiv.org/list/cs/new";

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  ArXiv Information Retrieval System");
        System.out.println("  TP5 - Recherche d'Information");
        System.out.println("===========================================\n");

        try {
            // Activity 1: Web Scraping
            System.out.println("ACTIVITY 1: Extracting Papers from ArXiv");
            System.out.println("=========================================");

            ArxivScraper scraper = new ArxivScraper();
            List<ArxivPaper> papers = scraper.extractAllPapersData(ARXIV_URL);

            if (papers.isEmpty()) {
                System.err.println("No papers were extracted. Exiting.");
                return;
            }

            // Process N papers (downloading PDFs and extracting content)
            System.out.println("\nProcessing a subset of papers...");
            Scanner scanner = new Scanner(System.in);
            System.out.print("How many papers do you want to process? (recommended: 3-5): ");

            int n = 5; // Default value
            if (scanner.hasNextInt()) {
                n = scanner.nextInt();
                n = Math.max(1, Math.min(n, papers.size())); // Ensure valid range
            }

            scraper.processNPapers(n);

            // Activity 2: Indexation
            System.out.println("\n\nACTIVITY 2: Indexing Papers");
            System.out.println("============================");

            Indexer indexer = new Indexer();
            indexer.indexAllPapers(papers);

            // Activity 3: Field-based Retrieval
            System.out.println("\n\nACTIVITY 3: Field-based Search");
            System.out.println("===============================");

            // Example: Search for "machine learning" in title field
            String[] query1 = {"machine", "learning"};
            System.out.println("\nSearching for 'machine learning' in TITLE field:");
            Map<Integer, Double> titleResults = indexer.retrieve_from_field(query1, "title");
            displayFieldSearchResults(titleResults, indexer, 5);

            // Example: Search for specific author
            String[] query2 = {"wang"};
            System.out.println("\nSearching for 'wang' in AUTHORS field:");
            Map<Integer, Double> authorResults = indexer.retrieve_from_field(query2, "authors");
            displayFieldSearchResults(authorResults, indexer, 5);

            // Activity 4: Simple Search with Field Weights
            System.out.println("\n\nACTIVITY 4: Simple Search (TF-IDF with Field Weights)");
            System.out.println("======================================================");

            String[] query3 = {"neural", "network"};
            System.out.println("\nSearching for 'neural network' across all fields:");
            System.out.println("Field weights: title=1.0, authors=1.0, abstract=0.5, paperContent=0.2");

            List<SearchResult> results = indexer.simpleSearch(query3);
            displaySearchResults(results, 10);

            // Interactive search
            System.out.println("\n\n=== INTERACTIVE SEARCH ===");
            interactiveSearch(indexer, scanner);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Display field search results
     */
    private static void displayFieldSearchResults(Map<Integer, Double> results,
                                                   Indexer indexer, int maxResults) {
        if (results.isEmpty()) {
            System.out.println("No results found.");
            return;
        }

        System.out.println("Found " + results.size() + " documents. Showing top " +
                         Math.min(maxResults, results.size()) + ":");

        results.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(maxResults)
                .forEach(entry -> {
                    int docId = entry.getKey();
                    double score = entry.getValue();
                    ArxivPaper paper = indexer.getPaperMap().get(docId);
                    if (paper != null) {
                        System.out.printf("  [%.4f] Doc %d: %s\n", score, docId,
                                        paper.getTitle().substring(0, Math.min(80, paper.getTitle().length())));
                    }
                });
    }

    /**
     * Display search results
     */
    private static void displaySearchResults(List<SearchResult> results, int maxResults) {
        if (results.isEmpty()) {
            System.out.println("No results found.");
            return;
        }

        System.out.println("\nFound " + results.size() + " documents. Showing top " +
                         Math.min(maxResults, results.size()) + ":\n");

        int count = 0;
        for (SearchResult result : results) {
            if (count >= maxResults) break;
            System.out.println(result.toDetailedString());
            count++;
        }
    }

    /**
     * Interactive search interface
     */
    private static void interactiveSearch(Indexer indexer, Scanner scanner) {
        scanner.nextLine(); // Consume newline

        while (true) {
            System.out.println("\n--- Search Options ---");
            System.out.println("1. Simple search (all fields with weights)");
            System.out.println("2. Field-specific search");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;
            }

            System.out.print("Enter search query: ");
            String query = scanner.nextLine().trim();

            if (query.isEmpty()) {
                System.out.println("Query cannot be empty.");
                continue;
            }

            String[] queryTerms = query.split("\\s+");

            if (choice.equals("1")) {
                // Simple search
                List<SearchResult> results = indexer.simpleSearch(queryTerms);
                displaySearchResults(results, 5);

            } else if (choice.equals("2")) {
                // Field-specific search
                System.out.println("Available fields: title, authors, abstract, paperContent");
                System.out.print("Enter field name: ");
                String field = scanner.nextLine().trim();

                Map<Integer, Double> results = indexer.retrieve_from_field(queryTerms, field);
                displayFieldSearchResults(results, indexer, 5);
            } else {
                System.out.println("Invalid option.");
            }
        }
    }
}
