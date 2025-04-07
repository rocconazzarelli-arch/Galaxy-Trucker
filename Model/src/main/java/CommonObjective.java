import java.util.HashMap;

public class CommonObjective {
    private final String name;
    private final String description;
    private final HashMap<Integer, Integer> pointsByPlayerCount;  // Map number of players to points

    public CommonObjective(String name, String description) {
        this.name = name;
        this.description = description;
        this.pointsByPlayerCount = new HashMap<>();
    }

    public void addPointsForPlayers(int numPlayers, int points) {
        pointsByPlayerCount.put(numPlayers, points);
    }

    public int getPointsForPlayers(int numPlayers) {
        return pointsByPlayerCount.getOrDefault(numPlayers, 0);  // Default to 0 if not found
    }

    // Getters and setters for the name and description
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
