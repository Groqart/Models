package noppes.mpm.client;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.entity.MPMRendererHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.client.event.*;
import noppes.mpm.ModelData;
import noppes.mpm.client.controller.ClientCacheController;

public class RenderEvent {
	public static RenderEvent Instance;
	public static RenderMPM renderer = new RenderMPM();
	public static long lastSkinTick = -10;
	public final static long MaxSkinTick = 6;
	private ModelData data;

	public RenderEvent(){
		Instance = this;
	}

	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void pre(RenderPlayerEvent.Pre event){
		if(!(event.entity instanceof AbstractClientPlayer))
			return;

		EntityPlayer player = event.entityPlayer;
		if (!isValidPlayer(player))
			return;
		data = ModelData.getData(player);
		if(data == null)
			return;

		renderer.setModelData(data);
		setModels(event.renderer);


		boolean hasCustomUrl = data.url != null && !data.url.isEmpty();
		if(data.textureLocation != null){
			if(hasCustomUrl){
				ImageData imageData = ClientCacheController.getTextureUnsafe(data.textureLocation.getResourcePath());
				if(imageData == null || !imageData.imageLoaded()){
					data.resourceInit = false;
				} else {
					renderer.setPlayerTexture((AbstractClientPlayer) player, data.textureLocation);
				}
			} else if (!data.hadCustomTexture) {
				renderer.setPlayerTexture((AbstractClientPlayer) player, data.textureLocation);
			}
		}

		if((!data.resourceInit || (hasCustomUrl && data.textureLocation == null)) && lastSkinTick > MaxSkinTick) {
			lastSkinTick = 0;
			renderer.loadPlayerResource(player, data);
			data.resourceInit = true;
		}

		if(!(event.renderer instanceof RenderMPM)){
			RenderManager.instance.entityRenderMap.put(EntityPlayer.class, renderer);
			RenderManager.instance.entityRenderMap.put(EntityPlayerSP.class, renderer);
			RenderManager.instance.entityRenderMap.put(EntityPlayerMP.class, renderer);
			RenderManager.instance.entityRenderMap.put(EntityOtherPlayerMP.class, renderer);
			RenderManager.instance.entityRenderMap.put(EntityClientPlayerMP.class, renderer);
			RenderManager.instance.entityRenderMap.put(AbstractClientPlayer.class, renderer);
		}
	}


	private boolean isValidPlayer(EntityPlayer player) {
		Minecraft mc = Minecraft.getMinecraft();
		return player != null && player.worldObj != null && mc.theWorld != null
				&& player.worldObj == mc.theWorld && player.getGameProfile() != null
				&& player.getCommandSenderName() != null && !player.getCommandSenderName().isEmpty();
	}

	private void setModels(RenderPlayer render){
		if(MPMRendererHelper.getMainModel(render) == renderer.modelBipedMain)
			return;
		ReflectionHelper.setPrivateValue(RenderPlayer.class, render, renderer.modelBipedMain, 1);
		ReflectionHelper.setPrivateValue(RenderPlayer.class, render, renderer.modelArmorChestplate, 2);
		ReflectionHelper.setPrivateValue(RenderPlayer.class, render, renderer.modelArmor, 3);
		MPMRendererHelper.setMainModel(render, renderer.modelBipedMain);
	}

	@SubscribeEvent(priority=EventPriority.LOWEST)
	public void special(RenderPlayerEvent.Specials.Pre event){
		if (!(event.entityPlayer instanceof AbstractClientPlayer) || !isValidPlayer(event.entityPlayer))
			return;
		data = ModelData.getData(event.entityPlayer);
		if (data == null)
			return;

		event.renderItem = false;
		event.renderHelmet = false;
		renderer.renderItem(event.entityPlayer);
		renderer.renderHelmet(event.entityPlayer);
	}

}
