import java.util.*;

public class P10_MultiLevelCacheSystem {

    static class VideoData {
        String videoId;
        String data;

        VideoData(String videoId, String data) {
            this.videoId = videoId;
            this.data = data;
        }
    }

    // L1 Cache (LRU)
    private LinkedHashMap<String, VideoData> L1;

    // L2 Cache
    private HashMap<String, VideoData> L2 = new HashMap<>();

    // L3 Database
    private HashMap<String, VideoData> L3 = new HashMap<>();

    // Access count tracking
    private HashMap<String, Integer> accessCount = new HashMap<>();

    private int L1_CAPACITY = 10000;
    private int L2_CAPACITY = 100000;

    private int L1Hits = 0;
    private int L2Hits = 0;
    private int L3Hits = 0;

    public P10_MultiLevelCacheSystem() {

        // LinkedHashMap with LRU eviction
        L1 = new LinkedHashMap<String, VideoData>(L1_CAPACITY, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                return size() > L1_CAPACITY;
            }
        };

        // Simulated database data
        for (int i = 1; i <= 5; i++) {
            String id = "video_" + i;
            L3.put(id, new VideoData(id, "Video content " + i));
        }
    }

    // Get video
    public VideoData getVideo(String videoId) {

        long start = System.currentTimeMillis();

        // L1 lookup
        if (L1.containsKey(videoId)) {
            L1Hits++;
            System.out.println("L1 Cache HIT (0.5ms)");
            return L1.get(videoId);
        }

        System.out.println("L1 Cache MISS");

        // L2 lookup
        if (L2.containsKey(videoId)) {

            L2Hits++;
            System.out.println("L2 Cache HIT (5ms)");

            VideoData video = L2.get(videoId);

            // promote to L1
            L1.put(videoId, video);

            System.out.println("Promoted to L1");

            return video;
        }

        System.out.println("L2 Cache MISS");

        // L3 lookup (database)
        if (L3.containsKey(videoId)) {

            L3Hits++;
            System.out.println("L3 Database HIT (150ms)");

            VideoData video = L3.get(videoId);

            if (L2.size() >= L2_CAPACITY) {
                Iterator<String> it = L2.keySet().iterator();
                if (it.hasNext()) {
                    L2.remove(it.next());
                }
            }

            L2.put(videoId, video);

            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

            System.out.println("Added to L2");

            return video;
        }

        System.out.println("Video not found.");
        return null;
    }

    // Cache statistics
    public void getStatistics() {

        int total = L1Hits + L2Hits + L3Hits;

        double L1Rate = total == 0 ? 0 : (L1Hits * 100.0 / total);
        double L2Rate = total == 0 ? 0 : (L2Hits * 100.0 / total);
        double L3Rate = total == 0 ? 0 : (L3Hits * 100.0 / total);

        System.out.println("\nCache Statistics:");
        System.out.printf("L1: Hit Rate %.2f%%\n", L1Rate);
        System.out.printf("L2: Hit Rate %.2f%%\n", L2Rate);
        System.out.printf("L3: Hit Rate %.2f%%\n", L3Rate);

        double overall = (L1Hits + L2Hits) * 100.0 / (total == 0 ? 1 : total);
        System.out.printf("Overall Hit Rate: %.2f%%\n", overall);
    }

    public static void main(String[] args) {

        P10_MultiLevelCacheSystem cache = new P10_MultiLevelCacheSystem();

        cache.getVideo("video_1");
        cache.getVideo("video_1");

        cache.getVideo("video_4");

        cache.getStatistics();
    }
}