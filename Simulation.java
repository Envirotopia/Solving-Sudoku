/*
file name:      Simulation.java
Authors:        Colin Maloney
last modified:  04/08/2026

Provides functionality for running Sudoku simulation experiments.

*/

public class Simulation {
    private static final int minLocked = 0;
    private static final int maxLocked = 40;
    private static final int trialsPerLocked = 5;
    private static final int maxIterations = 1_000_000;

    /**
     * Runs the experiment across a range of locked-value counts and prints
     * CSV-formatted aggregate outcomes and timing data.
     *
     * @param args optional command line overrides:
     *             args[0]=trials, args[1]=maxIterations,
     *             args[2]=minLocked, args[3]=maxLocked
     */
    public static void main(String[] args) {
        int min = minLocked;
        int max = maxLocked;
        int trials = trialsPerLocked;
        int iterationsLimit = maxIterations;

        if (args.length >= 1) {
            trials = Integer.parseInt(args[0]);
        }
        if (args.length >= 2) {
            iterationsLimit = Integer.parseInt(args[1]);
        }
        if (args.length >= 3) {
            min = Integer.parseInt(args[2]);
        }
        if (args.length >= 4) {
            max = Integer.parseInt(args[3]);
        }

        System.out.println("Sudoku Solve Simulation");
        System.out.println("trials_per_case=" + trials
                + ", max_iterations=" + iterationsLimit
                + ", locked_range=[" + min + "," + max + "]");
        System.out.println();
        System.out.println("locked,solved,unsolved,timeout,avg_ms_solved,avg_ms_non_timeout");

        for (int locked = min; locked <= max; locked++) {
            int solved = 0;
            int unsolved = 0;
            int timeout = 0;
            long solvedTimeNanos = 0L;
            long nonTimeoutNanos = 0L;
            int nonTimeoutCount = 0;

            for (int t = 0; t < trials; t++) {
                Sudoku game = new Sudoku(locked, 0);
                long start = System.nanoTime();
                Sudoku.SolveOutcome outcome = game.solveWithLimit(iterationsLimit);
                long elapsed = System.nanoTime() - start;

                if (outcome == Sudoku.SolveOutcome.SOLVED) {
                    solved++;
                    solvedTimeNanos += elapsed;
                    nonTimeoutNanos += elapsed;
                    nonTimeoutCount++;
                } else if (outcome == Sudoku.SolveOutcome.UNSOLVABLE) {
                    unsolved++;
                    nonTimeoutNanos += elapsed;
                    nonTimeoutCount++;
                } else {
                    timeout++;
                }
            }

            double avgMsSolved = solved == 0 ? -1.0 : (solvedTimeNanos / 1_000_000.0) / solved;
            double avgMsNonTimeout = nonTimeoutCount == 0 ? -1.0 : (nonTimeoutNanos / 1_000_000.0) / nonTimeoutCount;

            System.out.printf("%d,%d,%d,%d,%.3f,%.3f%n",
                    locked, solved, unsolved, timeout, avgMsSolved, avgMsNonTimeout);
        }
    }
}
