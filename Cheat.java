/**
 * Cheat strategy - always picks the move that beats the player.
 */
public class Cheat implements Strategy {

    @Override
    public String getMove(String playerMove) {
        switch (playerMove) {
            case "R": return "P";
            case "P": return "S";
            case "S": return "R";
            default:  return "R";
        }
    }
}