package com.astryxion.emv.mixin;

import com.astryxion.emv.client.ClientRenderers;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(EntityRenderers.class)
public class EntityRenderersMixin {
    @Inject(method = "createEntityRenderers", at = @At("RETURN"), cancellable = true)
    private static void emv$replaceVariantRenderers(
        EntityRendererProvider.Context context,
        CallbackInfoReturnable<Map<EntityType<?>, EntityRenderer<?, ?>>> cir
    ) {
        Map<EntityType<?>, EntityRenderer<?, ?>> replaced = new HashMap<>(cir.getReturnValue());
        ClientRenderers.replace(replaced, context);
        cir.setReturnValue(replaced);
    }
}
