package noppes.mpm;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraftforge.common.MinecraftForge;
import noppes.mpm.config.LoadConfiguration;
import noppes.mpm.controllers.ModelDataController;

import java.io.File;

import static noppes.mpm.MorePlayerModels.VERSION;

@Mod(modid = "moreplayermodels", name = "MorePlayerModels+", version = VERSION)
public class MorePlayerModels {

	@SidedProxy(clientSide = "noppes.mpm.client.ClientProxy", serverSide = "noppes.mpm.CommonProxy")
	public static CommonProxy proxy;
	public final static String VERSION = "4.2-lite";

	public static FMLEventChannel Channel;
	public static MorePlayerModels instance;
	public static int Revision = 7;
	public static boolean HasServerSide = false;

	public MorePlayerModels(){
		instance = this;
	}

	@EventHandler
	public void load(FMLPreInitializationEvent ev) {
		Channel = NetworkRegistry.INSTANCE.newEventDrivenChannel("MorePlayerModels");
		String configPath = ev.getModConfigurationDirectory() + File.separator + "MorePlayerModelsPlus" + File.separator;
		LoadConfiguration.init(configPath);

		proxy.load();
		NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);

		MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
		FMLCommonHandler.instance().bus().register(new ServerTickHandler());

	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		proxy.postLoad();
	}

	@EventHandler
	public void setAboutToStart(FMLServerAboutToStartEvent event) {
		new ModelDataController();
		ModelDataController.Instance.clearCache();
		ModelDataController.Instance.loadAllOfflineSkins();
	}
}
