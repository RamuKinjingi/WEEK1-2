import java.util.*;

public class P3_DNSCacheWithTTL {

    // DNS Entry class
    class DNSEntry {
        String domain;
        String ipAddress;
        long expiryTime;

        DNSEntry(String domain, String ipAddress, int ttl) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.expiryTime = System.currentTimeMillis() + ttl * 1000;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    private int capacity;
    private LinkedHashMap<String, DNSEntry> cache;

    private int hits = 0;
    private int misses = 0;

    public P3_DNSCacheWithTTL(int capacity) {

        this.capacity = capacity;

        // LinkedHashMap for LRU
        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > P3_DNSCacheWithTTL.this.capacity;
            }
        };
    }

    // Resolve domain
    public synchronized String resolve(String domain) {

        DNSEntry entry = cache.get(domain);

        // Cache HIT
        if (entry != null) {

            if (!entry.isExpired()) {
                hits++;
                System.out.println("Cache HIT → " + entry.ipAddress);
                return entry.ipAddress;
            }

            else {
                cache.remove(domain);
                System.out.println("Cache EXPIRED");
            }
        }

        // Cache MISS
        misses++;
        String ip = queryUpstreamDNS(domain);

        // store with TTL 5 seconds for demo
        cache.put(domain, new DNSEntry(domain, ip, 5));

        System.out.println("Cache MISS → Query upstream → " + ip);

        return ip;
    }

    // Simulate upstream DNS lookup
    private String queryUpstreamDNS(String domain) {

        Random rand = new Random();

        return "172.217.14." + rand.nextInt(255);
    }

    // Remove expired entries
    public void cleanExpiredEntries() {

        Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, DNSEntry> entry = iterator.next();

            if (entry.getValue().isExpired()) {
                iterator.remove();
            }
        }
    }

    // Cache statistics
    public void getCacheStats() {

        int total = hits + misses;

        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);

        System.out.println("Cache Hits: " + hits);
        System.out.println("Cache Misses: " + misses);
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    // Main method
    public static void main(String[] args) throws Exception {

        P3_DNSCacheWithTTL dnsCache = new P3_DNSCacheWithTTL(5);

        dnsCache.resolve("google.com"); // MISS
        dnsCache.resolve("google.com"); // HIT

        Thread.sleep(6000); // wait for TTL to expire

        dnsCache.resolve("google.com"); // EXPIRED → MISS

        dnsCache.getCacheStats();
    }
}