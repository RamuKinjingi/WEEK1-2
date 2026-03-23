import java.util.*;

public class P4_PlagiarismDetectionSystem {

    // n-gram -> set of document IDs
    private HashMap<String, Set<String>> ngramIndex = new HashMap<>();

    private int N = 5; // size of n-gram


    // Add document to database
    public void addDocument(String docId, String text) {

        List<String> ngrams = extractNGrams(text);

        for (String gram : ngrams) {

            if (!ngramIndex.containsKey(gram)) {
                ngramIndex.put(gram, new HashSet<>());
            }

            ngramIndex.get(gram).add(docId);
        }
    }


    // Analyze a new document
    public void analyzeDocument(String docId, String text) {

        List<String> ngrams = extractNGrams(text);
        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {

            if (ngramIndex.containsKey(gram)) {

                for (String existingDoc : ngramIndex.get(gram)) {

                    matchCount.put(existingDoc,
                            matchCount.getOrDefault(existingDoc, 0) + 1);
                }
            }
        }

        System.out.println("Extracted " + ngrams.size() + " n-grams");

        if (matchCount.isEmpty()) {
            System.out.println("No similar documents found.");
            return;
        }

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {

            String otherDoc = entry.getKey();
            int matches = entry.getValue();

            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println("Found " + matches +
                    " matching n-grams with \"" + otherDoc + "\"");

            System.out.println("Similarity: " +
                    String.format("%.2f", similarity) + "%");

            if (similarity > 60) {
                System.out.println("PLAGIARISM DETECTED");
            }
            else if (similarity > 10) {
                System.out.println("Suspicious similarity");
            }

            System.out.println();
        }
    }


    // Extract n-grams from text
    private List<String> extractNGrams(String text) {

        List<String> ngrams = new ArrayList<>();

        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {

            String gram = "";

            for (int j = 0; j < N; j++) {
                gram += words[i + j] + " ";
            }

            ngrams.add(gram.trim());
        }

        return ngrams;
    }


    // Main method
    public static void main(String[] args) {

        P4_PlagiarismDetectionSystem system =
                new P4_PlagiarismDetectionSystem();

        String doc1 = "data structures and algorithms are important for computer science students";

        String doc2 = "data structures and algorithms are important concepts in programming";

        // Add existing document
        system.addDocument("essay_089.txt", doc1);

        // Analyze new document
        system.analyzeDocument("essay_123.txt", doc2);
    }
}