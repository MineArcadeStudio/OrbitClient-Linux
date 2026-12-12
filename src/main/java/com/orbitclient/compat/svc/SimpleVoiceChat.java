package com.orbitclient.compat.svc;

import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

/**
 * What Orbit knows about Simple Voice Chat, when that mod is installed. Nothing here touches its
 * classes, so this loads fine without it; {@link OrbitVoicechatPlugin} (which Simple Voice Chat
 * itself loads) fills it in from the voice threads, and the game thread reads it.
 */
public final class SimpleVoiceChat {
	public static final boolean INSTALLED = FabricLoader.getInstance().isModLoaded("voicechat");

	/** Voice arrives in 20 ms packets: someone counts as talking for this long after the last one. */
	private static final long TALKING_MS = 350;

	private static final Map<UUID, Long> HEARD = new ConcurrentHashMap<>();
	private static volatile long sentAt;
	private static volatile boolean connected;
	/** Set by the plugin once Simple Voice Chat has started; read live so the HUD follows its keys. */
	static volatile BooleanSupplier muted = () -> false, disabled = () -> false;
	/** While true, the microphone audio Simple Voice Chat is about to send is dropped. */
	public static volatile boolean pauseMic;

	private SimpleVoiceChat() {
	}

	static void connected(boolean now) {
		connected = now;
		if (!now) HEARD.clear();
	}

	static void heard(UUID who) {
		if (who != null) HEARD.put(who, System.currentTimeMillis());
	}

	static void sent() {
		sentAt = System.currentTimeMillis();
	}

	/** Connected to voice chat on this server. */
	public static boolean connected() {
		return INSTALLED && connected;
	}

	public static boolean muted() {
		return read(muted);
	}

	/** Voice chat switched off altogether (its "disable" key): no sound in or out. */
	public static boolean disabled() {
		return read(disabled);
	}

	/** Your own voice is going out right now. */
	public static boolean talking() {
		return System.currentTimeMillis() - sentAt < TALKING_MS;
	}

	/** Everyone heard in the last moment, longest-talking first so the list doesn't jump around. */
	public static List<UUID> talkers() {
		long now = System.currentTimeMillis();
		HEARD.values().removeIf(at -> now - at > 5000);
		List<UUID> talking = new ArrayList<>();
		for (Map.Entry<UUID, Long> e : HEARD.entrySet()) {
			if (now - e.getValue() < TALKING_MS) talking.add(e.getKey());
		}
		talking.sort(null);
		return talking;
	}

	// An older Simple Voice Chat may lack a method this was built against: that reads as "no".
	private static boolean read(BooleanSupplier state) {
		try {
			return state.getAsBoolean();
		} catch (Throwable missing) {
			return false;
		}
	}
}
