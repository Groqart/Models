package noppes.mpm.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import noppes.mpm.ModelData;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.model.ModelMPM;
import org.lwjgl.opengl.GL11;

import java.util.UUID;

import static net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED;
import static net.minecraftforge.client.IItemRenderer.ItemRendererHelper.BLOCK_3D;
import static noppes.mpm.client.RenderEvent.lastSkinTick;

public class RenderMPM extends RenderPlayer {
	public ModelMPM modelBipedMain;
	public ModelMPM modelArmorChestplate;
	public ModelMPM modelArmor;
	private ModelData data;

	// ModelMPM Presets
	// Steve
	public static final ModelMPM steve32 = new ModelMPM(0, 0);
	public static final ModelMPM steve64 = new ModelMPM(0, false);
	public static final ModelMPM alex = new ModelMPM(0, true);

	public static final ModelMPM steveArmorChest = new ModelMPM(1,0);
	public static final ModelMPM steveArmor = new ModelMPM(0.5F,0);

	public static final ModelMPM alex32armorChest = new ModelMPM(1,1);
	public static final ModelMPM alex32armor = new ModelMPM(0.5F,1);

	public static final ResourceLocation steve64Skin = new ResourceLocation("moreplayermodels:textures/skins/steve.png");
	public static final ResourceLocation alexSkin = new ResourceLocation("moreplayermodels:textures/skins/alex.png");

	public RenderMPM() {
		super();
		this.setRenderManager(RenderManager.instance);
		this.modelBipedMain = new ModelMPM(0, 0);
		this.modelArmor = new ModelMPM(0.5f, 0);
		this.modelArmorChestplate = new ModelMPM(1.0f, 0);
	}

	public void setModelData(ModelData data){
		this.data = data;
		this.setModelType(data);
		modelBipedMain.setPlayerData(data);
		modelArmorChestplate.setPlayerData(data);
		modelArmor.setPlayerData(data);
	}


	public void loadPlayerResource(EntityPlayer pl, ModelData data) {
		AbstractClientPlayer player = (AbstractClientPlayer) pl;
		String url = data.url == null ? "" : data.url.trim();
		if (!url.isEmpty()) {
			if (!url.startsWith("http://") && !url.startsWith("https://")) {
				ResourceLocation location = new ResourceLocation(url);
				try {
					ImageData image = ClientCacheController.getTexture(location.getResourcePath());
					data.textureLocation = image.getLocation();
				} catch (Exception exception) {
					data.textureLocation = null;
					data.resourceInit = false;
				}
			} else {
				ResourceLocation location = new ResourceLocation("skins/" + (data.modelType + "_" + url).hashCode());
				ImageData image = ClientCacheController.getPlayerSkin(url, data.modelType > 0, location);
				data.textureLocation = image.getLocation();
			}
			if (data.textureLocation != null) {
				data.hadCustomTexture = true;
				setPlayerTexture(player, data.textureLocation);
			}
			return;
		}
		if (data.hadCustomTexture) {
			setPlayerTexture(player, null);
			data.hadCustomTexture = false;
		}
		data.textureLocation = null;
		data.resourceLoaded = true;
	}


	public void setPlayerTexture(AbstractClientPlayer player, ResourceLocation texture){
		player.func_152121_a(Type.SKIN, texture);
	}

