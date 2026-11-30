// One player's wins, draws, and losses. Built fresh from the game history every time
// it's needed, so a game can never be counted twice.
public class PlayerTotals {
    private String name;
    private int wins;
    private int draws;
    private int losses;

    public PlayerTotals(String name) {
        this.name = name;
        this.wins = 0;
        this.draws = 0;
        this.losses = 0;
    }

    public void addWin() {
        wins++;
    }

    public void addDraw() {
        draws++;
    }

    public void addLoss() {
        losses++;
    }

    public String getName() {
        return name;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public int getLosses() {
        return losses;
    }

    public int getGamesPlayed() {
        return wins + draws + losses;
    }

    public String toString() {
        return name + ": " + wins + " W / " + draws + " D / " + losses + " L";
    }
}
