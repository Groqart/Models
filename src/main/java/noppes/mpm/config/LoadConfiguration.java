package noppes.mpm.config;

import java.io.File;

public class LoadConfiguration {
    public static File clientConfigFile;

    public static void init(String configpath) {
        clientConfigFile = new File(configpath + "client.cfg");
        ConfigClient.init(clientConfigFile);
    }
}
