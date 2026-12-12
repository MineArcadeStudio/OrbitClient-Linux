package com.orbitclient.compat;

//? if >=26.4 {
/*import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/^*
 * 26.4 has no texture classes to extend any more: the texture manager keeps a provider per texture, which hands
 * it a view and a sampler. This is Minecraft's old DynamicTexture for Orbit's own textures (a picture kept in
 * memory, uploaded again after its pixels change), registered through a provider that hands out this texture
 * as it is. build.gradle turns DynamicTexture and the texture manager's register and release into these.
 ^/
public class DynamicTexture implements TextureHandle, AutoCloseable {
	/^* The textures registered through here, to close them when they're released or replaced. ^/
	private static final Map<Identifier, DynamicTexture> REGISTERED = new HashMap<>();
	private NativeImage pixels;
	private final GpuTexture texture;
	private final GpuTextureView textureView;
	/^* Subclasses set their own (as with the old DynamicTexture); nearest and repeating unless they do. ^/
	protected GpuSampler sampler;

	public DynamicTexture(Supplier<String> label, NativeImage image) {
		this.pixels = image;
		GpuDevice device = RenderSystem.getDevice();
		this.texture = device.createTexture(label, 5, GpuFormat.RGBA8_UNORM, image.getWidth(), image.getHeight(), 1, 1);
		this.sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
		this.textureView = device.createTextureView(this.texture);
		upload();
	}

	public NativeImage getPixels() {
		return pixels;
	}

	public void upload() {
		if (pixels != null) pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture);
	}

	@Override
	public GpuTextureView textureView() {
		return textureView;
	}

	@Override
	public GpuSampler sampler() {
		return sampler;
	}

	@Override
	public void close() {
		if (pixels != null) {
			pixels.close();
			pixels = null;
		}
		textureView.close();
		texture.close();
	}

	/^* Puts a texture under an id (in place of whatever was there), as TextureManager.register did. ^/
	public static void register(TextureManager manager, Identifier id, DynamicTexture texture) {
		// The provider keeps handing out this texture when resources reload, and leaves closing it to release.
		manager.registerProvider(id, new ExternalTextureProvider(texture, (location, directory) -> { }));
		DynamicTexture old = REGISTERED.put(id, texture);
		if (old != null && old != texture) old.close();
	}

	/^* Forgets a texture and closes it if it is one of ours (Minecraft loads its own again when it's next drawn). ^/
	public static void release(TextureManager manager, Identifier id) {
		manager.release(id);
		DynamicTexture old = REGISTERED.remove(id);
		if (old != null) old.close();
	}
}
*///?}
