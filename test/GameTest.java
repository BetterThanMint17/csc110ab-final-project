import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the rules of one tic-tac-toe game: turns, legal moves, and winning.
public class GameTest {

    @Test
    void turnsAlternateStartingWithX() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        assertEquals("X", game.getCurrentMark());
        assertEquals("Ana", game.getCurrentPlayerName());

        game.makeMove(4);
        assertEquals("O", game.getCurrentMark());
        assertEquals("Ben", game.getCurrentPlayerName());
    }

    @Test
    void rejectsTakenSquareAndKeepsTheTurn() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.makeMove(4);

        String error = game.makeMove(4);
        assertFalse(error.isEmpty());
        assertEquals("O", game.getCurrentMark());
        assertEquals(1, game.getMoves().size());
    }

    @Test
    void threeInARowWinsAndEndsTheGame() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.makeMove(0); // Ana X
        game.makeMove(3); // Ben O
        game.makeMove(1); // Ana X
        game.makeMove(4); // Ben O
        game.makeMove(2); // Ana X: top row

        assertTrue(game.isOver());
        assertEquals(Game.WIN, game.getResult());
        assertEquals("Ana", game.getWinnerName());
        assertFalse(game.makeMove(8).isEmpty()); // no moves after the game ends
    }

    @Test
    void bigBoardNeedsFiveInARow() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 8);
        // Square number = row * 8 + column. Ana (X) builds a diagonal 0, 9, 18, 27, 36.
        // Ben (O) gets 4 in a row on the top row (1, 2, 3, 4), which is not enough on 8x8.
        int[] moves = {0, 1, 9, 2, 18, 3, 27, 4};
        for (int square : moves) {
            game.makeMove(square);
        }
        assertFalse(game.isOver());
        assertFalse(game.makeMove(64).isEmpty()); // only squares 0-63 exist

        game.makeMove(36);
        assertEquals("Ana", game.getWinnerName());
    }
}
