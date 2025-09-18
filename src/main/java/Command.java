public interface Command {
    Command execute();

    /**
     * Called when an interruption, like a level-up dialog, is handled.
     */
    default void onLevelInterrupt() {
        // Do nothing by default. Commands can override this if they need to react.
    }
}
