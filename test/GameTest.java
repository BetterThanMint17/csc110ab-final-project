import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the rules of one tic-tac-toe game: turns, legal moves, and winning.
public class GameTest {

    @Test
    void turnsAlternateStartingWithX() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS);
        assertEquals("X", game.getCurrentMark());
        assertEquals("Ana", game.getCurrentPlayerName());

        game.makeMove(4);
        assertEquals("O", game.getCurrentMark());
        assertEquals("Ben", game.getCurrentPlayerName());
    }

    @Test
    void rejectsTakenSquareAndKeepsTheTurn() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS);
        game.makeMove(4);

        String error = game.makeMove(4);
        assertFalse(error.isEmpty());
        assertEquals("O", game.getCurrentMark());
        assertEquals(1, game.getMoves().size());
    }

    @Test
    void threeInARowWinsAndEndsTheGame() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS);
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
}
