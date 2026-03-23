import java.util.*;

public class P1_SocialMediaUsernameCheck {

    // username -> userId
    private HashMap<String, Integer> usernameMap = new HashMap<>();

    // username -> attempt count
    private HashMap<String, Integer> attemptFrequency = new HashMap<>();


    // Register a user
    public void registerUser(String username, int userId) {
        usernameMap.put(username, userId);
    }


    // Check username availability
    public boolean checkAvailability(String username) {

        // track attempts
        attemptFrequency.put(username,
                attemptFrequency.getOrDefault(username, 0) + 1);

        return !usernameMap.containsKey(username);
    }


    // Suggest alternative usernames
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;

            if (!usernameMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // replace underscore with dot
        String modified = username.replace("_", ".");
        if (!usernameMap.containsKey(modified)) {
            suggestions.add(modified);
        }

        return suggestions;
    }


    // Get most attempted username
    public String getMostAttempted() {

        String mostAttempted = "";
        int max = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {

            if (entry.getValue() > max) {
                max = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + max + " attempts)";
    }


    // Main method
    public static void main(String[] args) {

        P1_SocialMediaUsernameCheck system = new P1_SocialMediaUsernameCheck();

        // existing users
        system.registerUser("john_doe", 101);
        system.registerUser("admin", 102);

        // availability check
        System.out.println(system.checkAvailability("john_doe"));
        System.out.println(system.checkAvailability("jane_smith"));

        // suggestions
        System.out.println(system.suggestAlternatives("john_doe"));

        // simulate attempts
        system.checkAvailability("admin");
        system.checkAvailability("admin");
        system.checkAvailability("admin");

        // most attempted
        System.out.println(system.getMostAttempted());
    }
}