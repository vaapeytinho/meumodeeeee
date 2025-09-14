package com.yourname.combatfix.utils;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class ConfigHandler {
    public static Configuration config;

    // Configurações padrão
    public static boolean enableImprovedHitboxes = true;
    public static boolean enableLagCompensation = true;
    public static boolean enableHitOptimization = true;
    public static double hitboxExpansion = 0.1D;
    public static int maxLagCompensationTicks = 3;
    public static int minTimeBetweenHits = 50;
    public static boolean debugMode = false;

    public ConfigHandler(File configFile) {
        config = new Configuration(configFile);
        loadConfig();
    }

    public static void loadConfig() {
        try {
            config.load();

            // Hit Detection Settings (100% LEGIT)
            enableImprovedHitDetection = config.getBoolean("enableImprovedHitDetection", "optimization",
                    true, "Enable improved hit detection like 1.8.9");

            enableSmoothInterpolation = config.getBoolean("enableSmoothInterpolation", "optimization",
                    true, "Enable smooth entity interpolation");

            enablePacketOptimization = config.getBoolean("enablePacketOptimization", "optimization",
                    true, "Enable packet timing optimization");

            // SEM MODIFICAÇÃO DE HITBOX
            hitboxExpansion = 0.0D;

            interpolationTicks = config.getInt("interpolationTicks", "optimization",
                    1, 1, 2, "Interpolation smoothness");

            // SEMPRE SILENCIOSO
            debugMode = false;
            silentMode = true;

        } catch (Exception e) {
            System.err.println("Error loading CombatFix config: " + e.getMessage());
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void saveConfig() {
        try {
            config.get("combat", "enableImprovedHitboxes", true).set(enableImprovedHitboxes);
            config.get("combat", "enableLagCompensation", true).set(enableLagCompensation);
            config.get("combat", "enableHitOptimization", true).set(enableHitOptimization);
            config.get("combat", "hitboxExpansion", 0.1f).set(hitboxExpansion);
            config.get("combat", "maxLagCompensationTicks", 3).set(maxLagCompensationTicks);
            config.get("combat", "minTimeBetweenHits", 50).set(minTimeBetweenHits);
            config.get("debug", "debugMode", false).set(debugMode);

            config.save();
        } catch (Exception e) {
            System.err.println("Error saving CombatFix config: " + e.getMessage());
        }
    }
}