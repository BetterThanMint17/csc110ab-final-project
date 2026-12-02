// One blocked square: nobody may play on it for a few moves.
// It remembers who placed it and counts down by 1 every time a turn is taken.
public class Block {
    private int square;
    private String ownerMark; // "X" or "O": the player who placed the block
    private int movesLeft;

    public Block(int square, String ownerMark, int movesLeft) {
        this.square = square;
        this.ownerMark = ownerMark;
        this.movesLeft = movesLeft;
    }

    // Called after every turn (a placed piece or an erase).
    public void countDown() {
        movesLeft--;
    }

    public boolean isExpired() {
        return movesLeft <= 0;
    }

    public int getSquare() {
        return square;
    }

    public String getOwnerMark() {
        return ownerMark;
    }

    public int getMovesLeft() {
        return movesLeft;
    }
}
