package noppes.mpm;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ServerCustomPacketEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetHandlerPlayServer;
import noppes.mpm.constants.EnumPacketClient;
import noppes.mpm.constants.EnumPacketServer;
import noppes.mpm.controllers.ModelDataController;

import java.io.IOException;

public class PacketHandlerServer{

	@SubscribeEvent
	public void onPacketData(ServerCustomPacketEvent event) {
		EntityPlayerMP player = ((NetHandlerPlayServer)event.handler).playerEntity;
		ByteBuf buf = event.packet.payload();
		try {
			handlePacket(buf, (EntityPlayerMP) player, EnumPacketServer.values()[buf.readInt()]);
		
		} catch (Exception e) {
			System.err.println(player + e.getMessage());
		}
	}

	private void handlePacket(ByteBuf buffer, EntityPlayerMP player, EnumPacketServer type) throws IOException {
		if(type == EnumPacketServer.UPDATE_PLAYER_DATA){
			ModelData data = ModelData.getData(player);
			data.setNBT(Server.readNBT(buffer));

			data.save();
			ModelDataController.Instance.updateSkinRegistry(data);
			NBTTagCompound delta = new NBTTagCompound();
			NBTTagList skins = new NBTTagList();
			NBTTagCompound item = new NBTTagCompound();
			new SkinRecord(data.playername, data.url, data.modelType, data.headwear).writeToNBT(item);
			skins.appendTag(item);
			delta.setTag("Skins", skins);
			Server.sendToAll(EnumPacketClient.SYNC_SKIN_REGISTRY, delta);
			Server.sendAssociatedData(player, EnumPacketClient.SEND_PLAYER_DATA, player.getCommandSenderName(), data.getNBT());
		}
	}
}
