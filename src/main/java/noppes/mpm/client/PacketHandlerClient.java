package noppes.mpm.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientCustomPacketEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import noppes.mpm.*;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.controller.ClientDataController;
import noppes.mpm.constants.EnumPacketClient;

import java.io.IOException;
import java.util.List;

public class PacketHandlerClient extends PacketHandlerServer{

	@SubscribeEvent
	public void onPacketData(ClientCustomPacketEvent event) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		ByteBuf buf = event.packet.payload();
		try {
			handlePacket(buf, player, EnumPacketClient.values()[buf.readInt()]);
		
		} catch (Exception e) {
			LogWriter.except(e);
		}
	}

	private void handlePacket(ByteBuf buffer, EntityPlayer player, EnumPacketClient type) throws IOException {
		if(type == EnumPacketClient.SERVER_PING){
			MorePlayerModels.HasServerSide = true;
		}
		else if(type == EnumPacketClient.LOGOUT){
			ClientCacheController.clearDataCache();
		}
		else if(type == EnumPacketClient.RELOAD_SKINS) {
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.theWorld == null)
				return;
			List<EntityPlayer> players = mc.theWorld.playerEntities;
			for(EntityPlayer p : players){
				ModelData data = ClientDataController.Instance().getPlayerData(p);
				data.resourceInit = false;
				data.resourceLoaded = false;
			}
			ClientCacheController.clearSkinData();
		}
		else if(type == EnumPacketClient.LOGIN){
			if (player == null)
				return;
			MorePlayerModels.HasServerSide = true;
			NBTTagCompound compound = Server.readNBT(buffer);
			ClientCacheController.createCache();
			ModelData playersData = ClientDataController.Instance().getPlayerData(player);
			playersData.player = player;
			playersData.setNBT(compound);
			ClientCacheController.updateSkinRecord(player.getCommandSenderName(), playersData.url, playersData.modelType, playersData.headwear);
		}
		else if(type == EnumPacketClient.SYNC_SKIN_REGISTRY){
			ClientCacheController.readSkinRegistry(Server.readNBT(buffer));
		}
		else if(type == EnumPacketClient.SEND_PLAYER_DATA){
			ModelData data = null;
			String playerName = Server.readString(buffer);
			if (Minecraft.getMinecraft().theWorld == null)
				return;
			EntityPlayer sendingPlayer = Minecraft.getMinecraft().theWorld.getPlayerEntityByName(playerName);
			if (sendingPlayer != null) {
				data = ModelData.getData(sendingPlayer);
			}

			NBTTagCompound compound = Server.readNBT(buffer);
			if (data != null) {
				data.setNBT(compound);
			}
			ClientCacheController.updateSkinRecord(
					playerName,
					compound.getString("CustomSkinUrl"),
					compound.getInteger("ModelType"),
					compound.hasKey("Headwear") ? compound.getByte("Headwear") : (byte) 2
			);
		}
	}

}
