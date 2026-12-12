package com.orbitclient.module.visual;

import com.orbitclient.mixin.OverlayTextureAccessor;
import com.orbitclient.module.Category;
import com.orbitclient.module.Module;
import com.orbitclient.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.item.Items;

/**
 * Changes the tint entities flash when they're hurt. The tint comes from a small overlay texture
 * whose top half is the hurt color; this rewrites those pixels.
 */
public class HitColorModule extends Module {
	private static final int VANILLA = 0xB2FF0000;
	private final ColorSetting color;
	private int applied = VANILLA;

	public HitColorModule() {
		super("Hit Color", "Changes the color entities flash when you hit them.", Category.MECHANIC);
		setIcon(Items.RED_DYE);
		color = add(new ColorSetting("Color", 0x9955AAFF));
	}

	@Override
	public void onTick() {
		write(color.getColor());
	}

	@Override
	protected void onDisable() {
		write(VANILLA);
	}

	//? if >=26.4 {
	/*// 26.4's overlay closes its texture once it's filled and keeps only the view, so its pixels can't be
	// rewritten: the overlay is pointed at a texture of Orbit's own, filled the way OverlayTexture fills its
	// own (hurt color on top, the white flash below) with the hurt half in the chosen color.
	private com.mojang.renderpearl.api.textures.GpuTexture own;

	private void write(int argb) {
		if (argb == applied) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.gameRenderer == null) return;
		var device = com.mojang.blaze3d.systems.RenderSystem.getDevice();
		boolean first = own == null;
		if (first) own = device.createTexture(() -> "Orbit hit color overlay", 5, com.mojang.renderpearl.api.GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
		try (var pixels = new com.mojang.blaze3d.platform.NativeImage(16, 16, false)) {
			for (int y = 0; y < 16; y++) {
				for (int x = 0; x < 16; x++) {
					pixels.setPixel(x, y, y < 8 ? argb : net.minecraft.util.ARGB.white((int) ((1f - x / 15f * 0.75f) * 255f)));
				}
			}
			pixels.writeToGpuTexture(device.createCommandEncoder(), own);
		}
		if (first) {
			OverlayTextureAccessor overlay = (OverlayTextureAccessor) mc.gameRenderer.overlayTexture();
			var vanilla = overlay.orbit$textureView();
			overlay.orbit$setTextureView(device.createTextureView(own));
			vanilla.close();
		}
		applied = argb;
	}
	*///?} else {
	private void write(int argb) {
		if (argb == applied) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.gameRenderer == null) return;
		DynamicTexture texture = ((OverlayTextureAccessor) mc.gameRenderer.overlayTexture()).orbit$texture();
		var pixels = texture.getPixels();
		if (pixels == null) return;
		for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) pixels.setPixel(x, y, argb);
		texture.upload();
		applied = argb;
	}
	//?}
}
