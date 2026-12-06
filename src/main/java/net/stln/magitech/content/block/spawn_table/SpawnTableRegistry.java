package net.stln.magitech.content.block.spawn_table;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.stln.magitech.Magitech;

public final class SpawnTableRegistry {
    public static final ResourceKey<Registry<SpawnTable>> KEY = ResourceKey.createRegistryKey(Magitech.id("spawn_table"));

    private SpawnTableRegistry() {
    }

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(KEY, SpawnTable.CODEC);
    }
}
