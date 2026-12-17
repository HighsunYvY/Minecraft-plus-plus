package dev.mcplusplus.copper;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import java.util.WeakHashMap;

public final class Tetanus extends MobEffect {
    private Tetanus() { super(MobEffectCategory.HARMFUL, 0x76964b); }
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE,Copper.id("tetanus_immune"));
    public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
            Copper.id("tetanus"),new Tetanus());
    static void register() {}

    // Server thread only. Neither value holds a reference back to its key.
    private static final WeakHashMap<LivingEntity,Integer> IMMUNITY = new WeakHashMap<>();
    private static final WeakHashMap<Player,Attempt> ATTEMPTS = new WeakHashMap<>();
    private static final class Attempt { boolean rolled, usedWax; }
    public static void start(LivingEntity attacker, ItemStack stack) {
        if (attacker instanceof ServerPlayer player && stack.getItem()==Items.COPPER_SPEAR)
            ATTEMPTS.put(player,new Attempt());
    }
    public static void finish(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) ATTEMPTS.remove(player);
    }
    static boolean firstWear(ServerPlayer p) {
        var attack = ATTEMPTS.get(p);
        if (attack==null) return true;
        if (attack.usedWax) return false;
        attack.usedWax=true;
        return true;
    }
    public static void removed(LivingEntity target) {
        if (target.level() instanceof ServerLevel) IMMUNITY.put(target,target.tickCount+80);
    }
    public static void hit(ServerPlayer p, ItemStack stack, LivingEntity target, boolean ready) {
        boolean spear = stack.getItem()==Items.COPPER_SPEAR;
        if (!spear && (!ready || stack.getItem()!=Items.COPPER_AXE && stack.getItem()!=Items.COPPER_SWORD)) return;
        int stage=Copper.stage(stack);
        if (stage==0 || !target.isAlive() || target.hasEffect(EFFECT)
                || target.typeHolder().is(IMMUNE)
                || target.tickCount < IMMUNITY.getOrDefault(target,0)) return;
        if (target instanceof Player other && (!CopperConfig.PVP || !p.canHarmPlayer(other))) return;
        if (spear) {
            var attack=ATTEMPTS.get(p);
            if (attack!=null) {
                if (attack.rolled) return;
                attack.rolled=true;
            }
        }
        if (p.getRandom().nextInt(100)<CopperConfig.CHANCE[stage])
            target.addEffect(new MobEffectInstance(EFFECT,stage*40,0),p);
    }
    @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier) {
        return CopperRules.pulse(duration);
    }
    @Override public boolean applyEffectTick(ServerLevel level,LivingEntity entity,int amplifier) {
        float amount=Math.min(1f,entity.getHealth()-1f);
        if (amount>0) entity.hurtServer(level,entity.damageSources().magic(),amount);
        return true;
    }
}
