import org.powbot.api.Condition;
import org.powbot.api.Notifications;
import org.powbot.api.Random;
import org.powbot.api.rt4.Bank;
import org.powbot.api.rt4.Inventory;
import org.powbot.mobile.script.ScriptManager;

public class Banking implements Command {

//    public static boolean shouldAddToTotal = false;

    @Override
    public Command execute() {
        if (Bank.opened()) {
            Bank.currentTab(0);

            // Deposit everything except the ammo moulds.
            if (Inventory.stream().filter(it -> {
                final boolean isAmmoMould = it.name().equals(Constants.DOUBLE_AMMO_MOULD) || it.name().equals(Constants.AMMO_MOULD);
                return isAmmoMould;
            }).count() == 1) {
                Condition.sleep(Random.nextInt(1000, 1500));
                Bank.depositAllExcept(Constants.DOUBLE_AMMO_MOULD, Constants.AMMO_MOULD);
            }

            // Ensure we have a ammo mould.
            boolean hasDoubleMould = Inventory.stream().name(Constants.DOUBLE_AMMO_MOULD).isNotEmpty();
            boolean hasSingleMould = Inventory.stream().name(Constants.AMMO_MOULD).isNotEmpty();
            if (!hasDoubleMould || !hasSingleMould) {
                Condition.sleep(Random.nextInt(1000, 1500));

                // We don't have any mould in inventory. Get one, check for double first.
                if (!Bank.withdraw(Constants.DOUBLE_AMMO_MOULD, 1)) {
                    Bank.withdraw(Constants.AMMO_MOULD, 1);
                }
            }

            // If we have the mould, withdraw steel bars.
            hasDoubleMould = Inventory.stream().name(Constants.DOUBLE_AMMO_MOULD).isNotEmpty();
            hasSingleMould = Inventory.stream().name(Constants.AMMO_MOULD).isNotEmpty();
            boolean hasSteelbars = Inventory.stream().name(Constants.STEEL_BAR).isNotEmpty();
            if ((hasDoubleMould || hasSingleMould) && !hasSteelbars) {
                Condition.sleep(Random.nextInt(1000, 1500));
                if (Bank.stream().name(Constants.STEEL_BAR).isNotEmpty()) {
                    Bank.withdraw(Constants.STEEL_BAR, Bank.Amount.ALL);
                } else {
                    Notifications.showNotification(String.format("Out of supplies (%s)", Constants.STEEL_BAR));
                    Condition.sleep(Random.nextInt(2000, 3000));
                    ScriptManager.INSTANCE.stop();
                }
            }

            // If we have materials, close the bank and go to the furnace.
            hasDoubleMould = Inventory.stream().name(Constants.DOUBLE_AMMO_MOULD).isNotEmpty();
            hasSingleMould = Inventory.stream().name(Constants.AMMO_MOULD).isNotEmpty();
            hasSteelbars = Inventory.stream().name(Constants.STEEL_BAR).isNotEmpty();
            if ((hasDoubleMould || hasSingleMould) && hasSteelbars) {
                Condition.sleep(Random.nextInt(1000, 1500));
                Bank.close();
                return new GoToFurnace();
            }
        }

        return null;
    }
}