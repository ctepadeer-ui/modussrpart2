package ua.sovietwatches.advancement;

import net.minecraft.advancements.CriteriaTriggers;

public class ModAdvancements {
    public static final SovietWatchTrigger WATCH_EVENT_TRIGGER = new SovietWatchTrigger();

    public static void registerTriggers() {
        CriteriaTriggers.register(WATCH_EVENT_TRIGGER);
    }
}
