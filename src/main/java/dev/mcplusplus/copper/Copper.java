package dev.mcplusplus.copper;

import com.mojang.serialization.Codec;
import dev.mcplusplus.McPlusPlus;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.HitResult;
import java.util.Set;

public final class Copper {
    private Copper() {}
    private static final Set<Item> ARMOR = Set.of(Items.COPPER_HELMET, Items.COPPER_CHESTPLATE,
            Items.COPPER_LEGGINGS, Items.COPPER_BOOTS);
    private static final Set<Item> HAND = Set.of(Items.COPPER_SWORD, Items.COPPER_SPEAR, Items.COPPER_AXE,
            Items.COPPER_PICKAXE, Items.COPPER_SHOVEL, Items.COPPER_HOE);
    private static final EquipmentSlot[] SLOTS = { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    public static final DataComponentType<Integer> PROGRESS = component("oxidation", CopperRules.MAX);
    public static final DataComponentType<Integer> WAX = component("wax", 9999);

    public static Identifier id(String name) { return Identifier.fromNamespaceAndPath(McPlusPlus.MOD_ID, name); }
    private static DataComponentType<Integer> component(String key, int max) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id(key),
                DataComponentType.<Integer>builder().persistent(Codec.intRange(0,max))
                        .networkSynchronized(ByteBufCodecs.VAR_INT).ignoreSwapAnimation().build());
    }
    public static void register() {
        // Vanilla checks the component keys before it consults ignoreSwapAnimation.
        // Keep both keys present even on the first wet tick and the last use of wax.
        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(item -> HAND.contains(item) || ARMOR.contains(item),
                        (builder, item) -> builder.set(PROGRESS, 0).set(WAX, 0)));
        Tetanus.register();
        CareNetwork.register();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var p : server.getPlayerList().getPlayers()) {
                if (p.tickCount % 20 == 0) tick(p);
            }
        });
    }

    public static boolean tool(ItemStack s) { return !s.isEmpty() && HAND.contains(s.getItem()); }
    public static boolean supported(ItemStack s) { return tool(s) || (!s.isEmpty() && ARMOR.contains(s.getItem())); }
    public static int capacity(ItemStack s) { return tool(s) ? CareNetwork.rules().tool() : CareNetwork.rules().armor(); }
    public static int progress(ItemStack s) { return Math.clamp(s.getOrDefault(PROGRESS,0),0,CopperRules.MAX); }
    public static int stage(ItemStack s) { return supported(s) ? CopperRules.stage(progress(s)) : 0; }
    public static int wax(ItemStack s) { return Math.clamp(s.getOrDefault(WAX,0),0,capacity(s)); }
    public static void write(ItemStack s, DataComponentType<Integer> type, int value) {
        s.set(type, Math.max(0, value));
    }
    public static void merge(ItemStack result, ItemStack a, ItemStack b) {
        if (!supported(result) || result.getItem()!=a.getItem() || result.getItem()!=b.getItem()) return;
        write(result,PROGRESS,Math.max(progress(a),progress(b)));
        write(result,WAX,Math.min(wax(a),wax(b)));
    }

    public static void tick(ServerPlayer p) {
        if (!p.isAlive() || (p.gameMode()!=GameType.SURVIVAL && p.gameMode()!=GameType.ADVENTURE)) return;
        int wet = p.isInWater() ? CopperConfig.WATER : 0;
        int rain = p.level().isRainingAt(p.blockPosition()) || p.level().isRainingAt(
                net.minecraft.core.BlockPos.containing(p.getX(),p.getBoundingBox().maxY,p.getZ())) ? CopperConfig.RAIN : 0;
        if (wet == 0 && rain == 0) return;
        boolean changed = false;
        for (var slot : SLOTS) {
            var s = p.getItemBySlot(slot);
            if (!supported(s)) continue;
            int old = progress(s), next = CopperRules.advance(old,wax(s),rain,wet);
            if (next == old) continue;
            write(s,PROGRESS,next);
            changed |= CopperRules.stage(old) != CopperRules.stage(next);
        }
        if (changed) p.level().playSound(null,p.blockPosition(),SoundEvents.COPPER_BULB_TURN_OFF,SoundSource.PLAYERS,.45f,1.35f);
    }

    public static boolean carePair(Player p) {
        var main = p.getMainHandItem();
        return !p.isSpectator() && p.isShiftKeyDown() && supported(p.getOffhandItem())
                && (main.getItem()==Items.HONEYCOMB || main.typeHolder().is(ItemTags.AXES));
    }

    public static void maintain(ServerPlayer p) {
        if (!p.isAlive() || !carePair(p) || p.isUsingItem()
                || p.pick(p.blockInteractionRange(),1,false).getType()!=HitResult.Type.MISS) return;
        var s = p.getOffhandItem();
        var hand = p.getMainHandItem();
        boolean add = hand.getItem()==Items.HONEYCOMB;
        boolean waxed = wax(s)>0;
        if (add && wax(s)==capacity(s) || !add && !waxed && stage(s)==0) {
            p.sendOverlayMessage(Component.translatable(add ? "copper.mcplus.full" : "copper.mcplus.clean"));
            return;
        }
        if (add) {
            write(s,WAX,capacity(s));
            hand.consume(1,p);
        } else {
            if (waxed) write(s,WAX,0);
            else write(s,PROGRESS,CopperRules.scrape(progress(s)));
            hand.hurtAndBreak(1,p,InteractionHand.MAIN_HAND);
        }
        var sound = add ? SoundEvents.HONEYCOMB_WAX_ON : waxed ? SoundEvents.AXE_WAX_OFF : SoundEvents.AXE_SCRAPE;
        p.level().playSound(null,p.blockPosition(),sound.value(),SoundSource.PLAYERS,1,1);
        p.sendOverlayMessage(Component.translatable(add ? "copper.mcplus.waxed" : waxed ? "copper.mcplus.unwaxed" : "copper.mcplus.scraped",s.getHoverName()));
    }

    public static void consumeWax(ItemStack s, ServerPlayer p) {
        int n = wax(s);
        if (n == 0 || (s.getItem()==Items.COPPER_SPEAR && !Tetanus.firstWear(p))) return;
        write(s,WAX,--n);
        if (n==10 || n==0) p.sendOverlayMessage(Component.translatable(
                n==0 ? "copper.mcplus.gone" : "copper.mcplus.low",s.getHoverName()));
    }
}
