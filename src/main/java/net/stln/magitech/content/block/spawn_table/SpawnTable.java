package net.stln.magitech.content.block.spawn_table;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Optional;

public record SpawnTable(List<Wave> waves) {
    public static final Codec<SpawnTable> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Wave.CODEC.listOf().fieldOf("waves").forGetter(SpawnTable::waves)
    ).apply(instance, SpawnTable::new));

    public record Wave(List<SpawnEntry> entries) {
        public static final Codec<Wave> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                SpawnEntry.CODEC.listOf().fieldOf("entries").forGetter(Wave::entries)
        ).apply(instance, Wave::new));
    }

    public record SpawnEntry(EntityType<?> entity, int countPerPlayer, int maxCountPerPlayer, SpawnMode mode, int intervalTicks) {
        public static final Codec<SpawnEntry> CODEC = RecordCodecBuilder.<SpawnEntry>create(instance -> instance.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(SpawnEntry::entity),
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("count_per_player").forGetter(SpawnEntry::countPerPlayer),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("max_count_per_player")
                        .forGetter((SpawnEntry entry) -> entry.maxCountPerPlayer() == entry.countPerPlayer()
                                ? Optional.empty() : Optional.of(entry.maxCountPerPlayer())),
                SpawnMode.CODEC.fieldOf("mode").forGetter(SpawnEntry::mode),
                Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("interval_ticks", 20).forGetter(SpawnEntry::intervalTicks)
        ).apply(instance, (entity, minCount, maxCount, mode, intervalTicks) ->
                new SpawnEntry(entity, minCount, maxCount.orElse(minCount), mode, intervalTicks))
        ).validate((SpawnEntry entry) -> entry.maxCountPerPlayer() >= entry.countPerPlayer()
                ? com.mojang.serialization.DataResult.success(entry)
                : com.mojang.serialization.DataResult.error(() -> "max_count_per_player must be at least count_per_player"));
    }

    public enum SpawnMode implements StringRepresentable {
        BURST("burst"),
        INTERVAL("interval");

        public static final Codec<SpawnMode> CODEC = StringRepresentable.fromEnum(SpawnMode::values);

        private final String name;

        SpawnMode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
