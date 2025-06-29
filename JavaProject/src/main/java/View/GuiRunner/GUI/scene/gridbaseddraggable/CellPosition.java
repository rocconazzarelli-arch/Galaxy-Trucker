package View.GuiRunner.GUI.scene.gridbaseddraggable;

import java.util.Objects;

/**
 * Represents a cell's position on a grid, with both grid coordinates (row, col)
 * and pixel coordinates (x, y) for GUI layout.
 */
public class CellPosition {
    public final int row;
    public final int col;
    public final double x;
    public final double y;

    /**
     * Constructs a new cell position.
     *
     * @param row the grid row
     * @param col the grid column
     * @param x the pixel x-position
     * @param y the pixel y-position
     */
    public CellPosition(int row, int col, double x, double y) {
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the grid row.
     *
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the grid column.
     *
     * @return the column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Compares two CellPosition objects based on row and column only.
     *
     * @param obj the object to compare
     * @return true if same row and column, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CellPosition that = (CellPosition) obj;
        return row == that.row && col == that.col;
    }

    /**
     * Generates a hash code based on row and column.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

}

