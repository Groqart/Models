package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import noppes.mpm.client.model.ModelMPM;

public class MPMRendererHelper {

	public static ModelBase getMainModel(RendererLivingEntity renderer) {
		return renderer.mainModel;
	}

	public static void setMainModel(RenderPlayer renderer, ModelMPM model) {
		renderer.mainModel = model;
	}
}