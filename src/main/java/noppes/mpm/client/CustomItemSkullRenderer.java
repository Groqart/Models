package noppes.mpm.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class CustomItemSkullRenderer implements IItemRenderer {
    private final IItemRenderer previousRenderer;
    private final CustomSkullRenderer skullRenderer;

    public CustomItemSkullRenderer(IItemRenderer previousRenderer, CustomSkullRenderer skullRenderer) {
        this.previousRenderer = previousRenderer;
        this.skullRenderer = skullRenderer;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return previousRenderer.handleRenderType(item, type);
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return previousRenderer.shouldUseRenderHelper(type, item, helper);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GameProfile profile = getGameProfile(item);
        if (item.getItem() == Items.skull && item.getItemDamage() == 3 && skullRenderer.hasLoadedCustomSkin(profile)) {
            renderCustomSkull(type, item, profile, data);
        } else {
            previousRenderer.renderItem(type, item, data);
        }
    }

    private void renderCustomSkull(ItemRenderType type, ItemStack item, GameProfile profile, Object... data) {
        GL11.glPushMatrix();
        try {
            switch (type) {
                case ENTITY:
                    renderSkull(-0.25F, -0.5F, -0.5F, item, profile);
                    break;
                case EQUIPPED:
                    renderSkull(0.5F, 0.0F, 0.0F, item, profile);
                    break;
                case EQUIPPED_FIRST_PERSON:
                    renderSkull(0.5F, 0.35F, 0.25F, item, profile);
                    break;
                case INVENTORY:
                    GL11.glScalef(1.5F, 1.5F, 1.5F);
                    renderSkull(0.75F, 0.30F, 0.5F, item, profile);
                    break;
                default:
                    previousRenderer.renderItem(type, item, data);
            }
        } finally {
            GL11.glPopMatrix();
        }
    }

    private void renderSkull(float x, float y, float z, ItemStack item, GameProfile profile) {
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, z);
            skullRenderer.func_152674_a(0.0F, 0.0F, 0.0F, 0, 0.0F, item.getItemDamage(), profile);
        } finally {
            GL11.glPopMatrix();
        }
    }

    private static GameProfile getGameProfile(ItemStack item) {
        if (!item.hasTagCompound()) {
            return null;
        }

        NBTTagCompound compound = item.getTagCompound();
        if (compound.hasKey("SkullOwner", 10)) {
            return NBTUtil.func_152459_a(compound.getCompoundTag("SkullOwner"));
        }
        if (compound.hasKey("SkullOwner", 8) && !compound.getString("SkullOwner").isEmpty()) {
            return new GameProfile(null, compound.getString("SkullOwner"));
        }
        return null;
    }
}