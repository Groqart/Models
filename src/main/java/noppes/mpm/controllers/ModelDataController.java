package noppes.mpm.controllers;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import noppes.mpm.LogWriter;
import noppes.mpm.ModelData;
import noppes.mpm.SkinRecord;
import noppes.mpm.util.CacheHashMap;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class ModelDataController {
	public static ModelDataController Instance;
	public HashMap<String, String> nameUUIDs;
	public final Map<String, SkinRecord> skinRegistry = new ConcurrentHashMap<>();
	private final CacheHashMap<String, CacheHashMap.CachedObject<ModelData>> modelDataCache = new CacheHashMap<>(60 * 60 * 1000);
	public static Executor modelDataThread;

	public ModelDataController(){
		Instance = this;
		modelDataThread = Executors.newSingleThreadExecutor();
	}

	public static File getSaveDir(){
		MinecraftServer server = MinecraftServer.getServer();
		File saves = new File(".");
		if (server != null && !server.isDedicatedServer()) {
			saves = new File(Minecraft.getMinecraft().mcDataDir, "saves");
		}
		if (server != null) {
			File savedir = new File(new File(saves, server.getFolderName()), "moreplayermodels");
			if (!savedir.exists()) {
				savedir.mkdir();
			}
			return savedir;
		}
		return null;
	}

	public NBTTagCompound loadModelData(String player){
		File saveDir = getSaveDir();
		String filename = player;
		if(filename.isEmpty())
			filename = "noplayername";

		filename += ".dat";
		try {
			File file = new File(saveDir, filename);
			if(file.exists()){
				return loadNBTData(file);
			}
		} catch (Exception e) {
			LogWriter.error("Error loading: " + filename, e);
		}

		return null;
	}

	public NBTTagCompound loadNBTData(File file){
		try {
			return CompressedStreamTools.readCompressed(new FileInputStream(file));
		} catch (Exception e) {
			LogWriter.error("Error loading: " + file.getName(), e);
		}
		return new NBTTagCompound();
	}

	public void putModelDataCache(final String uuid, final ModelData playerCompound) {
		synchronized (modelDataCache) {
			modelDataCache.put(uuid, new CacheHashMap.CachedObject<>(playerCompound));
		}
	}

	public ModelData getModelDataCache(final String uuid) {
		synchronized (modelDataCache) {
			if (!modelDataCache.containsKey(uuid)) {
				return null;
			}
			return modelDataCache.get(uuid).getObject();
		}
	}

	public void clearCache() {
		synchronized (modelDataCache) {
			modelDataCache.clear();
		}
	}

	public void updateSkinRegistry(ModelData data) {
		if (data == null || data.playername == null || data.playername.isEmpty())
			return;
		SkinRecord record = new SkinRecord(data.playername, data.url, data.modelType, data.headwear);
		skinRegistry.put(data.playername.toLowerCase(Locale.ROOT), record);
	}

	public void loadAllOfflineSkins() {
		skinRegistry.clear();
		File saveDir = getSaveDir();
		if (saveDir == null || !saveDir.exists())
			return;

		File[] files = saveDir.listFiles((dir, name) -> name.endsWith(".dat"));
		if (files == null)
			return;

		for (File file : files) {
			NBTTagCompound tag = loadNBTData(file);
			String name = tag.getString("PlayerName");
			if (name.isEmpty())
				continue;
			SkinRecord record = new SkinRecord(name, tag.getString("CustomSkinUrl"), tag.getInteger("ModelType"),
					tag.hasKey("Headwear") ? tag.getByte("Headwear") : (byte) 2);
			skinRegistry.put(name.toLowerCase(Locale.ROOT), record);
		}
	}

	public NBTTagCompound writeSkinRegistryNBT() {
		NBTTagCompound compound = new NBTTagCompound();
		NBTTagList list = new NBTTagList();
		for (SkinRecord record : skinRegistry.values()) {
			NBTTagCompound item = new NBTTagCompound();
			record.writeToNBT(item);
			list.appendTag(item);
		}
		compound.setTag("Skins", list);
		return compound;
	}

	public ModelData getModelData(EntityPlayer player){
		ModelData data = getModelDataCache(player.getUniqueID().toString());
		if(data != null){
			data.player = player;
			return data;
		}

		data = (ModelData) player.getExtendedProperties("MPMData");
		if(data == null){
			player.registerExtendedProperties("MPMData", data = new ModelData(player));
			data.load();
		}
		data.player = player;
		return data;
	}

	public static EntityPlayer getPlayerFromUUID(UUID uuid) {
		MinecraftServer server = MinecraftServer.getServer();
		if (server != null) {
			for (Object playerObj : server.getConfigurationManager().playerEntityList) {
				if (playerObj instanceof EntityPlayer) {
					EntityPlayer player = (EntityPlayer) playerObj;
					if (player.getUniqueID().equals(uuid)) {
						return player;
					}
				}
			}
		}
		return null;
	}

	public String hasPlayer(String username) {
		for(String name : nameUUIDs.keySet()){
			if(name.equalsIgnoreCase(username))
				return name;
		}

		return "";
	}
}