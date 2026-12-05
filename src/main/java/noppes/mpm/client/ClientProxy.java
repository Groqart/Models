package noppes.mpm.client;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;
import noppes.mpm.CommonProxy;
import noppes.mpm.ModelData;
import noppes.mpm.MorePlayerModels;
import noppes.mpm.client.controller.ClientDataController;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy{

	public static KeyBinding Screen;

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world,
			int x, int y, int z) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void load() {
		MorePlayerModels.Channel.register(new PacketHandlerClient());

		ClientRegistry.registerKeyBinding(Screen = new KeyBinding("CharacterScreen", Keyboard.KEY_F12, "key.categories.gameplay"));

		FMLCommonHandler.instance().bus().register(new ClientEventHandler());
		MinecraftForge.EVENT_BUS.register(new RenderEvent());

		RenderingRegistry.registerEntityRenderingHandler(EntityPlayer.class, RenderEvent.renderer);
	}

	@Override
	public void postLoad() {
		TileEntitySpecialRenderer previousRenderer = TileEntityRendererDispatcher.instance.getSpecialRendererByClass(TileEntitySkull.class);
		CustomSkullRenderer skullRenderer = new CustomSkullRenderer(previousRenderer);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySkull.class, skullRenderer);
		TileEntitySkullRenderer.field_147536_b = skullRenderer;

		ItemStack playerSkull = new ItemStack(Items.skull, 1, 3);
		IItemRenderer previousItemRenderer = MinecraftForgeClient.getItemRenderer(playerSkull, IItemRenderer.ItemRenderType.INVENTORY);
		if (previousItemRenderer != null) {
			MinecraftForgeClient.registerItemRenderer(Items.skull, new CustomItemSkullRenderer(previousItemRenderer, skullRenderer));
		}
	}

	public ModelData getClientPlayerData(EntityPlayer player) {
		return ClientDataController.Instance().getPlayerData(player);
	}

	public static void bindTexture(ResourceLocation location) {
		try{
			if(location == null)
				return;
			TextureManager texturemanager = Minecraft.getMinecraft().getTextureManager();
			if(location != null)
				texturemanager.bindTexture((ResourceLocation) location);
		}
		catch(NullPointerException ex){

		}
		catch(ReportedException ex){

		}
	}
}
