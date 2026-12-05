package noppes.mpm.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class CustomSkullRenderer extends TileEntitySkullRenderer {
    private static final ModelBase DUMMY_MODEL = new ModelBase() {};

    private final TileEntitySpecialRenderer fallbackRenderer;
    private final Method fallbackRenderMethod;
    private final ModelRenderer baseHead64;
    private final ModelRenderer hatHead64;
    private final ModelHeadwear solidHeadwear64;
    private final ModelRenderer baseHead32;
    private final ModelRenderer hatHead32;
    private final ModelHeadwear solidHeadwear32;

    public CustomSkullRenderer(TileEntitySpecialRenderer fallbackRenderer) {
        this.fallbackRenderer = fallbackRenderer;
        this.fallbackRenderMethod = findFallbackRenderMethod(fallbackRenderer);
        baseHead64 = createHead(0, 0, 64);
        hatHead64 = createHead(32, 0, 64);
        solidHeadwear64 = new ModelHeadwear(DUMMY_MODEL);
        baseHead32 = createHead(0, 0, 32);
        hatHead32 = createHead(32, 0, 32);
        solidHeadwear32 = new ModelHeadwear(DUMMY_MODEL, true);
    }

    private static Method findFallbackRenderMethod(TileEntitySpecialRenderer renderer) {
        if (renderer == null || renderer instanceof TileEntitySkullRenderer) {
            return null;
        }

        try {
            return renderer.getClass().getMethod("renderSkull", float.class, float.class, float.class,
                    int.class, float.class, int.class, GameProfile.class);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static ModelRenderer createHead(int textureX, int textureY, int textureHeight) {
        ModelRenderer head = new ModelRenderer(DUMMY_MODEL, textureX, textureY);
        head.setTextureSize(64, textureHeight);
        head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, textureX == 0 ? 0.0F : 0.5F);
        return head;
    }

    @Override
    public void func_152674_a(float x, float y, float z, int facing, float rotation, int skullType, GameProfile profile) {
        CustomSkin skin = getCustomSkin(profile);
        if (skullType != 3 || skin == null) {
            renderFallback(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        ImageData image = getImageData(skin);

        if (image == null || !image.imageLoaded() || image.getLocation() == null) {
            renderFallback(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        boolean is64 = image.getTotalHeight() >= 64;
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

            if (skin.headwear == 2) {
                ModelHeadwear solid = is64 ? solidHeadwear64 : solidHeadwear32;
                solid.rotateAngleY = yaw;
                solid.render(scale);
            } else if (skin.headwear == 1) {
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

    public boolean hasLoadedCustomSkin(GameProfile profile) {
        CustomSkin skin = getCustomSkin(profile);
        if (skin == null) {
            return false;
        }

        ImageData image = getImageData(skin);
        return image != null && image.imageLoaded() && image.getLocation() != null;
    }

    private CustomSkin getCustomSkin(GameProfile profile) {
        if (profile == null || StringUtils.isNullOrEmpty(profile.getName())) {
            return null;
        }

        String url = null;
        int modelType = 0;
        byte headwear = 2;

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

        if (url == null) {
            SkinRecord record = ClientCacheController.getSkinRecord(profile.getName());
            if (record != null && record.url != null && !record.url.trim().isEmpty()) {
                url = record.url.trim();
                modelType = record.modelType;
                headwear = record.headwear;
            }
        }

        return url == null || url.isEmpty() ? null : new CustomSkin(url, modelType, headwear);
    }

    private static ImageData getImageData(CustomSkin skin) {
        if (!skin.url.startsWith("http://") && !skin.url.startsWith("https://")) {
            ResourceLocation location = new ResourceLocation(skin.url);
            return ClientCacheController.getTexture(location.getResourcePath());
        }

        ResourceLocation location = new ResourceLocation("skins/" + (skin.modelType + "_" + skin.url).hashCode());
        return ClientCacheController.getPlayerSkin(skin.url, skin.modelType > 0, location);
    }

    private void renderFallback(float x, float y, float z, int facing, float rotation, int skullType, GameProfile profile) {
        if (fallbackRenderer instanceof TileEntitySkullRenderer) {
            ((TileEntitySkullRenderer) fallbackRenderer).func_152674_a(x, y, z, facing, rotation, skullType, profile);
            return;
        }

        if (fallbackRenderMethod != null) {
            try {
                fallbackRenderMethod.invoke(fallbackRenderer, x, y, z, facing, rotation, skullType, profile);
                return;
            } catch (IllegalAccessException ignored) {
            } catch (InvocationTargetException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                if (cause instanceof Error) {
                    throw (Error) cause;
                }
            }
        }

        super.func_152674_a(x, y, z, facing, rotation, skullType, profile);
    }

    private static final class CustomSkin {
        private final String url;
        private final int modelType;
        private final byte headwear;

        private CustomSkin(String url, int modelType, byte headwear) {
            this.url = url;
            this.modelType = modelType;
            this.headwear = headwear;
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