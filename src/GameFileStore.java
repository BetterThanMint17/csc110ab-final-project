import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Saves the GameManager's games to a text file and reads them back when the app opens.
// The board is never saved: each game is rebuilt by replaying its saved moves in order.
// BEYOND CSC110: this class reads and writes files, and uses try/catch for when that fails.
public class GameFileStore {
    private static final String NONE = "-"; // written when a game has no moves or no extras

    private String filePath;

    // Tests pass a different file so they never touch the real save file.
    public GameFileStore(String filePath) {
        this.filePath = filePath;
    }

    // Writes everything to the file. Returns "" if it worked, or a message if it didn't.
    public String save(GameManager manager) {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs(); // makes the data folder if it isn't there yet
        }
        // BEYOND CSC110: try/catch. If the file can't be written, Java jumps to the catch part.
        try {
            // BEYOND CSC110: a PrintWriter prints lines into a file, like System.out does on screen.
            PrintWriter writer = new PrintWriter(file, "UTF-8");
            if (manager.isPlayer1GoesFirstNext()) {
                writer.println("NEXT|player1");
            } else {
                writer.println("NEXT|player2");
            }
            for (Game game : manager.getHistory()) {
                writer.println("GAME|" + playersText(game) + "|" + game.getResult()
                        + "|" + movesText(game) + "|" + extrasText(game));
            }
            if (manager.hasGameInProgress()) {
                Game game = manager.getCurrentGame();
                writer.println("CURRENT|" + playersText(game)
                        + "|" + movesText(game) + "|" + extrasText(game));
            }
            writer.close();
            return "";
        } catch (IOException e) {
            return "Couldn't save your games to " + filePath + ".";
        }
    }

    // The fields every game line starts with: xName|oName|mode|size
    private String playersText(Game game) {
        return game.getXName() + "|" + game.getOName() + "|" + game.getMode()
                + "|" + game.getBoard().getSize();
    }

    // [0, 4, 8] becomes "0,4,8". No moves becomes "-".
    private String movesText(Game game) {
        String text = NONE;
        for (int move : game.getMoves()) {
            text = addToList(text, "" + move);
        }
        return text;
    }

    private String extrasText(Game game) {
        String text = NONE;
        for (String extra : game.getExtras()) {
            text = addToList(text, extra);
        }
        return text;
    }

    // Adds one item to a comma-separated list.
    private String addToList(String list, String item) {
        if (list.equals(NONE)) {
            return item;
        }
        return list + "," + item;
    }

    // Reads the file into a new GameManager. With no file yet, the manager starts empty.
    public GameManager load() {
        GameManager manager = new GameManager();
        try {
            // A Scanner can read a file line by line, the same way it reads the keyboard.
            Scanner scanner = new Scanner(new File(filePath), "UTF-8");
            while (scanner.hasNextLine()) {
                readLine(manager, scanner.nextLine());
            }
            scanner.close();
        } catch (IOException e) {
            // No save file yet (first run): start with empty history.
        }
        return manager;
    }

    // Puts one line of the file into the manager. Lines that don't make sense are skipped.
    private void readLine(GameManager manager, String line) {
        String[] parts = line.trim().split("\\|"); // "\\|" means: split at each | character
        if (parts[0].equals("NEXT") && parts.length == 2) {
            manager.setPlayer1GoesFirstNext(!parts[1].equals("player2"));
        } else if (parts[0].equals("GAME") && parts.length == 8) {
            Game game = rebuildGame(parts, parts[6], parts[7]);
            if (game == null) {
                return;
            }
            if (parts[5].equals(Game.FORFEIT)) {
                game.forfeit();
            }
            // The replay must end the way the file says it did, or the line is broken.
            if (game.isOver() && game.getResult().equals(parts[5])) {
                manager.addToHistory(game);
            }
        } else if (parts[0].equals("CURRENT") && parts.length == 7) {
            Game game = rebuildGame(parts, parts[5], parts[6]);
            if (game != null && !game.isOver()) {
                manager.setCurrentGame(game);
            }
        }
    }

    // Makes a fresh Game and replays every saved turn through the normal rules.
    // Returns null if the line is broken (a bad number, or a move the rules refuse).
    private Game rebuildGame(String[] parts, String movesText, String extrasText) {
        // BEYOND CSC110: a bad number or a square that doesn't exist makes Java "throw" an
        // error. Catching it here lets us skip that one line and keep loading the rest.
        try {
            int size = Integer.parseInt(parts[4]);
            if (size != 3 && size != 8) {
                return null;
            }
            Game game = new Game(parts[1], parts[2], parts[3], size);
            String[] moves = splitList(movesText);
            String[] extras = splitList(extrasText);
            for (int turn = 0; turn < moves.length; turn++) {
                replayExtras(game, extras, turn);
                int move = Integer.parseInt(moves[turn]);
                String error;
                if (move >= 0) {
                    error = game.makeMove(move);
                } else {
                    error = game.eraseSquare(-move - 1); // erases are saved as -(square + 1)
                }
                if (!error.isEmpty()) {
                    return null;
                }
            }
            replayExtras(game, extras, moves.length);
            return game;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String[] splitList(String text) {
        if (text.equals(NONE)) {
            return new String[0];
        }
        return text.split(",");
    }

    // Replays the extras (blocks and Chaos changes) that happened just before this turn.
    // An extra looks like "3:B:8": before turn 3, Block square 8. See Game.extras.
    private void replayExtras(Game game, String[] extras, int turn) {
        for (String extra : extras) {
            String[] parts = extra.split(":");
            if (Integer.parseInt(parts[0]) == turn) {
                int square = Integer.parseInt(parts[2]);
                if (parts[1].equals("B")) {
                    game.blockSquare(square);
                } else if (parts[1].equals("E")) {
                    game.chaosErase(square);
                } else if (parts[1].equals("M")) {
                    game.chaosMove(square, Integer.parseInt(parts[3]));
                }
            }
        }
    }
}
