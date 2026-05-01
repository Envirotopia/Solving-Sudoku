/*
file name:      Sudoku.java
Authors:        Colin Maloney
last modified:  04/08/2026

Provides functionality of a Sudoku solver object.

*/

import java.util.Stack;

/**
 * Represents a Sudoku puzzle with an underlying {@link Board}, optional graphical
 * {@link LandscapeDisplay}, and a {@code delay} that controls how fast the solver
 * visualization updates (in milliseconds).
 * <p>
 * When {@code delay} is {@code 0}, no display window is created. That mode is useful
 * for automated tests and for running the solver without GUI overhead.
 * </p>
 */
public class Sudoku {
    /**
     * Classifies bounded solve attempts.
     */
    public enum SolveOutcome {
        SOLVED,
        UNSOLVABLE,
        TIMEOUT
    }

    /** The 9x9 grid of cells and sudoku rule helpers. */
    private Board board;

    /** Swing window that redraws {@link #board}; {@code null} when {@link #delay} is zero. */
    private LandscapeDisplay ld;

    /**
     * Pause between visualization steps, in milliseconds. A value of {@code 0} disables
     * the display entirely ({@link #ld} stays {@code null}).
     */
    private int delay;

    /**
     * Builds a puzzle by placing {@code numLocked} random givens on an empty board.
     * Each given is a digit 1–9 that satisfies row, column, and 3×3 box constraints
     * relative to the cells already placed. The corresponding cells are marked locked
     * so the solver cannot change them.
     *
     * @param numLocked how many predetermined values to place (clamped to 0–81 inside
     *                  {@link Board#Board(int)})
     * @param delay     milliseconds between visualization updates; if {@code 0}, no
     *                  {@link LandscapeDisplay} is constructed
     */
    public Sudoku(int numLocked, int delay) {
        this.board = new Board(numLocked);
        this.delay = delay;
        this.ld = delay == 0 ? null : new LandscapeDisplay(this.board);
    }

    /**
     * Loads a puzzle from a text file using the same layout as {@link Board#Board(String)}
     * / {@link Board#read(String)}: nine lines of space-separated integers, 0 for empty
     * cells, non-zero values become locked givens.
     *
     * @param filename path to the puzzle file (for example {@code board1.txt} or
     *                 {@code board_partial.txt})
     * @param delay    milliseconds between visualization updates; if {@code 0}, no
     *                 {@link LandscapeDisplay} is constructed
     */
    public Sudoku(String filename, int delay) {
        this.board = new Board(filename);
        this.delay = delay;
        this.ld = delay == 0 ? null : new LandscapeDisplay(this.board);
    }

    /**
     * Finds the smallest digit strictly greater than the cell's current value that
     * can legally be placed at the cell&apos;s position on {@link #board}, using
     * {@link Board#validValue(int, int, int)}. This supports backtracking: after trying
     * some values, call again to get the next untried candidate (search runs from
     * {@code cell.getValue() + 1} through {@code 9}).
     *
     * @param cell the cell to assign; must not be a locked given (locked cells always
     *             yield {@code 0})
     * @return the next valid value in range {@code 1}–{@code 9}, or {@code 0} if none remain
     */
    public int findNextValue(Cell cell) {
        if (cell.isLocked()) {
            return 0;
        }
        int row = cell.getRow();
        int col = cell.getCol();
        int start = cell.getValue() + 1;
        for (int v = start; v <= 9; v++) {
            if (this.board.validValue(row, col, v)) {
                return v;
            }
        }
        return 0;
    }

    /**
     * Finds the next unassigned cell using the MRV heuristic (minimum remaining values):
     * among all cells currently set to 0, choose the one with the fewest legal candidate
     * values.
     * <p>
     * This tends to reduce branching and backtracking because the most constrained cells
     * are resolved first. If any unassigned cell has zero legal candidates, the current
     * board state is a dead end and this method returns {@code null}.
     * </p>
     *
     * @return the chosen cell after assigning its first legal candidate, or {@code null}
     *         if no consistent next move exists
     */
    public Cell findNextCell() {
        Cell best = null;
        int bestOptions = Integer.MAX_VALUE;

        for (int r = 0; r < this.board.getRows(); r++) {
            for (int c = 0; c < this.board.getCols(); c++) {
                Cell cell = this.board.get(r, c);
                if (cell.getValue() != 0) {
                    continue;
                }
                int options = countViableValues(cell);
                if (options == 0) {
                    return null;
                }
                if (options < bestOptions) {
                    bestOptions = options;
                    best = cell;
                }
            }
        }

        if (best == null) {
            return null;
        }

        int next = findNextValue(best);
        if (next == 0) {
            return null;
        }
        this.board.set(best.getRow(), best.getCol(), next);
        return best;
    }

