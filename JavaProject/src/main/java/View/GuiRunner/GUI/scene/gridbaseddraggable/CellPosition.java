package View.GuiRunner.GUI.scene.gridbaseddraggable;

public class CellPosition {
    public final int row;
    public final int col;
    public final double x;
    public final double y;

    public CellPosition(int row, int col, double x, double y) {
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}

