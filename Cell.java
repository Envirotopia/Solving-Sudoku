/*
file name:      Cell.java
Authors:        Colin Maloney
last modified:  04/08/2026

Provides functionality of a Sudoku cell object.

*/

import java.awt.Graphics;
import java.awt.Color;

public class Cell {
    private int row;
    private int col;
    private int value;
    private boolean locked;

    /**
     * Constructs an unlocked cell with a starting value.
     *
     * @param row row index of the cell
     * @param col column index of the cell
     * @param value starting value
     */
    public Cell(int row, int col, int value) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.locked = false;
    }

    /**
     * Constructs a cell with an explicit lock state.
     *
     * @param row row index of the cell
     * @param col column index of the cell
     * @param value starting value
     * @param locked whether the cell is locked
     */
    public Cell(int row, int col, int value, boolean locked) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.locked = locked;
    }

    /**
     * Returns the cell's row index.
     *
     * @return row index
     */
    public int getRow() {
        return this.row;
    }

    /**
     * Returns the cell's column index.
     *
     * @return column index
     */
    public int getCol() {
        return this.col;
    }

    /**
     * Returns the current value stored in the cell.
     *
     * @return cell value
     */
    public int getValue() {
        return this.value;
    }

    /**
     * Updates the stored value.
     *
     * @param newval new value to assign
     */
    public void setValue(int newval) {
        this.value = newval;
    }

    /**
     * Returns whether this cell is locked.
     *
     * @return true if locked
     */
    public boolean isLocked() {
        return this.locked;
    }

    /**
     * Updates the lock state.
     *
     * @param lock lock state to set
     */
    public void setLocked(boolean lock) {
        this.locked = lock;
    }

    @Override
    /**
     * Returns a simple printable description of the cell.
     *
     * @return string describing the value
     */
    public String toString() {
        return "Cell value is: " + this.value;
    }

    /**
     * Draws this cell's value at a given location and scale.
     *
     * @param g graphics context
     * @param x x-coordinate for drawing
     * @param y y-coordinate for drawing
     * @param scale drawing scale
     */
    public void draw(Graphics g, int x, int y, int scale){
        char toDraw = (char) ((int) '0' + getValue());
        g.setColor(isLocked()? Color.BLUE : Color.RED);
        g.drawChars(new char[] {toDraw}, 0, 1, x, y);
    }
}
