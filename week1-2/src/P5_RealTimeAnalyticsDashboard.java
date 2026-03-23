import java.util.*;

public class P5_RealTimeAnalyticsDashboard {

    // pageUrl -> visit count
    private HashMap<String, Integer> pageVisits = new HashMap<>();

    // pageUrl -> unique visitors
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    // traffic source -> count
    private HashMap<String, Integer> trafficSources = new HashMap<>();


    // Process incoming page view event
    public void processEvent(String url, String userId, String source) {

        // Update visit count
        pageVisits.put(url, pageVisits.getOrDefault(url, 0) + 1);

        // Track unique visitors
        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);

        // Track traffic source
        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }


    // Display dashboard
    public void getDashboard() {

        System.out.println("Top Pages:");

        // Sort pages by visit count
        List<Map.Entry<String, Integer>> list =
                new ArrayList<>(pageVisits.entrySet());

        list.sort((a, b) -> b.getValue() - a.getValue());

        int limit = Math.min(10, list.size());

        for (int i = 0; i < limit; i++) {

            String page = list.get(i).getKey();
            int visits = list.get(i).getValue();
            int unique = uniqueVisitors.get(page).size();

            System.out.println((i + 1) + ". " + page +
                    " - " + visits + " views (" + unique + " unique)");
        }

        System.out.println("\nTraffic Sources:");

        int total = 0;
        for (int count : trafficSources.values()) {
            total += count;
        }

        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {

            double percent = (entry.getValue() * 100.0) / total;

            System.out.println(entry.getKey() + ": " +
                    String.format("%.1f", percent) + "%");
        }
    }


    // Main method
    public static void main(String[] args) {

        P5_RealTimeAnalyticsDashboard system =
                new P5_RealTimeAnalyticsDashboard();

        // Simulated events
        system.processEvent("/article/breaking-news", "user_123", "google");
        system.processEvent("/article/breaking-news", "user_456", "facebook");
        system.processEvent("/sports/championship", "user_111", "google");
        system.processEvent("/sports/championship", "user_222", "direct");
        system.processEvent("/sports/championship", "user_111", "google");
        system.processEvent("/article/breaking-news", "user_789", "direct");

        // Show dashboard
        system.getDashboard();
    }
}