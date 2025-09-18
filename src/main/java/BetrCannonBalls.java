import org.powbot.api.Color;
import org.powbot.api.event.InventoryChangeEvent;
import org.powbot.api.event.SkillLevelUpEvent;
import org.powbot.api.rt4.*;
import org.powbot.api.rt4.walking.model.Skill;
import org.powbot.api.script.AbstractScript;
import org.powbot.api.script.ScriptCategory;
import org.powbot.api.script.ScriptManifest;
import org.powbot.api.script.paint.Paint;
import org.powbot.api.script.paint.PaintBuilder;

@ScriptManifest(
        name = "BetrCannonBalls",
        description = "Crafts Cannonballs at Edgeville. Start the script in Edgeville bank.",
        category = ScriptCategory.MoneyMaking,
        version = "0.1.0"
)
public class BetrCannonBalls extends AbstractScript {
    private Command command = new GoToBank();

    private long totalCannonballsMade = 0;
    private long cannonballPrice = 0;
    private long totalProfit = 0;
    private long gpPerHour = 0;

    @com.google.common.eventbus.Subscribe
    public void onSkillLevelUp(SkillLevelUpEvent event) {
        command.onLevelInterrupt();
    }

    @com.google.common.eventbus.Subscribe
    public void onInventoryChange(InventoryChangeEvent event) {
        if (event.getItemId() == Constants.CANNONBALL_ID) {
            final int delta = event.getQuantityChange();
            if (delta > 0 && command instanceof Smelt) {
                totalCannonballsMade += delta;
                totalProfit = cannonballPrice * totalCannonballsMade;
                gpPerHour = totalProfit * 3600000 / this.getController().getRuntime(true);
            }
        }
    }

    @Override
    public void onStart() {
        cannonballPrice = GrandExchange.getItemPrice("Cannonball");
        final Paint p = PaintBuilder.newBuilder()
                .x(50)
                .y(50)
                .backgroundColor(Color.rgb(0, 0, 0))
                .addString("Status           : ", () -> command.getClass().getSimpleName())
                .addString("Total Cannonballs: ", () -> String.format("%,d", totalCannonballsMade))
                .addString("Total Profit     : ", () -> String.format("%,d", totalProfit))
                .addString("Estimated GP/H   : ", () -> String.format("%,d", gpPerHour))
                .trackSkill(Skill.Smithing)
                .build();
        addPaint(p);

        if (!Movement.running()) {
            Movement.running(true);
        }
    }

    @Override
    public void poll() {
        if (Game.tab() != Game.Tab.INVENTORY) {
            Game.tab(Game.Tab.INVENTORY);
        }

        Command newCommand = command.execute();
        if (newCommand != null) {
            command = newCommand;
        }
    }

    public static void main(String[] args) {
        new BetrCannonBalls().startScript();
    }
}
