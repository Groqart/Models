package noppes.mpm;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayerMP;
import noppes.mpm.constants.EnumPacketClient;
import noppes.mpm.controllers.ModelDataController;

public class ServerTickHandler {

	@SubscribeEvent
	public void playerLogin(PlayerEvent.PlayerLoggedInEvent event){
		if(event.player == null || event.player.worldObj == null || event.player.worldObj.isRemote)
			return;

		Side side = FMLCommonHandler.instance().getEffectiveSide();
		if(side == Side.CLIENT)
			return;

		Server.sendData((EntityPlayerMP) event.player, EnumPacketClient.SERVER_PING);
		ModelData data = ModelData.getData(event.player);
		
		if(data != null){
			data.resourceInit = false;
			ModelDataController.Instance.updateSkinRegistry(data);

			Server.sendData((EntityPlayerMP) event.player, EnumPacketClient.LOGIN, data.getNBT());
			Server.sendData((EntityPlayerMP) event.player, EnumPacketClient.SYNC_SKIN_REGISTRY,
					ModelDataController.Instance.writeSkinRegistryNBT());
		}
	}

	@SubscribeEvent
	public void invoke(PlayerEvent.PlayerLoggedOutEvent event) {
		if(event.player == null || event.player.worldObj == null || event.player.worldObj.isRemote)
			return;

		Server.sendData((EntityPlayerMP) event.player, EnumPacketClient.LOGOUT, MorePlayerModels.Revision);
	}

	@SubscribeEvent
	public void world(net.minecraftforge.event.entity.player.PlayerEvent.LoadFromFile event){
		ModelData.getData(event.entityPlayer); // Load Data if Null : ty louis
	}

	@SubscribeEvent
	public void world(net.minecraftforge.event.entity.player.PlayerEvent.SaveToFile event){
		ModelData data = ModelData.getData(event.entityPlayer);
		if (data != null) {
			data.save();
		}
	}

}
