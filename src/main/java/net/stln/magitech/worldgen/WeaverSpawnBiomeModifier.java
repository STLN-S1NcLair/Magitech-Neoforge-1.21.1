package net.stln.magitech.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.stln.magitech.content.entity.EntityInit;

public record WeaverSpawnBiomeModifier() implements BiomeModifier {
    public static final MapCodec<WeaverSpawnBiomeModifier> CODEC = MapCodec.unit(WeaverSpawnBiomeModifier::new);

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || !biome.is(BiomeTags.IS_OVERWORLD)) {
            return;
        }
        var spawns = builder.getMobSpawnSettings();
        var monsters = spawns.getSpawner(MobCategory.MONSTER);
        boolean hasZombie = monsters.stream().anyMatch(spawn -> spawn.type == EntityType.ZOMBIE);
        boolean hasWeaver = monsters.stream().anyMatch(spawn -> spawn.type == EntityInit.WEAVER_ENTITY.get());
        if (hasZombie && !hasWeaver) {
            spawns.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityInit.WEAVER_ENTITY.get(), 15, 1, 1));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
