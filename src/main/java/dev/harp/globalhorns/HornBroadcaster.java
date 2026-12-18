package dev.harp.globalhorns;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Instrument;

public final class HornBroadcaster {
	/** Closer than this, the normal vanilla horn is already loud and directional. */
	private static final double NEARBY_BLOCKS = 64.0;

	private HornBroadcaster() {
	}

	public static void broadcast(ServerPlayer blower, Instrument instrument) {
		Component message = Component.empty()
				.append(Component.literal("[Horn] ").withStyle(ChatFormatting.GOLD))
				.append(blower.getDisplayName())
				.append(Component.literal(" sounded a horn!").withStyle(ChatFormatting.GRAY));

		for (ServerPlayer listener : blower.level().getServer().getPlayerList().getPlayers()) {
			if (listener == blower) {
				continue;
			}

			listener.displayClientMessage(message, true);

			boolean nearby = listener.level() == blower.level()
					&& listener.distanceToSqr(blower) <= NEARBY_BLOCKS * NEARBY_BLOCKS;

			if (!nearby) {
				// Attached to the listener, so it stays at full volume while they move.
				listener.connection.send(new ClientboundSoundEntityPacket(
						instrument.soundEvent(), SoundSource.RECORDS, listener,
						1.0F, 1.0F, listener.getRandom().nextLong()));
			}
		}
	}
}
