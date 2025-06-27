package View.GuiRunner.GUI.scene.gridbaseddraggable;

import Model.Player;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;

public class PlayerContext {
    private final Player player;
    private final AnchorPane boardPane;
    private final FlowPane reservePane;

    public PlayerContext(Player player, AnchorPane boardPane, FlowPane reservePane) {
        this.player = player;
        this.boardPane = boardPane;
        this.reservePane = reservePane;
    }

    public Player getPlayer() {
        return player;
    }

    public AnchorPane getBoardPane() {
        return boardPane;
    }

    public FlowPane getReservePane() {
        return reservePane;
    }
}

