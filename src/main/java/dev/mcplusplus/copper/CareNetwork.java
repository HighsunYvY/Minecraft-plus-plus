package dev.mcplusplus.copper;

import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class CareNetwork {
    private CareNetwork() {}
    public record Request() implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(Copper.id("maintain"));
        public Type<Request> type() { return TYPE; }
    }
    public record Rules(int tool, int armor, int[] speed, int[] wear, int[] chance) implements CustomPacketPayload {
        public static final Type<Rules> TYPE = new Type<>(Copper.id("rules"));
        public Type<Rules> type() { return TYPE; }
        public static final StreamCodec<RegistryFriendlyByteBuf, Rules> CODEC = StreamCodec.of((buf,r) -> {
            buf.writeVarInt(r.tool).writeVarInt(r.armor);
            buf.writeVarIntArray(r.speed);
            buf.writeVarIntArray(r.wear);
            buf.writeVarIntArray(r.chance);
        },buf -> new Rules(buf.readVarInt(),buf.readVarInt(),buf.readVarIntArray(4),buf.readVarIntArray(4),buf.readVarIntArray(4)));
        public Rules {
            if (tool<1 || armor<1 || tool>9999 || armor>9999 || speed.length!=4 || wear.length!=4 || chance.length!=4)
                throw new IllegalArgumentException("Invalid copper settings");
        }
    }
    public static final Rules LOCAL = new Rules(CopperConfig.TOOL,CopperConfig.ARMOR,
            CopperConfig.SPEED,CopperConfig.WEAR,CopperConfig.CHANCE);
    private static volatile Rules active = LOCAL;
    public static Rules rules() { return active; }
    public static void apply(Rules settings) { active = settings; }

    static void register() {
        PayloadTypeRegistry.serverboundPlay().register(Request.TYPE,StreamCodec.unit(new Request()));
        PayloadTypeRegistry.clientboundPlay().register(Rules.TYPE,Rules.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Request.TYPE,(request,ctx) -> Copper.maintain(ctx.player()));
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server) -> {
            if (ServerPlayNetworking.canSend(handler.getPlayer(),Rules.TYPE)) sender.sendPacket(LOCAL);
        });
    }
}
