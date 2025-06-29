package View.GuiRunner.GUI.scene.gridbaseddraggable;

import java.util.Objects;

/**
 * Represents the position of a cell in a grid-based layout.
 * Includes row and column indices as well as the x and y pixel coordinates.
 */
public class CellPosition {
    /** The row index in the grid. */
    public final int row;
    /** The column index in the grid. */
    public final int col;
    /** The x-coordinate in pixels for GUI positioning. */
    public final double x;
    /** The y-coordinate in pixels for GUI positioning. */
    public final double y;

    /**
     * Constructs a new CellPosition with the given row, column, and pixel coordinates.
     *
     * @param row the row index of the cell in the grid
     * @param col the column index of the cell in the grid
     * @param x   the x-coordinate in pixels
     * @param y   the y-coordinate in pixels
     */
    public CellPosition(int row, int col, double x, double y) {
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the row index of this cell.
     *
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column index of this cell.
     *
     * @return the column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Indicates whether another object is equal to this one.
     * Two CellPosition objects are equal if they have the same row and column.
     *
     * @param obj the object to compare with
     * @return true if the given object is equal to this one; false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CellPosition that = (CellPosition) obj;
        return row == that.row && col == that.col;
    }

    /**
     * Returns a hash code based on the row and column.
     *
     * @return the hash code of this position.
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
//
}

