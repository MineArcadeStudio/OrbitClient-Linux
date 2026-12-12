package com.orbitclient.module.hud;

import com.orbitclient.compat.svc.SimpleVoiceChat;
import com.orbitclient.gui.Heads;
import com.orbitclient.module.Category;
import com.orbitclient.module.HudModule;
import com.orbitclient.setting.BooleanSetting;
import com.orbitclient.setting.NumberSetting;
import com.orbitclient.social.PartyChat;
import com.orbitclient.util.Render2D;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.UUID;

/**
 * For the Simple Voice Chat mod, when it's installed: your microphone's state and who is talking, as a
 * HUD element in Orbit's look. Also keeps the two voice chats apart: while you're in a Party Chat call,
 * Simple Voice Chat's microphone is paused, so friends who are in both don't hear you twice.
 */
public class VoiceChatModule extends HudModule {
	private static final int WIDTH = 118, ROW = 13, PAD = 5;
	private static final int PANEL = 0xC80E1118, EDGE = 0x30FFFFFF, TALKING = 0xFF43D17A, OFF = 0xFFFF7A6B, PAUSED = 0xFFFFB020;

	public final BooleanSetting pauseInCalls;
	public final BooleanSetting hideWhenQuiet;
	public final NumberSetting maxPlayers;

	public VoiceChatModule() {
		super("Voice Chat", "For the Simple Voice Chat mod: your microphone and who is talking. Pauses its microphone during Party Chat calls.", Category.SERVER, 0.70, 0.62);
		setIcon(Items.JUKEBOX);
		markNew();
		setDefaultEnabled(true);
		pauseInCalls = add(new BooleanSetting("Pause Mic in Party Chat Calls", true));
		hideWhenQuiet = add(new BooleanSetting("Hide When Nobody Talks", false));
		maxPlayers = add(new NumberSetting("Players Shown", 5, 1, 10, 1));
	}

	/** Runs every tick, on or off: the microphone pause doesn't depend on the HUD element being shown. */
	public void tickAlways() {
		SimpleVoiceChat.pauseMic = SimpleVoiceChat.INSTALLED && pauseInCalls.isOn() && PartyChat.inParty();
	}

	@Override
	public boolean shouldRender() {
		if (!SimpleVoiceChat.connected()) return false;
		return !hideWhenQuiet.isOn() || SimpleVoiceChat.talking() || !SimpleVoiceChat.talkers().isEmpty();
	}

	@Override
	public void render(GuiGraphics g, boolean editing) {
		boolean preview = editing && !SimpleVoiceChat.connected();
		List<UUID> talkers = preview ? List.of() : shown();
		int rows = preview ? 2 : talkers.size();
		Render2D.roundedRectBordered(g, 0, 0, WIDTH, height(rows), 5, PANEL, EDGE);

		String state = "live";
		int color = TALKING;
		if (!preview) {
			if (SimpleVoiceChat.disabled()) {
				state = "off";
				color = OFF;
			} else if (SimpleVoiceChat.pauseMic) {
				state = "in a call";
				color = PAUSED;
			} else if (SimpleVoiceChat.muted()) {
				state = "muted";
				color = OFF;
			} else if (!SimpleVoiceChat.talking()) {
				color = 0xFF8A93A8;
			}
		}
		Render2D.roundedRect(g, PAD, PAD + 2, 4, 4, 2, color);
		Render2D.text(g, mc.font, "Voice Chat", PAD + 7, PAD, 0xFFFFFFFF, true);
		Render2D.text(g, mc.font, state, WIDTH - PAD - mc.font.width(state), PAD, color, true);

		int y = PAD + 13;
		if (preview) {
			for (String name : new String[] {"Player", "Another Player"}) {
				Render2D.roundedRect(g, PAD - 1, y - 1, 12, 12, 2, TALKING);
				Render2D.roundedRect(g, PAD, y, 10, 10, 2, 0xFF3A4050);
				Render2D.text(g, mc.font, name, PAD + 15, y + 1, TALKING, true);
				y += ROW;
			}
			return;
		}
		for (UUID uuid : talkers) {
			String name = name(uuid);
			Render2D.roundedRect(g, PAD - 1, y - 1, 12, 12, 2, TALKING);
			Heads.draw(g, uuid, name, PAD, y, 10, 0xFFFFFFFF);
			Render2D.text(g, mc.font, fit(name.isEmpty() ? uuid.toString().substring(0, 8) : name, WIDTH - PAD * 2 - 15), PAD + 15, y + 1, TALKING, true);
			y += ROW;
		}
	}

	private List<UUID> shown() {
		List<UUID> talkers = SimpleVoiceChat.talkers();
		int max = maxPlayers.get().intValue();
		return talkers.size() > max ? talkers.subList(0, max) : talkers;
	}

	/** The player's name from the tab list; voice from something that isn't a player has none. */
	private String name(UUID uuid) {
		if (mc.getConnection() == null) return "";
		PlayerInfo info = mc.getConnection().getPlayerInfo(uuid);
		return info == null ? "" : info.getProfile().name();
	}

	private String fit(String text, int width) {
		if (mc.font.width(text) <= width) return text;
		while (text.length() > 1 && mc.font.width(text + "…") > width) text = text.substring(0, text.length() - 1);
		return text + "…";
	}

	private static int height(int rows) {
		return PAD + 10 + (rows == 0 ? 0 : 3 + rows * ROW - 3) + PAD;
	}

	@Override
	public int getWidth() {
		return WIDTH;
	}

	@Override
	public int getHeight() {
		return height(SimpleVoiceChat.connected() ? shown().size() : 2);
	}
}
