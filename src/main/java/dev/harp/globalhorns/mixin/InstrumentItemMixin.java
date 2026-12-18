package dev.harp.globalhorns.mixin;

import dev.harp.globalhorns.HornBroadcaster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Runs only when a horn really sounds, so the vanilla cooldown still applies. */
@Mixin(InstrumentItem.class)
abstract class InstrumentItemMixin {
	@Inject(method = "play", at = @At("TAIL"))
	private static void globalHorns$broadcast(Level level, Player player, Instrument instrument, CallbackInfo ci) {
		if (player instanceof ServerPlayer blower) {
			HornBroadcaster.broadcast(blower, instrument);
		}
	}
}
