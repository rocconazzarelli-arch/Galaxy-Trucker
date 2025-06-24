package View.GuiRunner.GUI.scene;

import Model.Player;
import View.GuiRunner.GUI.scene.gridbaseddraggable.PlayerBoardView;

import java.util.*;

public class AppState {
    private static String nickname;

    private static List<Player> players = new ArrayList<>();
    private static final Map<String, PlayerBoardView> playerBoardViews = new HashMap<>();

    public static String getNickname() {
        return nickname;
    }

    public static void setNickname(String name) {
        nickname = name;
    }

    public static List<Player> getPlayers() {
        return players;
    }

    public static void setPlayers(List<Player> playerList) {
        players = playerList;
    }

    public static void addPlayer(Player player) {
        players.add(player);
    }

    public static Map<String, PlayerBoardView> getPlayerBoardViews() {
        return playerBoardViews;
    }

    public static void addPlayerBoardView(String nickname, PlayerBoardView view) {
        playerBoardViews.put(nickname, view);
    }

    public static PlayerBoardView getBoardViewFor(String nickname) {
        return playerBoardViews.get(nickname);
    }
}

