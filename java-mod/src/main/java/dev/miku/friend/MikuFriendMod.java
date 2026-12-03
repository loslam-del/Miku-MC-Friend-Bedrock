package dev.miku.friend;

import dev.miku.friend.entity.MikuEntity;
import dev.miku.friend.ai.MikuGoals;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.entity.EntityType;

public final class MikuFriendMod implements ModInitializer {
    public static final String MOD_ID = "miku_friend";
    public static final Identifier MIKU_ID = Identifier.of(MOD_ID, "miku");
    public static final EntityType<MikuEntity> MIKU = Registry.register(
            Registries.ENTITY_TYPE, MIKU_ID,
            FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, MikuEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.75f)).trackRangeBlocks(64).trackedUpdateRate(2).build());

    @Override public void onInitialize() {
        FabricDefaultAttributeRegistry.register(MIKU, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0));
        MikuSystems.register();
    }
}
