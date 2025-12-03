package org.tpOne;

import java.util.List;
import java.util.Map;

/**
 * Demo class to test the Information Retrieval System without running the full scraper
 */
public class Demo {
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  ArXiv IR System - Quick Demo");
        System.out.println("===========================================\n");

        // Create sample papers for testing
        System.out.println("Creating sample papers...");

        ArxivPaper paper1 = new ArxivPaper(
            1,
            "https://arxiv.org/abs/2024.12345",
            "https://arxiv.org/pdf/2024.12345.pdf",
            "Deep Learning for Natural Language Processing",
            "John Smith, Jane Doe",
            "This paper presents a novel approach to natural language processing using deep learning techniques. " +
            "We propose a new neural network architecture that improves performance on text classification tasks."
        );
        paper1.setPaperContent("Deep learning has revolutionized natural language processing. Neural networks can learn " +
            "complex patterns in text data. We demonstrate state-of-the-art results on multiple benchmarks. " +
            "The model uses attention mechanisms and transformer architecture.");

        ArxivPaper paper2 = new ArxivPaper(
            2,
            "https://arxiv.org/abs/2024.12346",
            "https://arxiv.org/pdf/2024.12346.pdf",
            "Machine Learning Applications in Computer Vision",
            "Alice Wang, Bob Johnson",
            "We explore various machine learning algorithms for computer vision tasks. " +
            "Our experiments show significant improvements in image recognition accuracy."
        );
        paper2.setPaperContent("Computer vision relies heavily on machine learning. Convolutional neural networks " +
            "are particularly effective for image processing. We achieve high accuracy on image classification " +
            "and object detection tasks.");

        ArxivPaper paper3 = new ArxivPaper(
            3,
            "https://arxiv.org/abs/2024.12347",
            "https://arxiv.org/pdf/2024.12347.pdf",
            "Reinforcement Learning for Robotics",
            "Charlie Brown, Diana Prince",
            "This work investigates reinforcement learning methods for robotic control. " +
            "We demonstrate successful training of robots in simulated environments."
        );
        paper3.setPaperContent("Reinforcement learning enables robots to learn from interaction. " +
            "Deep Q-learning and policy gradient methods are applied to various control tasks. " +
            "The results show that learned policies can be transferred to real robots.");

        ArxivPaper paper4 = new ArxivPaper(
            4,
            "https://arxiv.org/abs/2024.12348",
            "https://arxiv.org/pdf/2024.12348.pdf",
            "Neural Network Optimization Techniques",
            "Eve Martinez, Frank Wilson",
            "We present novel optimization techniques for training deep neural networks. " +
            "Our methods reduce training time while maintaining or improving model performance."
        );
        paper4.setPaperContent("Training neural networks efficiently is crucial for deep learning. " +
            "We propose adaptive learning rate schedules and novel regularization techniques. " +
            "Experiments demonstrate faster convergence and better generalization on multiple datasets.");

        // Create indexer and index the papers
        System.out.println("\n=== ACTIVITY 2: Indexing Papers ===");
        Indexer indexer = new Indexer();
        indexer.indexPaper(paper1);
        indexer.indexPaper(paper2);
        indexer.indexPaper(paper3);
        indexer.indexPaper(paper4);

        indexer.getTitleIndex().printStatistics();
        indexer.getAuthorsIndex().printStatistics();
        indexer.getAbstractIndex().printStatistics();
        indexer.getContentIndex().printStatistics();

        // Activity 3: Field-based search
        System.out.println("\n\n=== ACTIVITY 3: Field-based Search ===");

        System.out.println("\n1. Searching for 'neural network' in TITLE field:");
        String[] query1 = {"neural", "network"};
        Map<Integer, Double> titleResults = indexer.retrieve_from_field(query1, "title");
        displayFieldResults(titleResults, indexer);

        System.out.println("\n2. Searching for 'learning' in ABSTRACT field:");
        String[] query2 = {"learning"};
        Map<Integer, Double> abstractResults = indexer.retrieve_from_field(query2, "abstract");
        displayFieldResults(abstractResults, indexer);

        System.out.println("\n3. Searching for 'wang' in AUTHORS field:");
        String[] query3 = {"wang"};
        Map<Integer, Double> authorResults = indexer.retrieve_from_field(query3, "authors");
        displayFieldResults(authorResults, indexer);

        // Activity 4: Simple search with field weights
        System.out.println("\n\n=== ACTIVITY 4: Simple Search (TF-IDF with Field Weights) ===");
        System.out.println("Field weights: title=1.0, authors=1.0, abstract=0.5, paperContent=0.2");

        System.out.println("\n1. Searching for 'deep learning':");
        String[] query4 = {"deep", "learning"};
        List<SearchResult> results1 = indexer.simpleSearch(query4);
        displayResults(results1);

        System.out.println("\n2. Searching for 'machine learning':");
        String[] query5 = {"machine", "learning"};
        List<SearchResult> results2 = indexer.simpleSearch(query5);
        displayResults(results2);

        System.out.println("\n3. Searching for 'neural network':");
        String[] query6 = {"neural", "network"};
        List<SearchResult> results3 = indexer.simpleSearch(query6);
        displayResults(results3);

        System.out.println("\n=== Demo Complete ===");
        System.out.println("\nNote: To run the full system with real ArXiv data, use Main.java");
    }

    private static void displayFieldResults(Map<Integer, Double> results, Indexer indexer) {
        if (results.isEmpty()) {
            System.out.println("  No results found.");
            return;
        }

        results.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .forEach(entry -> {
                int docId = entry.getKey();
                double score = entry.getValue();
                ArxivPaper paper = indexer.getPaperMap().get(docId);
                if (paper != null) {
                    System.out.printf("  [Score: %.4f] Doc %d: %s\n", score, docId, paper.getTitle());
                }
            });
    }

    private static void displayResults(List<SearchResult> results) {
        if (results.isEmpty()) {
            System.out.println("  No results found.");
            return;
        }

        for (SearchResult result : results) {
            System.out.printf("  [Score: %.4f] %s\n", result.getScore(), result.getPaper().getTitle());
            System.out.printf("    Authors: %s\n", result.getPaper().getAuthors());
        }
    }
}

