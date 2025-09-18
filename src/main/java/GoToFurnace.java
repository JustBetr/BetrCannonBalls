import org.powbot.api.Tile;
import org.powbot.api.rt4.Movement;
import org.powbot.api.rt4.Players;

public class GoToFurnace implements Command {

    private final Tile furnaceTile = new Tile(3109, 3499, 0);

    @Override
    public Command execute() {
        if (Players.local().tile().equals(furnaceTile)) {
            return new Smelt();
        }

        Movement.builder(furnaceTile).move();
        return null;
    }
}
