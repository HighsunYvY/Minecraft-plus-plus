package dev.mcplusplus.client.copper;

import dev.mcplusplus.copper.*;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.HitResult;

public final class CopperClient {
    private CopperClient() {}
    private static final int[] COLORS = {0xffec975e,0xffd4aa6b,0xff83c7a1,0xff51dec9};
    // Multiplicative tint preserves resource-pack geometry, enchantment glint and trim.
    private static final int[] TINT = {-1,0xffbbfff0,0xff70ffff,0xff33edff};
    public static int tint(int stage) { return TINT[stage]; }
    public static boolean isCare(Minecraft mc) {
        return mc.player!=null && mc.hitResult!=null && mc.hitResult.getType()==HitResult.Type.MISS
                && Copper.carePair(mc.player) && ClientPlayNetworking.canSend(CareNetwork.Request.TYPE);
    }
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(CareNetwork.Rules.TYPE,(payload,ctx) -> CareNetwork.apply(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client) -> CareNetwork.apply(CareNetwork.LOCAL));
        ItemTooltipCallback.EVENT.register((stack,context,flag,lines) -> {
            if (!Copper.supported(stack)) return;
            var config=CareNetwork.rules();
            int stage=Copper.stage(stack), wax=Copper.wax(stack);
            var status=Component.translatable("copper.mcplus.stage."+stage);
            if (stage<3) status.append("  "+Copper.progress(stack)%600+"/600");
            lines.add(status.withColor(COLORS[stage]));
            if (wax>0) lines.add(Component.translatable("copper.mcplus.wax",wax,Copper.capacity(stack)).withColor(0xfff7cf70));
            if (stage==0) return;
            lines.add(Component.translatable("copper.mcplus.wear",config.wear()[stage]).withColor(0xffef956d));
            if (Copper.tool(stack)) lines.add(Component.translatable("copper.mcplus.speed",config.speed()[stage]).withColor(0xffb6bfc5));
            var item=stack.getItem();
            if (item==Items.COPPER_SWORD || item==Items.COPPER_AXE || item==Items.COPPER_SPEAR)
                lines.add(Component.translatable("copper.mcplus.chance",config.chance()[stage],stage*2).withColor(0xff98c867));
        });
    }
}
