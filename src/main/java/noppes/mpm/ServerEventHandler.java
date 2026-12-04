package noppes.mpm;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.player.PlayerEvent;
import noppes.mpm.constants.EnumPacketClient;

public class ServerEventHandler {

	@SubscribeEvent
	public void playerTracking(PlayerEvent.StartTracking event){
		if(!(event.target instanceof EntityPlayer))
			return;
		EntityPlayer target = (EntityPlayer) event.target;
		EntityPlayerMP player = (EntityPlayerMP) event.entityPlayer;

		ModelData data = ModelData.getData(target);
		if (data == null)
			return;

		Server.sendData(player, EnumPacketClient.SEND_PLAYER_DATA, target.getCommandSenderName(), data.getNBT());
	}
}
