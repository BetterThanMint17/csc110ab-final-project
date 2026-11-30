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

    public boolean isFull() {
        return getEmptySquares().size() == 0;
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
