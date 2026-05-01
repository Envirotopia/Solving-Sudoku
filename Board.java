/*
file name:      Board.java
Authors:        Colin Maloney
last modified:  04/08/2026

Provides functionality of a Sudoku board object.

*/

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.Graphics;
import java.awt.Color;

public class Board {
    public Cell[][] cells = new Cell[9][9];
    public boolean finished = false;

    /**
     * Constructs an empty 9x9 Sudoku board of unlocked cells.
     */
    public Board(){
        for(int i=0; i<9; i++){
            for(int j=0; j<9; j++){
                cells[j][i] = new Cell(j, i, 0);
            }
        }
    }

    /**
     * Constructs a board by reading values from a puzzle file.
     *
     * @param filename path to the puzzle file to read
     */
    public Board(String filename){
        this();
        this.read(filename);
    }

    /**
     * Constructs a board with a requested number of random locked givens.
     *
     * @param numFixed number of locked values to place
     */
    public Board(int numFixed) {
        this();
        Random rng = new Random();
        int numRuns = Math.max(0, Math.min(numFixed, 81));
        if (numRuns == 0) {
            return;
        }
        final int maxAttempts = 10000;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            resetEmpty();
            List<Integer> positions = new ArrayList<>();
            for (int i = 0; i < 81; i++) {
                positions.add(i);
            }
            shuffleList(positions, rng);
            boolean ok = true;
            for (int k = 0; k < numRuns; k++) {
                int idx = positions.get(k);
                int r = idx / 9;
                int c = idx % 9;
                List<Integer> digits = new ArrayList<>();
                for (int d = 1; d <= 9; d++) {
                    digits.add(d);
                }
                shuffleList(digits, rng);
                boolean placed = false;
                for (int d : digits) {
                    if (validValue(r, c, d)) {
                        set(r, c, d, true);
                        placed = true;
                        break;
                    }
                }
                if (!placed) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                return;
            }
        }
        throw new IllegalStateException(
                "Could not place " + numRuns + " random givens; try a smaller numFixed.");
    }

    /**
     * Resets all cells to 0 and unlocked.
     */
    private void resetEmpty() {
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                set(r, c, 0, false);
            }
        }
    }

    /**
     * Shuffles a list of integers in place using Fisher-Yates.
     *
     * @param list list to shuffle
     * @param rng random generator source
     */
    private static void shuffleList(List<Integer> list, Random rng) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    /**
     * Returns the number of rows in the board.
     *
     * @return board row count
     */
    public int getRows() {
        return this.cells.length;
    }

    /**
     * Returns the number of columns in the board.
     *
     * @return board column count
     */
    public int getCols() {
        return this.cells[0].length;
    }

    /**
     * Returns the cell at a board position.
     *
     * @param row row index
     * @param col column index
     * @return cell at (row, col)
     */
    public Cell get(int row, int col) {
        return this.cells[row][col];
    }

    /**
     * Checks whether a cell is locked.
     *
     * @param row row index
     * @param col column index
     * @return true if the cell is locked
     */
    public boolean isLocked(int row, int col) {
        return this.cells[row][col].isLocked();
    }

    /**
     * Counts locked cells on the board.
     *
     * @return number of locked cells
     */
    public int numLocked() {
        int numLocked = 0;
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                if (isLocked(r, c)) {
                    numLocked++;
                }
            }
        }
        return numLocked;
    }

    /**
     * Returns the value at a board position.
     *
     * @param row row index
     * @param col column index
     * @return stored value at (row, col)
     */
    public int value(int row, int col) {
        return this.cells[row][col].getValue();
    }

    /**
     * Sets a cell value if the cell is not locked.
     *
     * @param row row index
     * @param col column index
     * @param value value to assign
     */
    public void set(int row, int col, int value) {
        if (this.cells[row][col].isLocked()) {
            return;
        }
        this.cells[row][col].setValue(value);
    }

    /**
     * Sets both the value and lock state at a board position.
     *
     * @param row row index
     * @param col column index
     * @param value value to assign
     * @param locked lock state to assign
     */
    public void set(int row, int col, int value, boolean locked) {
        this.cells[row][col].setValue(value);
        this.cells[row][col].setLocked(locked);
    }

    /**
     * Checks whether a value can be legally placed at a board position.
     *
     * @param row row index
     * @param col column index
     * @param value candidate value
     * @return true when row, column, and box constraints are satisfied
     */
    public boolean validValue(int row, int col, int value) {
        if (value < 1 || value > 9) {
            return false;
        }
        for (int c = 0; c < getCols(); c++) {
            if (c != col && value(row, c) == value) {
                return false;
            }
        }
        for (int r = 0; r < getRows(); r++) {
            if (r != row && value(r, col) == value) {
                return false;
            }
        }
        int boxRow = row / 3;
        int boxCol = col / 3;
        for (int r = boxRow * 3; r < boxRow * 3 + 3; r++) {
            for (int c = boxCol * 3; c < boxCol * 3 + 3; c++) {
                if (r == row && c == col) {
                    continue;
                }
                if (value(r, c) == value) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Checks whether the board is a complete valid Sudoku solution.
     *
     * @return true if all cells are non-zero and consistent
     */
    public boolean validSolution() {
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                int v = value(r, c);
                if (v == 0) {
                    return false;
                }
                if (!validValue(r, c, v)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Reads puzzle values from a file into this board.
     *
     * @param filename path to the puzzle file
     * @return true if the file was read successfully
     */
    public boolean read(String filename) {
        int j = 0;
        try {
        // assign to a variable of type FileReader a new FileReader object, passing filename to the constructor
        FileReader fr = new FileReader(filename);
        // assign to a variable of type BufferedReader a new BufferedReader, passing the FileReader variable to the constructor
        BufferedReader br = new BufferedReader(fr);
        
        // assign to a variable of type String line the result of calling the readLine method of your BufferedReader object.
        String line = br.readLine();
        // start a while loop that loops while line isn't null
        while(line != null){
            // assign to an array of Strings the result of splitting the line up by spaces (line.split("[ ]+"))
            String[] arr = line.split( "[ ]+" );
            // use the line to set various Cells of this Board accordingly
            int i =0;
            while (i < arr.length) {
                int val = Integer.parseInt(arr[i]);
                set(j, i, val, val != 0);
                i++;
            }
            j++;
            // assign to line the result of calling the readLine method of your BufferedReader object.
            line = br.readLine();
        }
        // call the close method of the BufferedReader
        br.close();
        return true;
        }
        catch(FileNotFoundException ex) {
        System.out.println("Board.read():: unable to open file " + filename );
        }
        catch(IOException ex) {
        System.out.println("Board.read():: error reading file " + filename);
        }

        return false;
  }

  @Override
  /**
   * Builds a printable string representation of the board and writes values
   * to standard output in 3x3 grouped formatting.
   *
   * @return empty string after printing board contents
   */
  public String toString(){
    for(int i = 0; i<this.cells.length; i++){
        for(int j = 0; j<this.cells[i].length; j++){
            System.out.print(this.cells[i][j].getValue() + " ");
            if((j+1)%3==0 && j!=0){
                System.out.print("  ");
            } 
        }
        if((i+1)%3==0 && i!=0){
            System.out.println();
        }
    }
    return "";
  }
  /**
   * Draws each cell of the board and a completion status message.
   *
   * @param g graphics context
   * @param scale pixel scale per cell
   */
  public void draw(Graphics g, int scale){
    for(int i = 0; i<getRows(); i++){
        for(int j = 0; j<getCols(); j++){
            get(i, j).draw(g, j*scale+5, i*scale+10, scale);
        }
    } if(finished){
        if(validSolution()){
            g.setColor(new Color(0, 127, 0));
            g.drawChars("Hurray!".toCharArray(), 0, "Hurray!".length(), scale*3+5, scale*10+10);
        } else {
            g.setColor(new Color(127, 0, 0));
            g.drawChars("No solution!".toCharArray(), 0, "No Solution!".length(), scale*3+5, scale*10+10);
        }
    }
}

  /**
   * Demonstrates reading and printing a puzzle file from command-line args.
   *
   * @param args first argument should be a puzzle filename
   */
  public static void main(String[] args) {
    if (args.length < 1) {
      System.out.println("Usage: java Board <puzzlefile.txt>");
      System.out.println("Example: java Board board_solved.txt");
      return;
    }
    String filename = args[0];
    Board fromFile = new Board(filename);
    System.out.println("--- " + filename + " ---");
    System.out.println(fromFile);
    if (fromFile.validSolution()) {
      System.out.println("Solved: yes (complete and valid).");
    } else {
      System.out.println("Solved: no (empty cells and/or rule violations).");
    }
  }

}

