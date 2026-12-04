package noppes.mpm.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class ModelScaleRenderer extends ModelRenderer {
    public float x, y, z;

	public ModelScaleRenderer(ModelBase par1ModelBase) {
		super(par1ModelBase);
	}
    public ModelScaleRenderer(ModelBase par1ModelBase, int par2, int par3)
    {
        this(par1ModelBase);
        if (par1ModelBase instanceof ModelMPM && ((ModelMPM) par1ModelBase).x64) {
            this.textureHeight = 64;
        }
        this.setTextureOffset(par2, par3);
    }

	public void setRotation(ModelRenderer model, float x, float y, float z) {
		model.rotateAngleX = x;
		model.rotateAngleY = y;
		model.rotateAngleZ = z;
	}

    public void render(float par1)
    {
  if(!showModel || isHidden)
            return;
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        super.render(par1);
        GL11.glPopMatrix();
    }
}
