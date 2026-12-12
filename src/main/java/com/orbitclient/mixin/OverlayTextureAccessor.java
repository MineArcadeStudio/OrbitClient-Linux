package com.orbitclient.mixin;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The hurt-tint texture, recolored by Hit Color. */
@Mixin(OverlayTexture.class)
public interface OverlayTextureAccessor {
	//? if >=26.4 {
	/*// 26.4 keeps only the view of the overlay (its texture is closed once filled): Hit Color swaps the view.
	@Accessor("textureView")
	com.mojang.renderpearl.api.textures.GpuTextureView orbit$textureView();

	@org.spongepowered.asm.mixin.Mutable
	@Accessor("textureView")
	void orbit$setTextureView(com.mojang.renderpearl.api.textures.GpuTextureView view);
	*///?} else {
	@Accessor("texture")
	DynamicTexture orbit$texture();
	//?}
}
