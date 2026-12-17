package dev.mcplusplus.client.copper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.mcplusplus.copper.Copper;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class MiningMixin {
    // A server inventory sync every second must not reset a long mining action.
    @WrapOperation(method="sameDestroyTarget",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;isSameItemSameComponents(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean mcplus$progress(ItemStack current,ItemStack previous,Operation<Boolean> original) {
        if (original.call(current,previous)) return true;
        if (!Copper.tool(current) || current.getItem()!=previous.getItem()
                || Copper.progress(current)==Copper.progress(previous)) return false;
        var normalized=previous.copy();
        Copper.write(normalized,Copper.PROGRESS,Copper.progress(current));
        return ItemStack.isSameItemSameComponents(current,normalized);
    }
}
