package noppes.mpm.client.model;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import noppes.mpm.ModelData;
import noppes.mpm.client.ClientProxy;
import noppes.mpm.client.ImageData;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.model.part.ModelLimbWear;
import noppes.mpm.client.model.part.body.ModelBodywear;
import noppes.mpm.client.model.part.body.ModelCape;
import noppes.mpm.client.model.part.head.ModelHeadwear;
import org.lwjgl.opengl.GL11;

import java.util.Random;

public class ModelMPM extends ModelBiped{
	public ModelData data;

	private ModelCape cape;

	public ModelRenderer bipedBodywear;
	public ModelRenderer bipedRightArmWear;
	public ModelRenderer bipedLeftArmwear;
	public ModelRenderer bipedRightLegWear;
	public ModelRenderer bipedLeftLegWear;

	private ModelScaleRenderer headwear;
	private ModelScaleRenderer bodywear;
	private final ModelScaleRenderer solidLeftArmWear;
	private final ModelScaleRenderer solidRightArmWear;
	private final ModelScaleRenderer solidLeftLegWear;
	private final ModelScaleRenderer solidRightLegWear;

	public boolean currentlyPlayerTexture;

	public boolean isArmor;
	public boolean x64 = false;

	// Steve 64x64 and Alex 64x64
	public ModelMPM(float par1, boolean alex) {

		super(par1);
		isArmor = par1 > 0;
		x64 = true;
		float par2 = 0;

		this.bipedCloak = new ModelRenderer(this, 0, 0);
		this.bipedCloak.setTextureSize(64,32);
		this.bipedCloak.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, par1);

		this.cape = new ModelCape(this);

