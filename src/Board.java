import java.util.ArrayList;

// The squares of one board: 3x3 (3 in a row wins) or 8x8 (5 in a row wins).
// Squares are numbered left to right, top to bottom: square = row * size + column.
// Each square holds "" (empty), "X", or "O". It can find a winner and tell if it's full.
public class Board {
    private int size;
    private int winLength;
    private String[] squares;

    public Board(int size) {
        this.size = size;
        if (size == 3) {
            winLength = 3;
        } else {
            winLength = 5;
        }
        squares = new String[size * size];
        for (int i = 0; i < squares.length; i++) {
            squares[i] = "";
        }
    }

    public int getSize() {
        return size;
    }

    public int getWinLength() {
        return winLength;
    }

    public int getSquareCount() {
        return squares.length;
    }

    public boolean isEmpty(int square) {
        return squares[square].equals("");
    }

    public void place(int square, String mark) {
        squares[square] = mark;
    }

    public String getMark(int square) {
        return squares[square];
    }

    // Returns "X" or "O" if that mark has winLength in a row, otherwise "".
    // From every square, looks right, down, down-right, and down-left.
    public String findWinnerMark() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (lineFrom(row, col, 0, 1) || lineFrom(row, col, 1, 0)
                        || lineFrom(row, col, 1, 1) || lineFrom(row, col, 1, -1)) {
                    return squares[row * size + col];
                }
            }
        }
        return "";
    }

    // True if winLength squares in a row, starting at (row, col) and stepping by
    // (rowStep, colStep) each time, all hold the same non-empty mark.
    private boolean lineFrom(int row, int col, int rowStep, int colStep) {
        String mark = squares[row * size + col];
        if (mark.equals("")) {
            return false;
        }
        for (int i = 1; i < winLength; i++) {
            int r = row + i * rowStep;
            int c = col + i * colStep;
            if (r < 0 || r >= size || c < 0 || c >= size) {
                return false; // the line runs off the board
            }
            if (!squares[r * size + c].equals(mark)) {
                return false;
            }
        }
        return true;
    }

    // Empties a square again (used to "try out" a move and take it back).
    public void clear(int square) {
        squares[square] = "";
    }

    // How well a square lines up with this mark's pieces. In each of the 4 directions, counts
    // the mark's pieces touching the square on both sides, and adds that count squared
    // (so 3 in one line scores more than 1+1+1 spread out).
    public int scoreSquare(int square, String mark) {
        int row = square / size;
        int col = square % size;
        int score = 0;
        int[] rowSteps = {0, 1, 1, 1};
        int[] colSteps = {1, 0, 1, -1};
        for (int d = 0; d < 4; d++) {
            int line = runLength(row, col, rowSteps[d], colSteps[d], mark)
                    + runLength(row, col, -rowSteps[d], -colSteps[d], mark);
            score = score + line * line;
        }
        return score;
    }

    // Counts how many of this mark sit next to (row, col) in a straight line in one direction.
    private int runLength(int row, int col, int rowStep, int colStep, String mark) {
        int count = 0;
        int r = row + rowStep;
        int c = col + colStep;
        while (r >= 0 && r < size && c >= 0 && c < size && squares[r * size + c].equals(mark)) {
            count++;
            r = r + rowStep;
            c = c + colStep;
        }
        return count;
    }

    // How far a square is from the middle of the board (0 = the very center).
    // Uses doubled distances so the middle of an 8x8 board works without decimals.
    public int distanceFromCenter(int square) {
        int row = square / size;
        int col = square % size;
        return Math.abs(2 * row - (size - 1)) + Math.abs(2 * col - (size - 1));
    }

    public boolean isFull() {
        return getEmptySquares().size() == 0;
    }

    // Every square that holds this mark ("X" or "O").
    public ArrayList<Integer> getSquaresWithMark(String mark) {
        ArrayList<Integer> found = new ArrayList<Integer>();
        for (int i = 0; i < squares.length; i++) {
            if (squares[i].equals(mark)) {
                found.add(i);
            }
        }
        return found;
    }

    public ArrayList<Integer> getEmptySquares() {
        ArrayList<Integer> empty = new ArrayList<Integer>();
        for (int i = 0; i < squares.length; i++) {
            if (isEmpty(i)) {
                empty.add(i);
            }
        }
        return empty;
    }
}
