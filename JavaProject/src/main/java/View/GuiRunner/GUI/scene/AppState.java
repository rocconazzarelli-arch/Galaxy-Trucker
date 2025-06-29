package View.GuiRunner.GUI.scene;
import Model.Player;
import View.GuiRunner.GUI.scene.gridbaseddraggable.PlayerBoardView;
import java.util.*;

/**
 * Holds shared application state across scenes and controllers.
 * Stores the current nickname, players, and player board views.
 */

public class AppState {
    private static String nickname;

    private static List<Player> players = new ArrayList<>();
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();

    /**
     * Returns the currently stored nickname.
     *
     * @return the nickname
     */
    public static String getNickname() {
        return nickname;
    }

    /**
     * Sets the nickname for the current player.
     *
     * @param name the nickname to store
     */
    public static void setNickname(String name) {
        nickname = name;
    }

    /**
     * Returns the list of players in the game.
     *
     * @return list of Player objects
     */
    public static List<Player> getPlayers() {
        return players;
    }

    /**
     * Replaces the list of players in the game.
     *
     * @param playerList the new player list
     */
    public static void setPlayers(List<Player> playerList) {
        players = playerList;
    }
}

