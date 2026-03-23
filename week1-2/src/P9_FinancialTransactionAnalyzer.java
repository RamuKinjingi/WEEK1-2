import java.util.*;

public class P9_FinancialTransactionAnalyzer {

    static class Transaction {
        int id;
        int amount;
        String merchant;
        String account;
        int time; // minutes from start of day

        Transaction(int id, int amount, String merchant, String account, int time) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.time = time;
        }
    }

    // Classic Two-Sum
    public static void findTwoSum(List<Transaction> transactions, int target) {

        HashMap<Integer, Transaction> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                Transaction other = map.get(complement);

                System.out.println("Two-Sum Match: (" + other.id + ", " + t.id + ")");
            }

            map.put(t.amount, t);
        }
    }


    // Two-Sum within 1 hour window
    public static void findTwoSumTimeWindow(List<Transaction> transactions, int target) {

        HashMap<Integer, Transaction> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                if (Math.abs(t.time - other.time) <= 60) {
                    System.out.println("Two-Sum (1hr window): (" +
                            other.id + ", " + t.id + ")");
                }
            }

            map.put(t.amount, t);
        }
    }


    // K-Sum (simple recursive version)
    public static void findKSum(List<Transaction> transactions, int k, int target) {

        List<Integer> path = new ArrayList<>();
        kSumHelper(transactions, k, target, 0, path);
    }

    private static void kSumHelper(List<Transaction> transactions,
                                   int k,
                                   int target,
                                   int start,
                                   List<Integer> path) {

        if (k == 0 && target == 0) {
            System.out.println("K-Sum Match: " + path);
            return;
        }

        if (k == 0) return;

        for (int i = start; i < transactions.size(); i++) {

            path.add(transactions.get(i).id);

            kSumHelper(transactions,
                    k - 1,
                    target - transactions.get(i).amount,
                    i + 1,
                    path);

            path.remove(path.size() - 1);
        }
    }


    // Duplicate detection
    public static void detectDuplicates(List<Transaction> transactions) {

        HashMap<String, List<String>> map = new HashMap<>();

        for (Transaction t : transactions) {

            String key = t.amount + "_" + t.merchant;

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t.account);
        }

        for (Map.Entry<String, List<String>> entry : map.entrySet()) {

            if (entry.getValue().size() > 1) {

                String[] parts = entry.getKey().split("_");

                System.out.println("Duplicate Transaction Detected:");
                System.out.println("Amount: " + parts[0] +
                        ", Merchant: " + parts[1] +
                        ", Accounts: " + entry.getValue());
            }
        }
    }


    public static void main(String[] args) {

        List<Transaction> transactions = new ArrayList<>();

        transactions.add(new Transaction(1, 500, "StoreA", "acc1", 600));
        transactions.add(new Transaction(2, 300, "StoreB", "acc2", 615));
        transactions.add(new Transaction(3, 200, "StoreC", "acc3", 630));
        transactions.add(new Transaction(4, 500, "StoreA", "acc4", 700));

        System.out.println("Two-Sum:");
        findTwoSum(transactions, 500);

        System.out.println("\nTwo-Sum (Time Window):");
        findTwoSumTimeWindow(transactions, 500);

        System.out.println("\nK-Sum (k=3, target=1000):");
        findKSum(transactions, 3, 1000);

        System.out.println("\nDuplicate Detection:");
        detectDuplicates(transactions);
    }
}