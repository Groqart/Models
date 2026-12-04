package noppes.mpm.client.model.part.body;

import net.minecraft.client.model.ModelRenderer;
import noppes.mpm.client.model.ModelMPM;

public class ModelCape extends ModelRenderer {
    public ModelRenderer cape;
    
    public ModelCape(ModelMPM base) {
        super(base);
        this.textureWidth = 64;
        this.textureHeight = 32;
        (this.cape = new ModelRenderer(base, 0, 0)).addBox(-5.0f, 0.0f, -1.0f, 10, 16, 1);
        this.cape.setRotationPoint(0.0f, 0.0f, 2.0f);
        this.cape.setTextureSize(64, 32);
        this.addChild(cape);
    }
}
