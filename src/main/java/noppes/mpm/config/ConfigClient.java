package noppes.mpm.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;

public class ConfigClient
{
    public static Configuration config;

    private static final String CLIENT = "Client";

    public static Property CacheLifeProperty;
    public static int CacheLife = 30;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        try {
            config.load();
            CacheLifeProperty = config.get(CLIENT, "Cache Life", 30, "How long should downloaded skin data be saved client side? (In minutes)");
            CacheLife = CacheLifeProperty.getInt(30);
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}