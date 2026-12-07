import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.PrintWriter;
import org.junit.jupiter.api.Test;

// Tests saving games to a file and reading them back (the save -> reopen round trip).
public class GameFileStoreTest {
    private static final String TEST_FILE = "out/test-games.txt";

    @Test
    void savedGamesComeBackTheSameAfterLoading() {
        GameManager manager = new GameManager();
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3); // Ana is X and wins the top row
        manager.makeMove(0);
        manager.makeMove(3);
        manager.makeMove(1);
        manager.makeMove(4);
        manager.makeMove(2);
        manager.startGame("Ana", "Ben", Game.TWO_PLAYERS, 3); // Ben is X; left unfinished
        manager.makeMove(4); // Ben
        manager.makeMove(0); // Ana
        manager.eraseSquare(0); // Ben erases Ana's piece
        manager.blockSquare(8); // Ana blocks a square (doesn't use her turn)

        GameFileStore store = new GameFileStore(TEST_FILE);
        assertEquals("", store.save(manager));
        GameManager loaded = store.load();

        assertEquals(1, loaded.getHistory().size());
        assertEquals("Ana", loaded.getHistory().get(0).getWinnerName());
        Game current = loaded.getCurrentGame();
        assertEquals("Ana", current.getCurrentPlayerName());
        assertEquals("X", current.getBoard().getMark(4));
        assertTrue(current.getBoard().isEmpty(0));
        assertEquals(0, current.getLockedSquare());
        assertTrue(current.isBlocked(8));
        assertEquals(1, current.getErasesLeft("X"));
        assertEquals(manager.isPlayer1GoesFirstNext(), loaded.isPlayer1GoesFirstNext());
    }

    @Test
    void brokenLinesAreSkippedAndGoodLinesAreKept() throws Exception {
        PrintWriter writer = new PrintWriter(TEST_FILE, "UTF-8");
        writer.println("GAME|Ana|Ben|Two Players|3|win|0,3,1,4,2|-");
        writer.println("GAME|Ana|Ben|Two Players|3|win|0,0,1|-"); // square 0 played twice
        writer.println("GAME|Ana|Ben|Two Players|3|draw|0,3,1,4,2|-"); // really a win, not a draw
        writer.println("this line is nonsense");
        writer.println("GAME|Ben|Ana|Two Players|3|forfeit|4,0|-");
        writer.close();

        GameManager loaded = new GameFileStore(TEST_FILE).load();
        assertEquals(2, loaded.getHistory().size());
        assertEquals("Ana", loaded.getHistory().get(1).getWinnerName()); // Ben's turn, so Ben forfeited
    }

    @Test
    void missingFileStartsWithEmptyHistory() {
        new File(TEST_FILE).delete();
        GameManager loaded = new GameFileStore(TEST_FILE).load();
        assertEquals(0, loaded.getHistory().size());
        assertFalse(loaded.hasGameInProgress());
    }

    // The sample file the instructor gets must load completely.
    @Test
    void sampleFileLoadsEveryGame() {
        GameManager loaded = new GameFileStore("data/sample-games.txt").load();
        assertEquals(7, loaded.getHistory().size());
        assertTrue(loaded.hasGameInProgress());
    }
}
