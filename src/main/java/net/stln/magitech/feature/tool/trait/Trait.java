package net.stln.magitech.feature.tool.trait;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.stln.magitech.MagitechRegistries;
import net.stln.magitech.content.network.TraitActionPayload;
import net.stln.magitech.content.network.TraitBlockBreakVFXPayload;
import net.stln.magitech.content.network.TraitEntityKillVFXPayload;
import net.stln.magitech.effect.visual.preset.BlockVFX;
import net.stln.magitech.effect.visual.preset.EntityVFX;
import net.stln.magitech.effect.visual.preset.PointVFX;
import net.stln.magitech.feature.tool.material.MaterialInit;
import net.stln.magitech.feature.tool.material.ToolMaterial;
import net.stln.magitech.feature.tool.material.ToolMaterialLike;
import net.stln.magitech.feature.tool.property.ToolProperties;
import net.stln.magitech.feature.tool.property.modifier.ToolPropertyModifier;
import net.stln.magitech.helper.ComponentHelper;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Trait implements TraitLike {
    public static final Codec<Trait> CODEC = MagitechRegistries.TRAIT.byNameCodec();
    public static final StreamCodec<RegistryFriendlyByteBuf, Trait> STREAM_CODEC = ByteBufCodecs.registry(MagitechRegistries.Keys.TRAIT);

    public List<ToolPropertyModifier> modifyProperty(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
        return new ArrayList<>();
    }

    /**
     * Handles durability damage before vanilla processing. Return true to consume the event.
     * バニラの処理前に耐久ダメージを処理する。処理済みの場合は true を返す。
     */
    public boolean handleDurabilityDamage(ItemStack stack, ServerLevel level, LivingEntity entity, int traitLevel, int amount) {
        return false;
    }

    public void modifyAttribute(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, List<ItemAttributeModifiers.Entry> entries) {
    }

    public Boolean modifyCorrectTool(ItemStack stack, int traitLevel, BlockState blockState) {
        return null;
    }

    public float modifyMiningSpeed(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos) {
        return 1.0F;
    }

    public boolean effectEnabled(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
        return false;
    }

    public void onBreakBlock(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, int damageAmount, boolean isInitial) {
        if (!isInitial) {
            SoundType soundType = level.getBlockState(pos).getSoundType(level, pos, player);
            level.playSound(player, pos, soundType.getBreakSound(), SoundSource.PLAYERS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            level.addDestroyBlockEffect(pos, blockState);
        }
    }

    public void addBlockBreakVFX(Player player, Level level, ItemStack stack, BlockState blockState, BlockPos pos) {
        if (!level.isClientSide) {
            TraitBlockBreakVFXPayload payload = new TraitBlockBreakVFXPayload(pos, player.getUUID(), this);
            PacketDistributor.sendToAllPlayers(payload);
        }
    }

    public void addEntityKillVFX(Player player, Level level, ItemStack stack, Vec3 pos) {
        if (!level.isClientSide) {
            TraitEntityKillVFXPayload payload = new TraitEntityKillVFXPayload(pos.toVector3f(), player.getUUID(), this);
            PacketDistributor.sendToAllPlayers(payload);
        }
    }

    public void emitBlockBreakParticle(Level level, BlockPos pos, BlockState blockState) {
        BlockVFX.traitBreak(level, this, pos.getCenter(), 10);
    }

    public void additionalBlockBreak(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, Set<BlockPos> posSet, int damageAmount, Direction direction, boolean simulate) {
        posSet.add(pos);
    }

    public void modifyEnchantmentOnBlockLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, List<ItemStack> lootStack) {
    }

    public void onBlockLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, List<ItemEntity> loots) {

    }

    public void onEntityLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, List<ItemEntity> loots) {

    }

    // EXP倍率で指定すること
    public double modifyExpOnBlockLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, List<ItemStack> lootStack, int exp) {
        return 1.0;
    }

    public List<ItemStack> setItemOnBlockLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, List<ItemStack> lootStack) {
        return List.of();
    }

    public List<ItemStack> addItemOnBlockLooting(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, BlockState blockState, BlockPos pos, List<ItemStack> lootStack) {
        return List.of();
    }

    public int addEnchantments(ItemStack stack, int traitLevel, ToolProperties properties, Holder<Enchantment> enchantmentHolder, int enchantmentLevel) {
        return 0;
    }

    public int enhanceEnchantments(ItemStack stack, int traitLevel, ToolProperties properties, Holder<Enchantment> enchantmentHolder, int enchantmentLevel) {
        return 0;
    }

    public void onCastSpell(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties) {
    }

    public void onDamageEntity(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, Entity target) {
    }

    public void traitAction(Player player, Level level, Entity target, Vec3 lookingPos, ItemStack stack, int traitLevel, ToolProperties properties, InteractionHand hand, boolean isHost) {
        int id = target != null ? target.getId() : -1;
        if (isHost) {
            if (level.isClientSide) {
                PacketDistributor.sendToServer(new TraitActionPayload(hand == InteractionHand.MAIN_HAND, id, lookingPos, player.getUUID()));
            } else {
                PacketDistributor.sendToAllPlayers(new TraitActionPayload(hand == InteractionHand.MAIN_HAND, id, lookingPos, player.getUUID()));
            }
        }
    }

    public void handTick(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, boolean isHost) {
        if (level.isClientSide && effectEnabled(player, level, stack, traitLevel, properties)) {
            EntityVFX.powerupAura(level, this, player, 0.5F);
        }
    }

    public void inventoryTick(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, boolean isHost) {
    }

    public void onRepair(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, int repairAmount) {
    }

    public void testRepair(Player player, Level level, ItemStack stack, int traitLevel, ToolProperties properties, int repairAmount) {
    }

    public abstract Color getColor();

    public Color getPrimary() {
        return new Color(0xFFFFFF);
    }

    public Color getSecondary() {
        return new Color(0xFFFFFF);
    }

    public abstract ResourceLocation getKey();

    public Component getName() {
        ResourceLocation key = getKey();
        return Component.translatable("trait." + key.getNamespace() + "." + key.getPath());
    }

    public MutableComponent getComponent() {
        return getName().copy().withColor(getColor().getRGB());
    }

    public void addDescription(List<Component> components) {
        ResourceLocation key = this.getKey();
        MutableComponent component = Component.translatable("trait." + key.getNamespace() + ".description." + key.getPath());
        String[] lines = component.getString().split("\n");

        for (String line : lines) {
            components.add(Component.literal(line).withColor(0x808080));
        }
    }

    public int getMaxLevel() {
        return -1;
    }

    @Override
    public @NotNull Trait asTrait() {
        return this;
    }
}
