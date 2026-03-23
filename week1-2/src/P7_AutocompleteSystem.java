import java.util.*;

public class P7_AutocompleteSystem {

    // Trie Node
    class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        Set<String> queries = new HashSet<>();
    }

    private TrieNode root = new TrieNode();

    // query -> frequency
    private HashMap<String, Integer> frequencyMap = new HashMap<>();


    // Insert query into trie
    public void addQuery(String query) {

        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);

            node.queries.add(query);
        }
    }


    // Search autocomplete suggestions
    public List<String> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }

            node = node.children.get(c);
        }

        // Min heap for top 10 suggestions
        PriorityQueue<String> pq =
                new PriorityQueue<>((a, b) ->
                        frequencyMap.get(a) - frequencyMap.get(b));

        for (String query : node.queries) {

            pq.offer(query);

            if (pq.size() > 10) {
                pq.poll();
            }
        }

        List<String> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            result.add(pq.poll());
        }

        Collections.reverse(result);

        return result;
    }


    // Update frequency (new search)
    public void updateFrequency(String query) {
        addQuery(query);
    }


    // Main method
    public static void main(String[] args) {

        P7_AutocompleteSystem system =
                new P7_AutocompleteSystem();

        // Existing queries
        system.addQuery("java tutorial");
        system.addQuery("javascript");
        system.addQuery("java download");
        system.addQuery("java tutorial");
        system.addQuery("java tutorial");
        system.addQuery("java 21 features");

        // Search suggestions
        List<String> suggestions = system.search("jav");

        System.out.println("Suggestions:");

        int rank = 1;
        for (String s : suggestions) {
            System.out.println(rank + ". " + s +
                    " (" + system.frequencyMap.get(s) + " searches)");
            rank++;
        }

        // Update frequency
        system.updateFrequency("java 21 features");

        System.out.println("\nUpdated frequency for 'java 21 features': "
                + system.frequencyMap.get("java 21 features"));
    }
}