		this.bipedEars = new ModelRenderer(this, 24, 0);
		this.bipedEars.setTextureSize(64, 32);
		this.bipedEars.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, par1);

		this.bipedHead = (new ModelScaleRenderer(this, 0, 0));
		this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, par1);
		this.bipedHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		this.bipedHeadwear = (new ModelScaleRenderer(this, 32, 0));
		this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, par1 + 0.5F);
		this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		this.bipedBody = (new ModelScaleRenderer(this, 16, 16));
		this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, par1);
		this.bipedBody.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		// New Extension
		this.bipedBodywear = (new ModelScaleRenderer(this, 16, 32));
		this.bipedBodywear.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, par1 + 0.5F);
		this.bipedBody.addChild(this.bipedBodywear);
		// this.bipedBodywear.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		bodywear = new ModelBodywear(this, 64, 64);
		this.bipedBody.addChild(bodywear);

		// Steve 64x64 Model or Alex 64x64 Model
		if (alex){
			// Alex Version
			this.bipedRightArm = (new ModelScaleRenderer(this, 40, 16));
			this.bipedRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, par1);
			this.bipedRightArm.setRotationPoint(-5.0F, 2.5F + par2, 0.0F);

			this.bipedLeftArm = new ModelScaleRenderer(this, 32, 48);
			this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, par1);
			this.bipedLeftArm.setRotationPoint(5.0F, 2.5F + par2, 0.0F);

			this.bipedRightArmWear = (new ModelScaleRenderer(this, 40, 32));
			this.bipedRightArmWear.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, par1 + 0.25F);
			this.bipedRightArm.addChild(this.bipedRightArmWear);
			this.solidRightArmWear = new ModelLimbWear(this,"arm","right","Alex");
			this.bipedRightArm.addChild(this.solidRightArmWear);

			this.bipedLeftArmwear = new ModelScaleRenderer(this, 48, 48);
			this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, par1 + 0.25F);
			this.bipedLeftArm.addChild(this.bipedLeftArmwear);
			this.solidLeftArmWear = new ModelLimbWear(this,"arm","left","Alex");
			this.bipedLeftArm.addChild(this.solidLeftArmWear);
		}
		else{
			// Steve Version
			this.bipedRightArm = (new ModelScaleRenderer(this, 40, 16));
			this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, par1);
			this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + par2, 0.0F);

			this.bipedLeftArm = new ModelScaleRenderer(this, 32, 48);
			this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, par1);
			this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + par2, 0.0F);

			this.bipedRightArmWear = (new ModelScaleRenderer(this, 40, 32));
			this.bipedRightArmWear.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, par1 + 0.25F);
			this.bipedRightArm.addChild(this.bipedRightArmWear);
			this.solidRightArmWear = new ModelLimbWear(this,"arm","right","Steve");
			this.bipedRightArm.addChild(this.solidRightArmWear);

			this.bipedLeftArmwear = new ModelScaleRenderer(this, 48, 48);
			this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, par1 + 0.25F);
			this.bipedLeftArm.addChild(this.bipedLeftArmwear);
			this.solidLeftArmWear = new ModelLimbWear(this,"arm","left","Steve");
			this.bipedLeftArm.addChild(this.solidLeftArmWear);
		}

		this.bipedRightLeg = (new ModelScaleRenderer(this, 0, 16));
		this.bipedRightLeg.addBox(-2.08F, 0.0F, -2.0F, 4, 12, 4, par1);
		this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + par2, 0.0F);

		this.bipedLeftLeg = new ModelScaleRenderer(this, 16, 48);
		this.bipedLeftLeg.addBox(-1.92F, 0.0F, -2.0F, 4, 12, 4, par1);
		this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + par2, 0.0F);

		this.bipedRightLegWear = (new ModelScaleRenderer(this, 0, 32));
		this.bipedRightLegWear.addBox(-2.08F, 0.0F, -2.0F, 4, 12, 4, par1 + 0.25F);
		this.bipedRightLeg.addChild(this.bipedRightLegWear);
		this.solidRightLegWear = new ModelLimbWear(this,"leg","right","Steve");
		this.bipedRightLeg.addChild(this.solidRightLegWear);

		this.bipedLeftLegWear = new ModelScaleRenderer(this, 0, 48);
		this.bipedLeftLegWear.addBox(-1.92F, 0.0F, -2.0F, 4, 12, 4, par1 + 0.25F);
		this.bipedLeftLeg.addChild(this.bipedLeftLegWear);
		this.solidLeftLegWear = new ModelLimbWear(this,"leg","left","Steve");
		this.bipedLeftLeg.addChild(this.solidLeftLegWear);


		headwear = new ModelHeadwear(this);
	}

	public ModelMPM(float par1, int alexArms) {
		super(par1);
		isArmor = par1 > 0;
		x64 = false;
		float par2 = 0;

		this.bipedCloak = new ModelRenderer(this, 0, 0);
		this.bipedCloak.setTextureSize(64,32);
		this.bipedCloak.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, par1);

		this.cape = new ModelCape(this);

		this.bipedEars = new ModelRenderer(this, 24, 0);
		this.bipedEars.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, par1);

		this.bipedHead = (new ModelScaleRenderer(this, 0, 0));
		this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, par1);
		this.bipedHead.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		this.bipedHeadwear = (new ModelScaleRenderer(this, 32, 0));
		this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, par1 + 0.5F);
		this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		this.bipedBody = (new ModelScaleRenderer(this, 16, 16));
		this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, par1);
		this.bipedBody.setRotationPoint(0.0F, 0.0F + par2, 0.0F);

		if (alexArms == 0) {
			this.bipedRightArm = new ModelScaleRenderer(this, 40, 16);
			this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, par1);
			this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + par2, 0.0F);

			this.bipedLeftArm = new ModelScaleRenderer(this, 40, 16);
			this.bipedLeftArm.mirror = true;
			this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, par1);
			this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + par2, 0.0F);
		} else {
			this.bipedRightArm = (new ModelScaleRenderer(this, 40, 16));
			this.bipedLeftArm = new ModelScaleRenderer(this, 40, 16);
			this.bipedLeftArm.mirror = true;

			if (isArmor) {
				this.bipedLeftArm.setRotationPoint(5.0F, 2.5F + par2, 0.0F);
				this.bipedRightArm.addBox(-4.5F, -2.0F, -2.0F, 4, 12, 4, par1);
				this.bipedLeftArm.addBox(0.25F, -2.0F, -2.0F, 4, 12, 4, par1);
			} else {
				this.bipedLeftArm.setRotationPoint(5.0F, 2.5F + par2, 0.0F);
				this.bipedRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, par1);
				this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, par1);
			}
		}

		this.bipedRightLeg = new ModelScaleRenderer(this, 0, 16);
		this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, par1);
		this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + par2, 0.0F);

		this.bipedLeftLeg = new ModelScaleRenderer(this, 0, 16);
		this.bipedLeftLeg.mirror = true;
		this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, par1);
		this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + par2, 0.0F);

		// Body
		this.bipedBodywear = (new ModelScaleRenderer(this, 0, 0));
		this.bipedBody.addChild(this.bipedBodywear);

		bodywear = new ModelBodywear(this, 0, 0);
		this.bipedBody.addChild(bodywear);

		// Arms
		this.bipedRightArmWear = (new ModelScaleRenderer(this, 0, 0));
		this.bipedRightArm.addChild(this.bipedRightArmWear);
		this.solidRightArmWear = (new ModelScaleRenderer(this, 0, 0));
		this.bipedRightArm.addChild(this.solidRightArmWear);
		this.bipedLeftArmwear = new ModelScaleRenderer(this, 0, 0);
		this.bipedLeftArm.addChild(this.bipedLeftArmwear);
		this.solidLeftArmWear = (new ModelScaleRenderer(this, 0, 0));
		this.bipedLeftArm.addChild(this.solidLeftArmWear);

		// Legs
		this.bipedRightLegWear = (new ModelScaleRenderer(this, 0, 0));
		this.bipedRightLeg.addChild(this.bipedRightLegWear);
		this.solidRightLegWear = new ModelScaleRenderer(this, 0, 0);
		this.bipedRightLeg.addChild(this.solidRightLegWear);
		this.bipedLeftLegWear = new ModelScaleRenderer(this, 0, 0);
		this.bipedLeftLeg.addChild(this.bipedLeftLegWear);
		this.solidLeftLegWear = new ModelScaleRenderer(this, 0, 0);
		this.bipedLeftLeg.addChild(this.solidLeftLegWear);

		headwear = new ModelHeadwear(this, true);
	}
	
	public void setPlayerData(ModelData data){
		this.data = data;
	}
	
    @Override
    public void render(Entity par1Entity, float par2, float par3, float par4, float par5, float par6, float par7)
	    {
		currentlyPlayerTexture = false;
		this.setRotationAngles(par2, par3, par4, par5, par6, par7, par1Entity);
		renderHead(par1Entity, par7);
		renderArms(par1Entity, par7, false);
		renderBody(par1Entity, par7);
		renderCloak(par1Entity, par7);
		renderLegs(par1Entity, par7);
    }
    @Override
    public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity entity)
	    {
		super.setRotationAngles(par1, par2, par3, par4, par5, par6, entity);
    }

    public void loadPlayerTexture(AbstractClientPlayer player){
		if(!isArmor && !currentlyPlayerTexture){
			ClientProxy.bindTexture(player.getLocationSkin());
            currentlyPlayerTexture = true;
		}
    }

	private void renderHead(Entity entity, float f) {
		loadPlayerTexture((AbstractClientPlayer) entity);
		
		if (data == null) {
			bipedHead.render(f);
			bipedHeadwear.render(f);
			return;
		}
		if (!isArmor) {
			bipedHeadwear.showModel = data.headwear == 1;
		}
		headwear.isHidden = isArmor || data.headwear != 2;
		if (!headwear.isHidden) {
			headwear.rotateAngleX = bipedHeadwear.rotateAngleX;
			headwear.rotateAngleY = bipedHeadwear.rotateAngleY;
			headwear.rotateAngleZ = bipedHeadwear.rotateAngleZ;
			headwear.rotationPointX = bipedHeadwear.rotationPointX;
			headwear.rotationPointY = bipedHeadwear.rotationPointY;
			headwear.rotationPointZ = bipedHeadwear.rotationPointZ;
			headwear.render(f);
		}
		bipedHead.render(f);
		if (bipedHeadwear.showModel)
			bipedHeadwear.render(f);
	}
	
	private void renderBody(Entity entity, float f) {
		loadPlayerTexture((AbstractClientPlayer) entity);
		if (data != null) {
			bipedBodywear.isHidden = data.bodywear != 1;
			bodywear.isHidden = data.bodywear != 2;
		}
		bipedBody.render(f);
	}
	public void renderArms(Entity entity, float f, boolean bo){
		loadPlayerTexture((AbstractClientPlayer) entity);
		if (data != null) {
			boolean rightSelected = data.armwear == 1 || data.armwear == 2;
			boolean leftSelected = data.armwear == 1 || data.armwear == 3;
			boolean rightSolid = data.solidArmwear == 1 || data.solidArmwear == 2;
			boolean leftSolid = data.solidArmwear == 1 || data.solidArmwear == 3;
			bipedRightArmWear.isHidden = !rightSelected || rightSolid;
			bipedLeftArmwear.isHidden = !leftSelected || leftSolid;
			solidRightArmWear.isHidden = !rightSelected || !rightSolid;
			solidLeftArmWear.isHidden = !leftSelected || !leftSolid;
		}
		bipedRightArm.isHidden = false;
		bipedLeftArm.isHidden = bo;
		bipedRightArm.render(f);
		if (!bo)
			bipedLeftArm.render(f);
	}
	private void renderLegs(Entity entity, float f) {
		loadPlayerTexture((AbstractClientPlayer) entity);
		if (data != null) {
			boolean rightSelected = data.legwear == 1 || data.legwear == 2;
			boolean leftSelected = data.legwear == 1 || data.legwear == 3;
			boolean rightSolid = data.solidLegwear == 1 || data.solidLegwear == 2;
			boolean leftSolid = data.solidLegwear == 1 || data.solidLegwear == 3;
			bipedRightLegWear.isHidden = !rightSelected || rightSolid;
			bipedLeftLegWear.isHidden = !leftSelected || leftSolid;
			solidRightLegWear.isHidden = !rightSelected || !rightSolid;
			solidLeftLegWear.isHidden = !leftSelected || !leftSolid;
		}
		bipedRightLeg.render(f);
		bipedLeftLeg.render(f);
	}

	public void renderCloak(Entity npc, float f){
		AbstractClientPlayer player = (AbstractClientPlayer) npc;
		if(data != null && !player.isInvisible() && data.cloakUrl != null && !data.cloakUrl.isEmpty() && !isArmor && data.cloak == 1) {
			currentlyPlayerTexture = false;
			ResourceLocation location = new ResourceLocation("cloaks/" + data.cloakUrl.hashCode());
			ImageData imageData = ClientCacheController.getTexture(data.cloakUrl, location);
			if (!imageData.imageLoaded())
				return;

			try {
				imageData.bindTexture();
			} catch (Exception e) { return;
			}

			GL11.glPushMatrix();
			GL11.glTranslatef(0.0f, 0.0f, 0.125f);
			final double d3 = player.field_71091_bM + (player.field_71094_bP - player.field_71091_bM) * 0.0625 - (player.prevPosX + (player.posX - player.prevPosX) * 0.0625);
			final double d4 = player.field_71096_bN + (player.field_71095_bQ - player.field_71096_bN) * 0.0625 - (player.prevPosY + (player.posY - player.prevPosY) * 0.0625);
			final double d5 = player.field_71097_bO + (player.field_71085_bR - player.field_71097_bO) * 0.0625 - (player.prevPosZ + (player.posZ - player.prevPosZ) * 0.0625);
			final float f4 = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * 0.0625f;
			final double d6 = MathHelper.sin(f4 * 3.1415927f / 180.0f);
			final double d7 = -MathHelper.cos(f4 * 3.1415927f / 180.0f);
			float f5 = (float) d4 * 10.0f;
			if (f5 < -6.0f) {
				f5 = -6.0f;
			}
			if (f5 > 32.0f) {
				f5 = 32.0f;
			}
			float f6 = (float) (d3 * d6 + d5 * d7) * 100.0f;
			final float f7 = (float) (d3 * d7 - d5 * d6) * 100.0f;
			if (f6 < 0.0f) {
				f6 = 0.0f;
			}
			final float f8 = player.prevCameraYaw + (player.cameraYaw - player.prevCameraYaw) * 0.0625f;
			f5 += MathHelper.sin((player.prevDistanceWalkedModified + (player.distanceWalkedModified - player.prevDistanceWalkedModified) * 0.0625f) * 6.0f) * 32.0f * f8;
			if (player.isSneaking()) {
				f5 += 25.0f;
			}
			GL11.glRotatef(6.0f + f6 / 2.0f + f5, 1.0f, 0.0f, 0.0f);
			GL11.glRotatef(f7 / 2.0f, 0.0f, 0.0f, 1.0f);
			GL11.glRotatef(-f7 / 2.0f, 0.0f, 1.0f, 0.0f);
			GL11.glTranslatef(0.0f, 0.0f, 0.125f);
			GL11.glRotatef(180.0f, 0.0f, 1.0f, 0.0f);
			cape.cape.render(0.0625F);
			GL11.glPopMatrix();
		}
	}

	@Override
    public ModelRenderer getRandomModelBox(Random par1Random)
    {
		int random = par1Random.nextInt(5);
		switch(random){
		case 0:
			return bipedRightLeg;
		case 1:
			return bipedHead;
		case 2:
			return bipedLeftArm;
		case 3:
			return bipedRightArm;
		case 4:
			return bipedLeftLeg;
		}

		return bipedBody;
    }

}
