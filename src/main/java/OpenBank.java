import org.powbot.api.Condition;
import org.powbot.api.Random;
import org.powbot.api.rt4.Bank;
import org.powbot.api.rt4.Camera;
import org.powbot.api.rt4.GameObject;
import org.powbot.api.rt4.Objects;

public class OpenBank implements Command {

    private final int BANK_ID = 10355;

    @Override
    public Command execute() {
        if (Bank.opened()) {
            return new Banking();
        }

        GameObject bank = Objects.stream().id(BANK_ID).nearest().first();
        if (bank.valid()) {
            Condition.sleep(Random.nextInt(1000, 1500));
            Camera.turnTo(bank);
            Condition.sleep(Random.nextInt(1000, 1500));
            if (bank.click()) {
                Condition.wait(Bank::opened, 500, 10);
            }
        }
        return null;
    }
}
