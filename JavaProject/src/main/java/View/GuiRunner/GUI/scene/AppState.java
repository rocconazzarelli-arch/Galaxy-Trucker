package View.GuiRunner.GUI.scene;


public class AppState {
    private static String nickname;

    public static String getNickname() {
        return nickname;
    }

    public static void setNickname(String name) {
        nickname = name;
    }
}
