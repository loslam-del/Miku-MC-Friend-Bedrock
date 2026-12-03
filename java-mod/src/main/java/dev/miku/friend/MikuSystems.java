package dev.miku.friend;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class MikuSystems {
    private MikuSystems() {}
    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            // Central scheduler for ambient behavior, world events and task planning.
            // Entity-specific perception and movement run from MikuEntity.tick().
        });
    }
}
