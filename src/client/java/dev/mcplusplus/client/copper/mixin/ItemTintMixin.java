package dev.mcplusplus.client.copper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import dev.mcplusplus.client.copper.CopperClient;
import dev.mcplusplus.copper.Copper;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.resources.model.geometry.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CuboidItemModelWrapper.class)
abstract class ItemTintMixin {
    @Unique private ItemQuads mcplus$tinted;

    @WrapOperation(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setQuads(Lnet/minecraft/client/resources/model/geometry/ItemQuads;)V"))
    private void mcplus$color(ItemStackRenderState.LayerRenderState layer, ItemQuads quads, Operation<Void> original,
                             @Local(argsOnly=true) ItemStack stack,@Local(argsOnly=true) ItemStackRenderState state) {
        int stage=Copper.stage(stack);
        if (stage==0 || !layer.tintLayers().isEmpty()) {
            original.call(layer,quads);
            return;
        }
        if (mcplus$tinted==null) mcplus$tinted=ItemQuads.split(quads.all().stream().map(q -> {
            var m=q.materialInfo();
            var material=new BakedQuad.MaterialInfo(m.sprite(),m.layer(),m.itemRenderType(),m.itemGlintRenderType(),
                    m.itemGlintSpecialRenderType(),0,m.shadeDirectionOverride(),m.lightEmission());
            return new BakedQuad(q.position0(),q.position1(),q.position2(),q.position3(),
                    q.packedUV0(),q.packedUV1(),q.packedUV2(),q.packedUV3(),q.direction(),material);
        }).toList());
        int tint=CopperClient.tint(stage);
        layer.tintLayers().add(tint);
        state.appendModelIdentityElement(tint);
        original.call(layer,mcplus$tinted);
    }
}
