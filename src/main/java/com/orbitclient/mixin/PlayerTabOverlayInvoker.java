package com.orbitclient.mixin;

//? if >=26.4 {
/*// Written with 1.21.11's GuiGraphics, which the 26.x replacements turn into GuiGraphicsExtractor.
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/^*
 * From 26.4 the tab list decides by itself whether it shows (only while the key is held) and draws its
 * contents in a private method. Orbit's animated tab list keeps drawing it while it folds away, through this.
 ^/
@Mixin(PlayerTabOverlay.class)
public interface PlayerTabOverlayInvoker {
	@Invoker("extractContents")
	void orbit$extractContents(GuiGraphics graphics, int screenWidth, Scoreboard scoreboard, Objective objective);
}
*///?}
