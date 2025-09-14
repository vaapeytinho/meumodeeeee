package com.yourname.combatfix.network;

import com.yourname.combatfix.CombatFixMod;
import com.yourname.combatfix.network.packets.PacketHitOptimizer;
import com.yourname.combatfix.network.packets.PacketSyncCombat;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(CombatFixMod.MODID);

    private static int packetId = 0;

    public static void init() {
        // Registrar packets
        INSTANCE.registerMessage(PacketHitOptimizer.Handler.class, PacketHitOptimizer.class,
                packetId++, Side.SERVER);

        INSTANCE.registerMessage(PacketSyncCombat.Handler.class, PacketSyncCombat.class,
                packetId++, Side.CLIENT);

        System.out.println("[CombatFix] Network handler initialized with " + packetId + " packets");
    }
}