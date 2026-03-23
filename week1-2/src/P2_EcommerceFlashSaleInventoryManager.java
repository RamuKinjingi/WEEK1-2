import java.util.*;

public class P2_EcommerceFlashSaleInventoryManager {

    // productId -> stock count
    private HashMap<String, Integer> stockMap = new HashMap<>();

    // productId -> waiting list (FIFO)
    private HashMap<String, LinkedHashMap<Integer, Integer>> waitingList = new HashMap<>();


    // Add product with stock
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedHashMap<>());
    }


    // Check stock availability
    public int checkStock(String productId) {
        return stockMap.getOrDefault(productId, 0);
    }


    // Purchase item (thread-safe)
    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {

            stockMap.put(productId, stock - 1);

            return "Success, " + (stock - 1) + " units remaining";
        }

        else {

            LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

            int position = queue.size() + 1;
            queue.put(userId, position);

            return "Added to waiting list, position #" + position;
        }
    }


    // Show waiting list
    public void showWaitingList(String productId) {

        LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

        for (Map.Entry<Integer, Integer> entry : queue.entrySet()) {
            System.out.println("User " + entry.getKey() +
                    " -> Position " + entry.getValue());
        }
    }


    // Main method for testing
    public static void main(String[] args) {

        P2_EcommerceFlashSaleInventoryManager system =
                new P2_EcommerceFlashSaleInventoryManager();

        system.addProduct("IPHONE15_256GB", 3);

        System.out.println("Stock: " +
                system.checkStock("IPHONE15_256GB") + " units available");

        System.out.println(system.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(system.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println(system.purchaseItem("IPHONE15_256GB", 11111));
        System.out.println(system.purchaseItem("IPHONE15_256GB", 99999));

        System.out.println("\nWaiting List:");
        system.showWaitingList("IPHONE15_256GB");
    }
}