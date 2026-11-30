import java.util.ArrayList;

// The 9 squares of one tic-tac-toe board, numbered 0-8 left to right, top to bottom.
// Each square holds "" (empty), "X", or "O". It can find a winner and tell if it's full.
public class Board {
    private String[] squares;

    public Board() {
        squares = new String[9];
        for (int i = 0; i < squares.length; i++) {
            squares[i] = "";
        }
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

    // Returns "X" or "O" if that mark has 3 in a row, otherwise "".
    // Checks the 3 rows, 3 columns, and 2 diagonals.
    public String findWinnerMark() {
        if (sameMark(0, 1, 2)) { return squares[0]; }
        if (sameMark(3, 4, 5)) { return squares[3]; }
        if (sameMark(6, 7, 8)) { return squares[6]; }
        if (sameMark(0, 3, 6)) { return squares[0]; }
        if (sameMark(1, 4, 7)) { return squares[1]; }
        if (sameMark(2, 5, 8)) { return squares[2]; }
        if (sameMark(0, 4, 8)) { return squares[0]; }
        if (sameMark(2, 4, 6)) { return squares[2]; }
        return "";
    }

    private boolean sameMark(int a, int b, int c) {
        return !squares[a].equals("")
                && squares[a].equals(squares[b])
                && squares[b].equals(squares[c]);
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
