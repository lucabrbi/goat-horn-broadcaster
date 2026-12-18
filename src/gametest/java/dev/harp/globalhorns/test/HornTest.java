package dev.harp.globalhorns.test;

import io.netty.channel.embedded.EmbeddedChannel;
import java.lang.reflect.Field;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class HornTest {
	private static int lastSource;

	@GameTest
	public void everyoneHearsTheHorn(GameTestHelper helper) throws Exception {
		ServerLevel level = helper.getLevel();
		ServerPlayer blower = helper.makeMockServerPlayerInLevel();
		ServerPlayer near = helper.makeMockServerPlayerInLevel();
		ServerPlayer far = helper.makeMockServerPlayerInLevel();
		ServerPlayer nether = helper.makeMockServerPlayerInLevel();
		near.teleportTo(level, blower.getX() + 5, blower.getY(), blower.getZ(), Set.of(), 0, 0, true);
		far.teleportTo(level, blower.getX() + 20000, 100, blower.getZ(), Set.of(), 0, 0, true);
		ServerLevel netherLevel = level.getServer().getLevel(Level.NETHER);
		if (netherLevel != null) {
			nether.teleportTo(netherLevel, 0, 100, 0, Set.of(), 0, 0, true);
		}
		var horn = level.registryAccess().lookupOrThrow(Registries.INSTRUMENT).getOrThrow(Instruments.PONDER_GOAT_HORN);
		ItemStack stack = InstrumentItem.create(Items.GOAT_HORN, horn);
		blower.setItemInHand(InteractionHand.MAIN_HAND, stack);
		for (ServerPlayer p : new ServerPlayer[] {blower, near, far, nether}) sounds(p, true);

		blower.gameMode.useItem(blower, level, stack, InteractionHand.MAIN_HAND);
		int[] first = new int[4];
		first[0] = sounds(blower, true);
		first[1] = sounds(near, true);
		helper.assertTrue(lastSource == blower.getId(), Component.literal("near player hears the vanilla horn from the blower"));
		first[2] = sounds(far, true);
		helper.assertTrue(lastSource == far.getId(), Component.literal("far player hears it at their own position"));
		first[3] = sounds(nether, true);
		// still cooling down: must stay silent
		blower.gameMode.useItem(blower, level, stack, InteractionHand.MAIN_HAND);
		int second = sounds(far, true);

		System.out.println("HORNTEST blower,near,far,nether=" + java.util.Arrays.toString(first)
				+ " duringCooldown=" + second + " netherLoaded=" + (netherLevel != null));
		helper.assertTrue(first[0] == 0 && first[1] == 1, Component.literal("no duplicate sound up close"));
		helper.assertTrue(first[2] == 1, Component.literal("far player hears it"));
		helper.assertTrue(netherLevel == null || first[3] == 1, Component.literal("nether player hears it"));
		helper.assertTrue(second == 0, Component.literal("cooldown respected"));
		helper.succeed();
	}

	private static int sounds(ServerPlayer p, boolean clear) throws Exception {
		Field cf = ServerCommonPacketListenerImpl.class.getDeclaredField("connection");
		cf.setAccessible(true);
		Field ch = Connection.class.getDeclaredField("channel");
		ch.setAccessible(true);
		EmbeddedChannel channel = (EmbeddedChannel) ch.get(cf.get(p.connection));
		channel.runPendingTasks();
		channel.flush();
		int n = 0;
		lastSource = -1;
		for (Object o : channel.outboundMessages()) {
			if (o instanceof ClientboundSoundEntityPacket sound) {
				n++;
				lastSource = sound.getId();
			}
		}
		if (clear) channel.outboundMessages().clear();
		return n;
	}
}
