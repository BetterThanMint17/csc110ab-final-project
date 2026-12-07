import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the rules GameManager enforces: valid names, who goes first, and the computer's moves.
public class GameManagerTest {

    @Test
    void rejectsBadNamesAndAcceptsGoodOnes() {
        GameManager manager = new GameManager();
        assertFalse(manager.checkNames("  ", "Ben", Game.TWO_PLAYERS).isEmpty());
        assertFalse(manager.checkNames("Ana", "ana", Game.TWO_PLAYERS).isEmpty());
        assertFalse(manager.checkNames("Ana", "Computer", Game.TWO_PLAYERS).isEmpty());
        assertFalse(manager.checkNames("A|na", "Ben", Game.TWO_PLAYERS).isEmpty());
        assertEquals("", manager.checkNames("Ana", "Ben", Game.TWO_PLAYERS));
    }

    @Test
    void firstPlayerSwitchesEachNewGame() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        assertEquals("Ana", manager.getCurrentGame().getXName());

        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        assertEquals("Ben", manager.getCurrentGame().getXName());
    }

    // Helper: whoever is X wins with the top row (squares 0, 1, 2).
    private void playTopRowWin(GameManager manager) {
        manager.makeMove(0);
        manager.makeMove(3);
        manager.makeMove(1);
        manager.makeMove(4);
        manager.makeMove(2);
    }

    @Test
    void filterMatchesPlayerIgnoringCaseAndMode() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        playTopRowWin(manager);
        manager.startGame("Cleo", "Dee", Game.TWO_PLAYERS, 3);
        playTopRowWin(manager);

        assertEquals(1, manager.filterGames(" ANA ", GameManager.ALL_MODES).size());
        assertEquals(2, manager.filterGames("", Game.TWO_PLAYERS).size());
        assertEquals(0, manager.filterGames("", Game.VS_COMPUTER_EASY).size());
    }

    @Test
    void totalsCountEachGameOnceForBothPlayers() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3); // Ana is X and wins
        playTopRowWin(manager);
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3); // Ben is X and wins
        playTopRowWin(manager);

        PlayerTotals ana = manager.getTotals().get(0);
        assertEquals("Ana", ana.getName());
        assertEquals(1, ana.getWins());
        assertEquals(1, ana.getLosses());
        assertEquals(2, manager.getTotals().size());
    }

    @Test
    void hintTakesTheWinningSquareFirst() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        manager.makeMove(0); // X
        manager.makeMove(3); // O
        manager.makeMove(1); // X: 0 and 1, so 2 wins (O could also win at 5)
        manager.makeMove(4); // O
        assertEquals(2, manager.getHintSquare());
    }

    @Test
    void hintBlocksTheOpponentsWin() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        manager.makeMove(0); // X
        manager.makeMove(3); // O
        manager.makeMove(8); // X
        manager.makeMove(4); // O: 3 and 4, so O wins at 5 unless X blocks
        assertEquals(5, manager.getHintSquare());
    }

    @Test
    void hintStartsInTheCenterOfAnEmptyBoard() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        assertEquals(4, manager.getHintSquare());
    }

    @Test
    void hintSkipsTheLockedSquare() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        manager.makeMove(0);    // X
        manager.makeMove(4);    // O
        manager.eraseSquare(4); // X erases the center, so it's locked for O
        assertNotEquals(4, manager.getHintSquare()); // without the lock, the hint would be 4
    }

    @Test
    void hardComputerBlocksYourWin() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "", Game.VS_COMPUTER_HARD, 3); // Ana goes first
        manager.makeMove(0); // Ana
        manager.playComputerIfItsTurn(); // Hard answers in the center (square 4)
        manager.makeMove(1); // Ana now threatens the top row at square 2
        manager.playComputerIfItsTurn();
        assertEquals("O", manager.getCurrentGame().getBoard().getMark(2));
    }

    @Test
    void computerAnswersWithALegalMove() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "", Game.VS_COMPUTER_EASY, 3); // Ana goes first
        manager.makeMove(4);
        assertTrue(manager.isComputersTurn()); // the computer waits for the screen's pause
        manager.playComputerIfItsTurn();

        Game game = manager.getCurrentGame();
        assertEquals(2, game.getMoves().size());
        assertNotEquals(4, (int) game.getMoves().get(1));
        assertTrue(game.getCurrentPlayerName().equals("Ana"));
    }

    @Test
    void forfeitGivesTheLossToThePlayerWhoseTurnItIs() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3); // Ana is X
        manager.makeMove(0); // Ana
        manager.makeMove(4); // Ben, so now it's Ana's turn
        manager.forfeitCurrentGame();

        assertEquals(1, manager.getHistory().size());
        Game game = manager.getHistory().get(0);
        assertEquals(Game.FORFEIT, game.getResult());
        assertEquals("Ben", game.getWinnerName());
        assertEquals("Ana", game.getLoserName());
    }

    @Test
    void forfeitWithNoMovesIsThrownAway() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3);
        manager.forfeitCurrentGame();
        assertEquals(0, manager.getHistory().size());
        assertFalse(manager.hasGameInProgress());
    }

    @Test
    void humanLosesAForfeitEvenOnTheComputersTurn() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "", Game.VS_COMPUTER_EASY, 3); // Ana goes first
        manager.makeMove(4); // now it's the computer's turn
        manager.forfeitCurrentGame();
        assertEquals(GameManager.COMPUTER_NAME, manager.getHistory().get(0).getWinnerName());
    }
}
