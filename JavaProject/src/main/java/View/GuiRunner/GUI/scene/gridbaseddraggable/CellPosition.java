package View.GuiRunner.GUI.scene.gridbaseddraggable;

import java.util.Objects;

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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CellPosition that = (CellPosition) obj;
        return row == that.row && col == that.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

}

