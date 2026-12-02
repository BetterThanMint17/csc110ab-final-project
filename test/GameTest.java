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
    void eraseRemovesOpponentPieceAndUsesTheTurn() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.makeMove(0);  // Ana X
        game.makeMove(4);  // Ben O
        assertEquals("", game.eraseSquare(4)); // Ana erases Ben's piece

        assertEquals("", game.getBoard().getMark(4));
        assertEquals("O", game.getCurrentMark()); // Ana's turn is used up
        assertEquals(1, game.getErasesLeft("X"));
    }

    @Test
    void erasedSquareIsLockedForOneTurnOnly() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.makeMove(0);  // Ana X
        game.makeMove(4);  // Ben O
        game.eraseSquare(4); // Ana erases square 4

        assertFalse(game.makeMove(4).isEmpty()); // Ben can't place there right away
        assertEquals("", game.makeMove(8));      // Ben plays somewhere else
        assertEquals("", game.makeMove(4));      // now the lock is over
    }

    @Test
    void cannotEraseOwnPieceOrMoreThanTwice() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.makeMove(0);  // Ana X
        game.makeMove(4);  // Ben O
        assertFalse(game.eraseSquare(0).isEmpty()); // Ana's own piece: not allowed
        game.eraseSquare(4); // erase 1
        game.makeMove(8);    // Ben O
        game.eraseSquare(8); // erase 2
        game.makeMove(5);    // Ben O
        assertFalse(game.eraseSquare(5).isEmpty()); // no erases left
        assertEquals(0, game.getErasesLeft("X"));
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

    @Test
    void blockedSquaresCantBePlayedAndBlockingDoesntUseATurn() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        assertEquals("", game.blockSquare(4));

        assertEquals("X", game.getCurrentMark()); // still Ana's turn
        assertFalse(game.makeMove(4).isEmpty());
        assertFalse(game.getPlayableSquares().contains(4));
        assertEquals(1, game.getBlocksLeft("X")); // one of her 2 used
    }

    @Test
    void blockRunsOutAfterThreeMovesOnTheOtherPlayersTurn() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 3);
        game.blockSquare(4); // Ana (X) blocks
        game.makeMove(0); // X
        game.makeMove(1); // O
        assertTrue(game.isBlocked(4)); // 1 move left
        game.makeMove(3); // X

        assertFalse(game.isBlocked(4));
        assertEquals("O", game.getCurrentMark()); // Ben gets the first chance at 4 and 8
        assertEquals("", game.makeMove(4));
    }

    @Test
    void blocksCanBeUsedOneAtATimeUntilTheTotalRunsOut() {
        Game game = new Game("Ana", "Ben", Game.TWO_PLAYERS, 8);
        assertEquals("", game.blockSquare(0));
        assertEquals("", game.blockSquare(1)); // a second one, same turn
        game.makeMove(10); // X
        game.makeMove(20); // O
        assertEquals("", game.blockSquare(2)); // more later, while the first ones still count down
        assertEquals("", game.blockSquare(3));

        assertEquals(0, game.getBlocksLeft("X")); // all 4 used
        assertFalse(game.blockSquare(4).isEmpty());
    }

    @Test
    void chaosEraseRemovesTheirPieceWithoutUsingATurn() {
        Game game = new Game("Ana", "Computer", Game.VS_COMPUTER_CHAOS, 3);
        game.makeMove(0); // Ana (X)

        assertFalse(game.chaosErase(4)); // empty square: not allowed
        assertTrue(game.chaosErase(0));
        assertTrue(game.getBoard().isEmpty(0));
        assertEquals("O", game.getCurrentMark()); // still the computer's turn
        assertEquals(1, game.getMoves().size()); // the cheat isn't in the history
        assertEquals(Game.CHAOS_CHEATS_3X3 - 1, game.getChaosCheatsLeft());
        assertFalse(game.makeMove(0).isEmpty()); // the cheater can't take the emptied square
        assertFalse(game.getPlayableSquares().contains(0));
    }

    @Test
    void chaosMoveNeverHandsTheOtherPlayerAWin() {
        Game game = new Game("Ana", "Computer", Game.VS_COMPUTER_CHAOS, 3);
        game.makeMove(0); // X
        game.makeMove(3); // O
        game.makeMove(1); // X
        game.makeMove(5); // O
        game.makeMove(4); // X has 0, 1, 4. Now it's O's turn.

        assertFalse(game.chaosMove(4, 2)); // would give X the top row
        assertEquals("X", game.getBoard().getMark(4)); // nothing changed
        assertTrue(game.getBoard().isEmpty(2));

        assertTrue(game.chaosMove(4, 8)); // harmless move is allowed
        assertEquals("X", game.getBoard().getMark(8));
        assertEquals(Game.CHAOS_CHEATS_3X3 - 1, game.getChaosCheatsLeft());
    }

    @Test
    void chaosStopsWhenCheatsRunOut() {
        Game game = new Game("Ana", "Computer", Game.VS_COMPUTER_CHAOS, 3);
        int[] oSquares = {1, 2, 3, 5, 7}; // never 3 in a row for O
        for (int i = 0; i < Game.CHAOS_CHEATS_3X3; i++) {
            game.makeMove(0); // X places on 0...
            assertTrue(game.chaosErase(0)); // ...and the computer quietly erases it
            game.makeMove(oSquares[i]);
        }
        game.makeMove(0);
        assertFalse(game.chaosErase(0)); // no cheats left
        assertEquals(0, game.getChaosCheatsLeft());
    }
}
