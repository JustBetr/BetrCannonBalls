import org.powbot.api.Condition;
import org.powbot.api.Random;
import org.powbot.api.rt4.*;

public class Smelt implements Command {
    private final int FURNACE_ID = 16469;
    private final int SMELT_WIDGET_ID = 270;
    private final int[] CANNONBALL_COMPONENT_IDS = {14, 29, 38};
    private boolean hasStartedSmelting = false;

    @Override
    public Command execute() {
        // 1. If we have no more bars, our job is done. Go to the bank.
        if (Inventory.stream().name(Constants.STEEL_BAR).isEmpty()) {
            // We are done Smelting. Go to bank.
            this.hasStartedSmelting = false;
            return new GoToBank();
        }

        // 2. If we are smelting, do nothing.
        if (this.hasStartedSmelting) {
            return null;
        }

        // 3. We are not smelting yet. Check if the smelt widget is open.
        Component cannonballComponent = Components.stream().widget(SMELT_WIDGET_ID).id(CANNONBALL_COMPONENT_IDS).first();
        if (cannonballComponent.valid() && cannonballComponent.visible()) {
            Condition.sleep(Random.nextInt(1500, 3001));
            if (cannonballComponent.click()) {
                // We are smelting if this was successful.
                this.hasStartedSmelting = true;
                Condition.wait(() -> !cannonballComponent.visible(), 500, 10);
            }
            // Return after we potentially click the Cannonball Comp.
            return null;
        }

        // 4. If the widget is not open, interact with the furnace to open it.
        GameObject furnace = Objects.stream().id(FURNACE_ID).nearest().first();
        if (furnace.valid()) {
            Camera.turnTo(furnace);
            Condition.sleep(Random.nextInt(1000, 2001));
            if (furnace.interact("Smelt")) {
                Condition.wait(() -> Components.stream().widget(SMELT_WIDGET_ID).first().visible(), 500, 10);
            }
        }
        return null;
    }

    // Upon level interruption, reset our flag of smelting.
    // This should fall to the furnace step.
    @Override
    public void onLevelInterrupt() {
        this.hasStartedSmelting = false;
    }
}
