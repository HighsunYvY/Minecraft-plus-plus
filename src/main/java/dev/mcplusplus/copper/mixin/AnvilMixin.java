package dev.mcplusplus.copper.mixin;

import dev.mcplusplus.copper.Copper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(AnvilMenu.class)
abstract class AnvilMixin {
    @ModifyArg(method="createResult",at=@At(value="INVOKE",target="Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"),index=1)
    private ItemStack mcplus$merge(ItemStack result) {
        var self=(AnvilMenu)(Object)this;
        if (!result.isEmpty()) Copper.merge(result,self.getSlot(0).getItem(),self.getSlot(1).getItem());
        return result;
    }
}