    /**
     * Counts legal values (1-9) for an unassigned cell.
     *
     * @param cell target cell
     * @return number of currently viable candidate values
     */
    private int countViableValues(Cell cell) {
        if (cell.isLocked() || cell.getValue() != 0) {
            return 0;
        }
        int row = cell.getRow();
        int col = cell.getCol();
        int count = 0;
        for (int v = 1; v <= 9; v++) {
            if (this.board.validValue(row, col, v)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Solves the current board using depth-first search with backtracking.
     * A stack tracks the path of assigned cells so that when a dead end is reached,
     * the algorithm can revisit the most recent decision and try its next value.
     *
     * @return {@code true} if a complete solution is found; {@code false} if no
     *         solution exists for the board's current locked values
     */
    public boolean solve() {
        return solveWithLimit(Integer.MAX_VALUE) == SolveOutcome.SOLVED;
    }

    /**
     * Solves with a maximum number of state-expansion iterations.
     * This is useful for simulation runs where some boards can take
     * extremely long to classify.
     *
     * @param maxIterations max number of iterations before timing out
     * @return solve outcome (solved, unsolvable, or timeout)
     */
    public SolveOutcome solveWithLimit(int maxIterations) {
        this.board.finished = false;
        Stack<Cell> stack = new Stack<>();
        int unspecified = this.board.getRows() * this.board.getCols() - this.board.numLocked();
        int iterations = 0;

        while (stack.size() < unspecified) {
            if (iterations >= maxIterations) {
                this.board.finished = true;
                return SolveOutcome.TIMEOUT;
            }
            iterations++;
            Cell next = findNextCell();
            redrawWithDelay();

            while (next == null && !stack.isEmpty()) {
                if (iterations >= maxIterations) {
                    this.board.finished = true;
                    return SolveOutcome.TIMEOUT;
                }
                iterations++;
                Cell cur = stack.pop();
                int candidate = findNextValue(cur);
                this.board.set(cur.getRow(), cur.getCol(), candidate);
                redrawWithDelay();
                if (candidate != 0) {
                    next = cur;
                }
            }

            if (next == null) {
                this.board.finished = true;
                return SolveOutcome.UNSOLVABLE;
            }
            stack.push(next);
        }
        this.board.finished = true;
        return SolveOutcome.SOLVED;
    }

    /**
     * Redraws the display and pauses according to delay.
     */
    private void redrawWithDelay() {
        if (this.delay <= 0 || this.ld == null) {
            return;
        }
        this.ld.repaint();
        try {
            Thread.sleep(this.delay);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Demonstration entry point that solves a random-empty board and board1.txt.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        Sudoku emptyBoard = new Sudoku(0, 0);
        System.out.println("--- Initial board: 0 locked values ---");
        System.out.println(emptyBoard.board);
        boolean emptySolved = emptyBoard.solve();
        System.out.println("--- Final board: 0 locked values ---");
        System.out.println(emptyBoard.board);
        System.out.println("Solved: " + emptySolved);
        System.out.println("Valid solution: " + emptyBoard.board.validSolution());
        System.out.println();

        Sudoku boardOne = new Sudoku("board1.txt", 0);
        System.out.println("--- Initial board: board1.txt ---");
        System.out.println(boardOne.board);
        boolean boardOneSolved = boardOne.solve();
        System.out.println("--- Final board: board1.txt ---");
        System.out.println(boardOne.board);
        System.out.println("Solved: " + boardOneSolved);
        System.out.println("Valid solution: " + boardOne.board.validSolution());
    }
}
