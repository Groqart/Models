package noppes.mpm;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;
import noppes.mpm.controllers.ModelDataController;

import java.io.File;
import java.io.FileOutputStream;


public class ModelData extends ModelDataShared implements IExtendedEntityProperties{
	public ResourceLocation textureLocation = null;
	public boolean resourceInit = false;
	public boolean resourceLoaded = false;
	public boolean hadCustomTexture = false;


	public EntityPlayer player = null;
	public String playername = "";
	public String uuid = "";

	public int rev = MorePlayerModels.Revision;

	public int modelType = 0; 	// 	0: Steve, 1: Steve64, 2: Alex

	public String url= "";
	public String cloakUrl= "";

	public ModelData(){}

	public ModelData(EntityPlayer player){
		this.player = player;
		this.playername = player.getCommandSenderName();
		this.uuid = player.getUniqueID().toString();
	}

	public NBTTagCompound getNBT(){
		if(player != null){
			playername = player.getCommandSenderName();
			uuid = player.getUniqueID().toString();
		}
		NBTTagCompound compound = super.getNBT();
		compound.setInteger("Revision", rev);
		compound.setInteger("ModelType", modelType);
		compound.setString("CustomSkinUrl", url);
		compound.setString("CloakUrl", cloakUrl);
		compound.setString("PlayerName", playername);
		compound.setString("UUID", uuid);

		return compound;
	}
	
	public void setNBT(NBTTagCompound compound){
		String prevUrl = url;
		int prevModelType = modelType;
		super.setNBT(compound);
		rev = compound.getInteger("Revision");
		url = compound.getString("CustomSkinUrl");
		modelType = compound.getInteger("ModelType");
		cloakUrl = compound.getString("CloakUrl");

		if(!prevUrl.equals(url)) {
			resourceInit = false;
			resourceLoaded = false;
		}

		if(modelType != prevModelType) {
			resourceInit = false;
			resourceLoaded = false;
		}

		if(player != null){
			playername = player.getCommandSenderName();
			uuid = player.getUniqueID().toString();
		}
		else{
			playername = compound.getString("PlayerName");
			uuid = compound.getString("UUID");
		}
	}

	public ModelData copy(){
		ModelData data = new ModelData();
		data.setNBT(this.getNBT());
		data.player = player;
		data.resourceLoaded = false;
		return data;
	}

	@Override
	public void saveNBTData(NBTTagCompound compound){}

	@Override
	public void loadNBTData(NBTTagCompound compound) {}
	@Override
	public void init(Entity entity, World world) {}

	public synchronized void save() {
		if(uuid.isEmpty())
			return;
		final NBTTagCompound compound = getNBT();
		final String filename;
		filename = uuid + ".dat";
		ModelDataController.Instance.putModelDataCache(uuid, this);
		ModelDataController.modelDataThread.execute(() -> {
			try {
				File saveDir = ModelDataController.getSaveDir();
				File file = new File(saveDir, filename + "_new");
				File file1 = new File(saveDir, filename);
				CompressedStreamTools.writeCompressed(compound, new FileOutputStream(file));
				if(file1.exists()){
					file1.delete();
				}
				file.renameTo(file1);
			} catch (Exception e) {
				LogWriter.except(e);
			}
		});
	}


	public void load() {
		NBTTagCompound data = ModelDataController.Instance.loadModelData(player.getUniqueID().toString());
		if (data != null) {
			this.setNBT(data);
		}
	}

	public static ModelData getData(EntityPlayer entity) {
		if (entity.worldObj.isRemote) {
			return MorePlayerModels.proxy.getClientPlayerData(entity);
		} else {
			return ModelDataController.Instance.getModelData(entity);
		}
	}
}