	@Override
	public void renderFirstPersonArm(EntityPlayer player){
		if (!(player instanceof AbstractClientPlayer))
			return;
		Minecraft mc = Minecraft.getMinecraft();
		if (player.worldObj == null || mc.theWorld == null || player.worldObj != mc.theWorld
				|| player.getGameProfile() == null || player.getCommandSenderName() == null || player.getCommandSenderName().isEmpty())
			return;

		data = ModelData.getData(player);
		if(data == null)
			return;


		boolean hasCustomUrl = data.url != null && !data.url.isEmpty();
		if(data.resourceInit && data.textureLocation != null && (hasCustomUrl || !data.hadCustomTexture)){
			if(hasCustomUrl){
				ImageData imageData = ClientCacheController.getTextureUnsafe(data.textureLocation.getResourcePath());
				if(imageData == null || !imageData.imageLoaded()){
					data.resourceInit = false;
				}
			}
				setPlayerTexture((AbstractClientPlayer) player, data.textureLocation);
		}

		if((!data.resourceInit || (hasCustomUrl && data.textureLocation == null)) && lastSkinTick > RenderEvent.MaxSkinTick){
			lastSkinTick = 0;
			loadPlayerResource(player, data);
			data.resourceInit = true;
		}
		setModelData(data);

		float f = 1.0F;
		GL11.glColor3f(f, f, f);
		this.modelBipedMain.onGround = 0.0F;
		this.modelBipedMain.isSneak = false;
		this.modelBipedMain.isRiding = false;
		this.modelBipedMain.aimedBow = false;
		this.modelBipedMain.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, player);
		this.modelBipedMain.renderArms(player, 0.0625F, true);
	}

	public void renderItem(EntityPlayer par1AbstractClientPlayer) {
		ItemStack itemstack1 = par1AbstractClientPlayer.inventory.getCurrentItem();

		if (itemstack1 != null)
		{
			GL11.glPushMatrix();
			GL11.glTranslatef(0.0F, 0.0F, 0.0F);
			this.modelBipedMain.bipedRightArm.postRender(0.0625F);
			GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);

			if (par1AbstractClientPlayer.fishEntity != null)
			{
				itemstack1 = new ItemStack(Items.stick);
			}

			EnumAction enumaction = null;

			if (par1AbstractClientPlayer.getItemInUseCount() > 0)
			{
				enumaction = itemstack1.getItemUseAction();
			}

			IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(itemstack1, EQUIPPED);
			boolean is3D = (customRenderer != null && customRenderer.shouldUseRenderHelper(EQUIPPED, itemstack1, BLOCK_3D));

			if (is3D || itemstack1.getItem() instanceof ItemBlock && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(itemstack1.getItem()).getRenderType()))
			{
				float f3 = 0.5F;
				GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
				f3 *= 0.75F;
				GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
				GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
				GL11.glScalef(-f3, -f3, f3);
			}
			else if (itemstack1.getItem() == Items.bow)
			{
				float f3 = 0.625F;
				GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
				GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
				GL11.glScalef(f3, -f3, f3);
				GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
				GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
			}
			else if (itemstack1.getItem().isFull3D())
			{
				float f3 = 0.625F;

				if (itemstack1.getItem().shouldRotateAroundWhenRendering())
				{
					GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
					GL11.glTranslatef(0.0F, -0.125F, 0.0F);
				}

				if (par1AbstractClientPlayer.getItemInUseCount() > 0 && enumaction == EnumAction.block)
				{
					GL11.glTranslatef(0.05F, 0.0F, -0.1F);
					GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
					GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
					GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
				}

				GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
				GL11.glScalef(f3, -f3, f3);
				GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
				GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
			}
			else
			{
				float f3 = 0.375F;
				GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
				GL11.glScalef(f3, f3, f3);
				GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
				GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
				GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
			}

			float f4;
			float f12;
			int k;

			if (itemstack1.getItem().requiresMultipleRenderPasses())
			{
				for (k = 0; k <= itemstack1.getItem().getRenderPasses(itemstack1.getItemDamage()); ++k)
				{
					int i = itemstack1.getItem().getColorFromItemStack(itemstack1, k);
					f12 = (float)(i >> 16 & 255) / 255.0F;
					f4 = (float)(i >> 8 & 255) / 255.0F;
					float f5 = (float)(i & 255) / 255.0F;
					GL11.glColor4f(f12, f4, f5, 1.0F);
					this.renderManager.itemRenderer.renderItem(par1AbstractClientPlayer, itemstack1, k);
				}
			}
			else
			{
				k = itemstack1.getItem().getColorFromItemStack(itemstack1, 0);
				float f11 = (float)(k >> 16 & 255) / 255.0F;
				f12 = (float)(k >> 8 & 255) / 255.0F;
				f4 = (float)(k & 255) / 255.0F;
				GL11.glColor4f(f11, f12, f4, 1.0F);
				this.renderManager.itemRenderer.renderItem(par1AbstractClientPlayer, itemstack1, 0);
			}

			GL11.glPopMatrix();
		}
	}

	public void renderHelmet(EntityPlayer entityPlayer) {
		ItemStack itemstack = entityPlayer.inventory.armorItemInSlot(3);
		if(itemstack == null)
			return;
		GL11.glPushMatrix();
		this.modelBipedMain.bipedHead.postRender(0.0625F);
		float f1;

		if (itemstack.getItem() instanceof ItemBlock)
		{
			IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(itemstack, EQUIPPED);
			boolean is3D = (customRenderer != null && customRenderer.shouldUseRenderHelper(EQUIPPED, itemstack, BLOCK_3D));

			if (is3D || RenderBlocks.renderItemIn3d(Block.getBlockFromItem(itemstack.getItem()).getRenderType()))
			{
				f1 = 0.625F;
				GL11.glTranslatef(0.0F, -0.25F, 0.0F);
				GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
				GL11.glScalef(f1, -f1, -f1);
			}

			this.renderManager.itemRenderer.renderItem(entityPlayer, itemstack, 0);
		}
		else if (itemstack.getItem() == Items.skull)
		{
			f1 = 1.0625F;
			GL11.glScalef(f1, -f1, -f1);
			GameProfile gameprofile = null;

			if (itemstack.hasTagCompound())
			{
				NBTTagCompound nbttagcompound = itemstack.getTagCompound();

				if (nbttagcompound.hasKey("SkullOwner", 10))
				{
					gameprofile = NBTUtil.func_152459_a(nbttagcompound.getCompoundTag("SkullOwner"));
				}
				else if (nbttagcompound.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(nbttagcompound.getString("SkullOwner")))
				{
					gameprofile = new GameProfile((UUID)null, nbttagcompound.getString("SkullOwner"));
				}
			}

			TileEntitySkullRenderer.field_147536_b.func_152674_a(-0.5F, 0.0F, -0.5F, 1, 180.0F, itemstack.getItemDamage(), gameprofile);
		}

		GL11.glPopMatrix();

	}

	@Override
	protected ResourceLocation getEntityTexture(AbstractClientPlayer player){
		return player.getLocationSkin();
	}

	public void setModelType(ModelData data){
		int modelVal = data.modelType;
		if(modelVal ==  1){
			this.modelBipedMain = steve64;
			this.modelArmorChestplate = steveArmorChest;
			this.modelArmor = steveArmor;
		}
		else if(modelVal ==  2){
			this.modelBipedMain = alex;
			this.modelArmorChestplate = alex32armorChest;
			this.modelArmor = alex32armor;
		}
		else{
			this.modelBipedMain = steve32;
			this.modelArmorChestplate = steveArmorChest;
			this.modelArmor = steveArmor;
		}
	}
}
