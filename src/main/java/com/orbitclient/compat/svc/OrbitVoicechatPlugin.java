package com.orbitclient.compat.svc;

import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;

/**
 * Orbit's Simple Voice Chat plugin (the "voicechat" entrypoint in fabric.mod.json). Only Simple
 * Voice Chat loads this class, so its API is never needed when that mod isn't installed.
 * It tells {@link SimpleVoiceChat} who is talking, and drops your microphone audio while Orbit
 * asks for that (a Party Chat call), so friends in the call don't hear you twice.
 */
public class OrbitVoicechatPlugin implements VoicechatPlugin {
	@Override
	public String getPluginId() {
		return "orbitclient";
	}

	@Override
	public void registerEvents(EventRegistration registration) {
		registration.registerEvent(ClientVoicechatConnectionEvent.class, event -> {
			VoicechatClientApi api = event.getVoicechat();
			SimpleVoiceChat.muted = api::isMuted;
			SimpleVoiceChat.disabled = api::isDisabled;
			SimpleVoiceChat.connected(event.isConnected());
		});
		registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, event -> SimpleVoiceChat.heard(event.getId()));
		registration.registerEvent(ClientReceiveSoundEvent.LocationalSound.class, event -> SimpleVoiceChat.heard(event.getId()));
		registration.registerEvent(ClientReceiveSoundEvent.StaticSound.class, event -> SimpleVoiceChat.heard(event.getId()));
		registration.registerEvent(ClientSoundEvent.class, event -> {
			if (SimpleVoiceChat.pauseMic && event.isCancellable()) {
				event.cancel();
			} else {
				SimpleVoiceChat.sent();
			}
		});
	}
}
