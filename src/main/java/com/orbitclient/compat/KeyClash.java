package com.orbitclient.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.orbitclient.setting.KeybindSetting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

/**
 * Orbit's own keys (a mod's push-to-talk key, Snaplook...) aren't in Minecraft's Controls screen, so
 * that screen can't warn when one is also bound there: V is Snaplook and Simple Voice Chat's menu, N
 * declines a call and switches Simple Voice Chat off. Orbit's settings show this instead.
 */
public final class KeyClash {
	private KeyClash() {
	}

	/** The name of a Minecraft or other mod's control on the same keyboard key, or null. */
	public static String with(KeybindSetting setting) {
		if (!setting.isBound() || setting.isMouse()) return null;
		int code = setting.get();
		for (KeyMapping mapping : Minecraft.getInstance().options.keyMappings) {
			if (mapping.isUnbound() || mapping.getName().startsWith("key.orbitclient.")) continue;
			InputConstants.Key key = InputConstants.getKey(mapping.saveString());
			if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() == code) return I18n.get(mapping.getName());
		}
		return null;
	}
}
