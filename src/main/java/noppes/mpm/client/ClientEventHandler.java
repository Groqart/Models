package noppes.mpm.client;


import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.Minecraft;
import noppes.mpm.MorePlayerModels;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.gui.GuiCreationConfig;
import noppes.mpm.client.gui.GuiCreationScreenInterface;

public class ClientEventHandler {

	private final Minecraft mc = Minecraft.getMinecraft();

	@SubscribeEvent
	public void onKey(InputEvent.KeyInputEvent event){
		Minecraft mc = Minecraft.getMinecraft();
		if(mc == null || mc.thePlayer == null || !ClientProxy.Screen.isPressed())
			return;
		if(mc.currentScreen == null)
			mc.displayGuiScreen(new GuiCreationConfig());
		else if(mc.currentScreen instanceof GuiCreationScreenInterface)
			mc.setIngameFocus();
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.side == Side.SERVER || event.phase == Phase.START)
			return;
		if (mc.thePlayer == null) return;

		if(mc.theWorld == null) return;

		RenderEvent.lastSkinTick++;
	}

	@SubscribeEvent
	public void world(FMLNetworkEvent.ClientConnectedToServerEvent event){
		// Reset Cache on Join World
		ClientCacheController.clearDataCache();
	}

	@SubscribeEvent
	public void world(FMLNetworkEvent.ClientDisconnectionFromServerEvent  event){
		// Reset Cache on Leave World
		MorePlayerModels.HasServerSide = false;
		ClientCacheController.clearAllCache();
	}

}
