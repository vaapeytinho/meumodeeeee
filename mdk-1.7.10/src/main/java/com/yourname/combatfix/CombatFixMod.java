package com.yourname.combatfix;

import com.yourname.combatfix.core.CombatHandler;
import com.yourname.combatfix.events.CombatEvents;
import com.yourname.combatfix.events.ClientEvents;
import com.yourname.combatfix.network.NetworkHandler;
import com.yourname.combatfix.utils.ConfigHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = CombatFixMod.MODID, version = CombatFixMod.VERSION, name = CombatFixMod.NAME)
public class CombatFixMod {
    public static final String MODID = "combatfix";
    public static final String VERSION = "1.0";
    public static final String NAME = "Combat Fix";

    @Instance(CombatFixMod.MODID)
    public static CombatFixMod instance;

    @SidedProxy(clientSide = "com.yourname.combatfix.ClientProxy", serverSide = "com.yourname.combatfix.CommonProxy")
    public static CommonProxy proxy;

    public static CombatHandler combatHandler;
    public static ConfigHandler configHandler;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        System.out.println("[CombatFix] Pre-initialization started");

        // Inicializar configurações
        configHandler = new ConfigHandler(event.getSuggestedConfigurationFile());

        // Inicializar network handler
        NetworkHandler.init();

        // Proxy pre-init
        proxy.preInit();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        System.out.println("[CombatFix] Initialization started");

        // Inicializar combat handler
        combatHandler = new CombatHandler();

        // Registrar event handlers
        MinecraftForge.EVENT_BUS.register(new CombatEvents());
        MinecraftForge.EVENT_BUS.register(new ClientEvents());

        // Proxy init
        proxy.init();
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        System.out.println("[CombatFix] Post-initialization completed");
        proxy.postInit();
    }
}