import org.powbot.api.Condition;
import org.powbot.api.Random;
import org.powbot.api.Tile;
import org.powbot.api.rt4.Camera;
import org.powbot.api.rt4.Movement;
import org.powbot.api.rt4.Players;

public class GoToBank implements Command {

    private final Tile bankTile = new Tile(3096, 3494, 0);

    @Override
    public Command execute() {
        if (Players.local().tile().equals(bankTile)) {
            return new OpenBank();
        }

        Condition.sleep(Random.nextInt(1000, 2000));
        Camera.turnTo(bankTile);
        Condition.sleep(Random.nextInt(1000, 2000));
        Movement.builder(bankTile).move();
        return null;
    }
}
