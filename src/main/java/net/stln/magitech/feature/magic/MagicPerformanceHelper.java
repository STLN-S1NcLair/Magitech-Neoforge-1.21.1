package net.stln.magitech.feature.magic;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.stln.magitech.MagitechRegistries;
import net.stln.magitech.content.entity.status.AttributeInit;
import net.stln.magitech.content.item.tool.toolitem.SpellCasterItem;
import net.stln.magitech.feature.element.Element;
import net.stln.magitech.feature.magic.spell.ISpell;
import net.stln.magitech.feature.magic.spell.SpellConfig;
import net.stln.magitech.feature.magic.spell.property.SpellProperty;
import net.stln.magitech.feature.magic.spell.property.SpellPropertyInit;
import net.stln.magitech.feature.tool.property.AttributeToolProperty;
import net.stln.magitech.feature.tool.property.IToolProperty;
import net.stln.magitech.feature.tool.property.ToolProperties;
import net.stln.magitech.helper.CombatHelper;
import net.stln.magitech.helper.ComponentHelper;
import net.stln.magitech.helper.DataMapHelper;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MagicPerformanceHelper {
    private static double getSpellAttributeValue(LivingEntity caster, @Nullable ItemStack wand, Holder<Attribute> attribute) {
        double value = caster.getAttributeValue(attribute);
        if (!(caster instanceof Player player) || wand == null) return value;

        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        ItemStack activeWand = mainHand.getItem() instanceof SpellCasterItem ? mainHand
                : offHand.getItem() instanceof SpellCasterItem ? offHand
                : ItemStack.EMPTY;
        if (activeWand.isEmpty() || (!mainHand.equals(wand) && !offHand.equals(wand))) return value;

        AttributeInstance attributeInstance = caster.getAttribute(attribute);
        if (attributeInstance == null) return value;

        Set<ResourceLocation> handledModifiers = new HashSet<>();
        for (ItemStack heldStack : List.of(mainHand, offHand)) {
            if (!(heldStack.getItem() instanceof SpellCasterItem spellCasterItem)) continue;

            ToolProperties properties = spellCasterItem.getAppliedProperties(player, player.level(), heldStack);
            ResourceLocation toolTypeKey = MagitechRegistries.TOOL_TYPE.getKey(spellCasterItem.getToolType());
            for (Map.Entry<IToolProperty<?>, Object> propertyEntry : properties.getValues().entrySet()) {
                if (!(propertyEntry.getKey() instanceof AttributeToolProperty<?> attributeToolProperty)
                        || !attributeToolProperty.getAttribute(properties).equals(attribute)) {
                    continue;
                }

                ResourceLocation propertyKey = MagitechRegistries.TOOL_PROPERTY.getKey(attributeToolProperty);
                ResourceLocation modifierId = propertyKey.withPrefix(toolTypeKey.getPath() + "_");
                if (!handledModifiers.add(modifierId)) continue;

                AttributeModifier appliedModifier = attributeInstance.getModifier(modifierId);
                if (appliedModifier != null) value -= appliedModifier.amount();

                if (heldStack == activeWand && !ComponentHelper.isBroken(heldStack)) {
                    value += attributeToolProperty.apply(properties);
                }
            }
        }
        return value;
    }

    // Warning: 引数costはデフォルトマナコストを入れる
    // 除算で求める速度系(チャージ速度、クールダウン速度)、マナ効率などに使用
    public static float getEffectiveSpellPropertyWithDivide(LivingEntity caster, @Nullable ItemStack wand, float cost, float value, Holder<Attribute> speedAttribute) {
        double coefficient = getSpellAttributeValue(caster, wand, speedAttribute);
        return (float) (value / coefficient);
    }

    public static float getEffectiveSpellProperty(LivingEntity caster, @Nullable ItemStack wand, float cost, float value, Holder<Attribute> coefficientAttribute) {
        double coefficient = getSpellAttributeValue(caster, wand, coefficientAttribute);
        return (float) (value * coefficient);
    }

    public static<T extends Number>  float getEffectiveSpellProperty(LivingEntity caster, @Nullable ItemStack wand, ISpell spell, SpellProperty<T> key, Holder<Attribute> coefficientAttribute) {
        SpellConfig config = spell.getConfig();
        return getEffectiveSpellProperty(caster, wand, getEffectiveCost(caster, wand, spell), config.properties().get(key).floatValue(), coefficientAttribute);
    }

    // 敵の属性倍率を考慮した実効ダメージ値
    public static float getEffectiveMagicDamage(LivingEntity caster, @Nullable ItemStack wand, float cost, float damage, Element element, Entity target) {
        float powered = getOutgoingMagicDamage(caster, wand, cost, damage, element);
        powered *= DataMapHelper.getElementMultiplier(target, element);
        return powered;
    }

    public static float getEffectiveMagicDamage(LivingEntity caster, @Nullable ItemStack wand, ISpell spell, SpellProperty<Float> key, LivingEntity target) {
        SpellConfig config = spell.getConfig();
        return getEffectiveMagicDamage(caster, wand, getEffectiveCost(caster, wand, spell), config.properties().get(key), config.element(), target);
    }

    public static float getEffectiveMagicDamage(LivingEntity caster, @Nullable ItemStack wand, ISpell spell, LivingEntity target) {
        SpellConfig config = spell.getConfig();
        return getEffectiveMagicDamage(caster, wand, getEffectiveCost(caster, wand, spell), config.properties().get(SpellPropertyInit.DAMAGE), config.element(), target);
    }

    // 魔法威力を考慮した出力ダメージ値(EFFECT_STRENGTHなどでも使用する)
    public static float getOutgoingMagicDamage(LivingEntity caster, @Nullable ItemStack wand, float cost, float damage, Element element) {
        double power = getSpellAttributeValue(caster, wand, AttributeInit.SPELL_POWER);
        double elementPower = 0;
        elementPower += element.getPowerAttribute().map(attribute -> getSpellAttributeValue(caster, wand, attribute)).orElse(1.0);
        return (float) (damage * power + damage * (elementPower - 1));
    }

    public static <T extends Number> float getOutgoingMagicDamage(LivingEntity caster, @Nullable ItemStack wand, SpellProperty<T> key, ISpell spell) {
        SpellConfig config = spell.getConfig();
        return getOutgoingMagicDamage(caster, wand, getEffectiveCost(caster, wand, spell), config.properties().get(key).floatValue(), config.element());
    }

    public static void applyEffectiveMagicDamage(LivingEntity caster, @Nullable ItemStack wand, ISpell spell, LivingEntity target) {
        SpellConfig config = spell.getConfig();
        applyMagicDamage(caster, wand, getEffectiveCost(caster, wand, spell), config.properties().get(SpellPropertyInit.DAMAGE), config.element(), target);
    }

    public static void applyMagicDamage(LivingEntity caster, @Nullable ItemStack wand, ISpell spell, float damage, Entity target) {
        SpellConfig config = spell.getConfig();
        applyMagicDamage(caster, wand, getEffectiveCost(caster, wand, spell), damage, config.element(), target);
    }

    public static void applyMagicDamage(LivingEntity caster, @Nullable ItemStack wand, float cost, float damage, Element element, Entity target) {
        float effectiveDamage = getEffectiveMagicDamage(caster, wand, cost, damage, element, target);
        ResourceKey<DamageType> damageType = element.getDamageType();
        DamageSource elementalDamageSource = caster.damageSources().source(damageType, caster);
        applyRawMagicDamage(caster, wand, target, elementalDamageSource, effectiveDamage);
    }

    public static void applyRawMagicDamage(@Nullable LivingEntity caster, @Nullable ItemStack wand, Entity target, DamageSource source, float effectiveDamage) {

        if (target != null && CombatHelper.isAttackTarget(target)) {
            DamageSource damageSource = getEnvironmentDamageSourceIfUnattributed(caster, source);

            if (target.invulnerableTime < 10) {
                CombatHelper.applyDamage(caster, target, damageSource, effectiveDamage);
            }
            if (wand != null && wand.getItem() instanceof SpellCasterItem spellCasterItem) {
                if (caster instanceof Player player) {
                    spellCasterItem.callTraitDamageEntity(caster.level(), player, target, wand);
                }
            }
        }
    }

    private static DamageSource getEnvironmentDamageSourceIfUnattributed(@Nullable LivingEntity caster, DamageSource source) {
        String messageId = source.type().msgId();
        if (caster != null
                || source.getEntity() != null
                || source.getDirectEntity() != null
                || !messageId.startsWith("magitech_")) {
            return source;
        }

        String environmentMessageKey = "death.attack.magitech_environment_" + messageId.substring("magitech_".length());
        return new DamageSource(source.typeHolder(), source.getEntity(), source.getDirectEntity(), source.sourcePositionRaw()) {
            @Override
            public Component getLocalizedDeathMessage(LivingEntity entity) {
                return Component.translatable(environmentMessageKey, entity.getDisplayName());
            }
        };
    }

    // 実際のPropertyヘルパー

    public static float getEffectiveCost(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        float cost = config.cost();
        return MagicPerformanceHelper.getEffectiveSpellPropertyWithDivide(caster, wand, cost, cost, AttributeInit.MANA_EFFICIENCY);
    }

    public static float getEffectiveContinuousCost(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.continuous()) return 0;
        float cost = getEffectiveCost(caster, wand, spell);
        Optional<Float> continuousCost = config.costPerTick();
        return MagicPerformanceHelper.getEffectiveSpellPropertyWithDivide(caster, wand, cost, continuousCost.get(), AttributeInit.MANA_EFFICIENCY);
    }

    public static float getEffectiveChargeTime(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.hasCharge()) return 0;
        float cost = getEffectiveCost(caster, wand, spell);
        Optional<Integer> chargeTime = config.chargeTime();
        return MagicPerformanceHelper.getEffectiveSpellPropertyWithDivide(caster, wand, cost, chargeTime.get(), AttributeInit.CHARGE_SPEED);
    }

    public static int getEffectiveCooldown(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        float cost = getEffectiveCost(caster, wand, spell);
        int cooldownTime = config.cooldown();
        return (int) MagicPerformanceHelper.getEffectiveSpellPropertyWithDivide(caster, wand, cost, cooldownTime, AttributeInit.COOLDOWN_SPEED);
    }

    public static float getEffectiveProjectileSpeed(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.PROJECTILE_SPEED)) return 0;
        float cost = getEffectiveCost(caster, wand, spell);
        Optional<Float> projectileSpeed = config.properties().getOptional(SpellPropertyInit.PROJECTILE_SPEED);
        return MagicPerformanceHelper.getEffectiveSpellProperty(caster, wand, cost, projectileSpeed.get(), AttributeInit.LAUNCH);
    }

    public static float getEffectiveMaxRange(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.MAX_RANGE)) return 0;
        float cost = getEffectiveCost(caster, wand, spell);
        Optional<Float> maxRange = config.properties().getOptional(SpellPropertyInit.MAX_RANGE);
        return MagicPerformanceHelper.getEffectiveSpellProperty(caster, wand, cost, maxRange.get(), AttributeInit.LAUNCH);
    }

    public static float getEffectiveEffectStrength(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.EFFECT_STRENGTH)) return 0;
        return MagicPerformanceHelper.getOutgoingMagicDamage(caster, wand, SpellPropertyInit.EFFECT_STRENGTH, spell);
    }

    public static int getEffectiveDurationTime(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.DURATION_TIME)) return 0;
        return (int) MagicPerformanceHelper.getOutgoingMagicDamage(caster, wand, SpellPropertyInit.DURATION_TIME, spell);
    }

    public static float getEffectiveHealAmount(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.HEALING_AMOUNT)) return 0;
        return MagicPerformanceHelper.getOutgoingMagicDamage(caster, wand, SpellPropertyInit.HEALING_AMOUNT, spell);
    }

    public static float getEffectiveBeamRadius(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.BEAM_RADIUS)) return 0;
        return config.properties().get(SpellPropertyInit.BEAM_RADIUS);
    }

    public static float getEffectiveExplosionRadius(LivingEntity caster, @Nullable ItemStack wand, ISpell spell) {
        SpellConfig config = spell.getConfig();
        if (!config.properties().contains(SpellPropertyInit.EXPLOSION_RADIUS)) return 0;
        return config.properties().get(SpellPropertyInit.EXPLOSION_RADIUS);
    }

}
