import java.util.Random;

/**
 * Random strategy - picks a random move.
 */
public class RandomStrategy implements Strategy {

    private Random random = new Random();

    @Override
    public String getMove(String playerMove) {
        int n = random.nextInt(3);
        if (n == 0) return "R";
        if (n == 1) return "P";
        return "S";
    }
}