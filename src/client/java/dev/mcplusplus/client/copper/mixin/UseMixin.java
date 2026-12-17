package dev.mcplusplus.client.copper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.mcplusplus.client.copper.CopperClient;
import dev.mcplusplus.copper.CareNetwork;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class UseMixin {
    // The first call consumes a discrete click. The second is vanilla's held-key repeat.
    @WrapOperation(method="handleKeybinds",at=@At(value="INVOKE",target="Lnet/minecraft/client/Minecraft;startUseItem()V",ordinal=0))
    private void mcplus$click(Minecraft mc,Operation<Void> original) {
        if (CopperClient.isCare(mc)) ClientPlayNetworking.send(new CareNetwork.Request());
        else original.call(mc);
    }
    @WrapOperation(method="handleKeybinds",at=@At(value="INVOKE",target="Lnet/minecraft/client/Minecraft;startUseItem()V",ordinal=1))
    private void mcplus$hold(Minecraft mc,Operation<Void> original) {
        if (!CopperClient.isCare(mc)) original.call(mc);
    }
}
