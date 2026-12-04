package noppes.mpm.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import noppes.mpm.SkinRecord;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.model.part.head.ModelHeadwear;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import noppes.mpm.ModelData;

public class CustomSkullRenderer extends TileEntitySkullRenderer {
    private static final ModelBase DUMMY_MODEL = new ModelBase() {};

    private final ModelRenderer baseHead64;
    private final ModelRenderer hatHead64;
    private final ModelHeadwear solidHeadwear64;
    private final ModelRenderer baseHead32;
    private final ModelRenderer hatHead32;
    private final ModelHeadwear solidHeadwear32;

    public CustomSkullRenderer() {
        baseHead64 = createHead(0, 0, 64);
        hatHead64 = createHead(32, 0, 64);
        solidHeadwear64 = new ModelHeadwear(DUMMY_MODEL);
        baseHead32 = createHead(0, 0, 32);
        hatHead32 = createHead(32, 0, 32);
        solidHeadwear32 = new ModelHeadwear(DUMMY_MODEL, true);
    }

    private static ModelRenderer createHead(int textureX, int textureY, int textureHeight) {
        ModelRenderer head = new ModelRenderer(DUMMY_MODEL, textureX, textureY);
        head.setTextureSize(64, textureHeight);
        head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, textureX == 0 ? 0.0F : 0.5F);
        return head;
    }

    @Override
    public void func_152674_a(float x, float y, float z, int facing, float rotation, int skullType, GameProfile profile) {
        if (skullType != 3 || profile == null || StringUtils.isNullOrEmpty(profile.getName())) {
            super.func_152674_a(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        String url = null;
        int modelType = 0;
        byte headwear = 2;

        // 1. Сначала проверяем онлайн-игрока в текущем мире
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != null) {
            EntityPlayer player = mc.theWorld.getPlayerEntityByName(profile.getName());
            if (player != null) {
                ModelData data = ModelData.getData(player);
                if (data != null && data.url != null && !data.url.trim().isEmpty()) {
                    url = data.url.trim();
                    modelType = data.modelType;
                    headwear = data.headwear;
                }
            }
        }

        // 2. Если игрок оффлайн или у него не прогрузился ModelData — берём из реестра
        if (url == null) {
            SkinRecord record = ClientCacheController.getSkinRecord(profile.getName());
            if (record != null && record.url != null && !record.url.trim().isEmpty()) {
                url = record.url.trim();
                modelType = record.modelType;
                headwear = record.headwear;
            }
        }

        if (url == null || url.isEmpty()) {
            super.func_152674_a(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        boolean is64 = modelType > 0;
        ImageData image;
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            ResourceLocation loc = new ResourceLocation(url);
            image = ClientCacheController.getTexture(loc.getResourcePath());
        } else {
            ResourceLocation location = new ResourceLocation("skins/" + (modelType + "_" + url).hashCode());
            image = ClientCacheController.getPlayerSkin(url, is64, location);
        }

        if (image == null || !image.imageLoaded() || image.getLocation() == null) {
            super.func_152674_a(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        bindTexture(image.getLocation());
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        boolean cullEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean rescaleEnabled = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
        boolean alphaEnabled = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_CULL_FACE);
            if (facing != 1) {
                switch (facing) {
                    case 2:
                        GL11.glTranslatef(x + 0.5F, y + 0.25F, z + 0.74F);
                        rotation = 0.0F;
                        break;
                    case 3:
                        GL11.glTranslatef(x + 0.5F, y + 0.25F, z + 0.26F);
                        rotation = 180.0F;
                        break;
                    case 4:
                        GL11.glTranslatef(x + 0.74F, y + 0.25F, z + 0.5F);
                        rotation = 270.0F;
                        break;
                    case 5:
                    default:
                        GL11.glTranslatef(x + 0.26F, y + 0.25F, z + 0.5F);
                        rotation = 90.0F;
                        break;
                }
            } else {
                GL11.glTranslatef(x + 0.5F, y, z + 0.5F);
            }

            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            float scale = 0.0625F;
            float yaw = rotation * ((float) Math.PI / 180.0F);

            ModelRenderer base = is64 ? baseHead64 : baseHead32;
            base.rotateAngleY = yaw;
            base.render(scale);

            if (headwear == 2) {
                ModelHeadwear solid = is64 ? solidHeadwear64 : solidHeadwear32;
                solid.rotateAngleY = yaw;
                solid.render(scale);
            } else if (headwear == 1) {
                ModelRenderer hat = is64 ? hatHead64 : hatHead32;
                hat.rotateAngleY = yaw;
                hat.render(scale);
            }
        } finally {
            GL11.glPopMatrix();
            setEnabled(GL11.GL_CULL_FACE, cullEnabled);
            setEnabled(GL12.GL_RESCALE_NORMAL, rescaleEnabled);
            setEnabled(GL11.GL_ALPHA_TEST, alphaEnabled);
        }
    }

    private static void setEnabled(int capability, boolean enabled) {
        if (enabled) {
            GL11.glEnable(capability);
        } else {
            GL11.glDisable(capability);
        }
    }
}