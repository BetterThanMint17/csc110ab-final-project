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
    void computerAnswersWithALegalMove() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "", Game.VS_COMPUTER_EASY, 3); // Ana goes first
        manager.makeMove(4);

        Game game = manager.getCurrentGame();
        assertEquals(2, game.getMoves().size());
        assertNotEquals(4, (int) game.getMoves().get(1));
        assertTrue(game.getCurrentPlayerName().equals("Ana"));
    }
}
