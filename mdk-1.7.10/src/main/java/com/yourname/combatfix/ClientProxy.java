package com.yourname.combatfix;

import com.yourname.combatfix.client.CombatRenderer;
import com.yourname.combatfix.client.KeyHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        super.preInit();
        // Client-specific pre-init
    }

    @Override
    public void init() {
        super.init();

        // Registrar client events
        MinecraftForge.EVENT_BUS.register(new CombatRenderer());
        FMLCommonHandler.instance().bus().register(new KeyHandler());
    }

    @Override
    public void postInit() {
        super.postInit();
        // Client-specific post-init
    }
}