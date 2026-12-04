package noppes.mpm.client.controller;

import net.minecraft.util.ResourceLocation;
import noppes.mpm.client.ImageData;
import noppes.mpm.SkinRecord;
import noppes.mpm.config.ConfigClient;
import noppes.mpm.util.CacheHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientCacheController {
    private static final CacheHashMap<String, CacheHashMap.CachedObject<ImageData>> imageDataCache = new CacheHashMap<>((long) ConfigClient.CacheLife * 60 * 1000);
    private static final Map<String, SkinRecord> skinRegistry = new ConcurrentHashMap<>();
    public static boolean loaded = false;

    public static ImageData getPlayerSkin(String directory, boolean x64, ResourceLocation resource) {
        synchronized (imageDataCache) {
            if (!imageDataCache.containsKey(resource.getResourcePath())) {
                imageDataCache.put(resource.getResourcePath(), new CacheHashMap.CachedObject<>(new ImageData(directory, x64, resource)));
            }
            return imageDataCache.get(resource.getResourcePath()).getObject();
        }
    }

    public static ImageData getTexture(String directory) {
        synchronized (imageDataCache) {
            if (!imageDataCache.containsKey(directory)) {
                imageDataCache.put(directory, new CacheHashMap.CachedObject<>(new ImageData(directory)));
            }
            return imageDataCache.get(directory).getObject();
        }
    }

    public static ImageData getTexture(String url, ResourceLocation resource) {
        String key = resource.getResourcePath();
        synchronized (imageDataCache) {
            if (!imageDataCache.containsKey(key)) {
                imageDataCache.put(key, new CacheHashMap.CachedObject<>(new ImageData(url, resource)));
            }
            return imageDataCache.get(key).getObject();
        }
    }

    public static ImageData getTextureUnsafe(String directory) {
        synchronized (imageDataCache) {
            if (!imageDataCache.containsKey(directory)) {
               return null;
            }
            return imageDataCache.get(directory).getObject();
        }
    }

    public static void readSkinRegistry(NBTTagCompound compound) {
        NBTTagList list = compound.getTagList("Skins", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            SkinRecord record = new SkinRecord();
            record.readFromNBT(list.getCompoundTagAt(i));
            if (!record.playerName.isEmpty()) {
                skinRegistry.put(record.playerName.toLowerCase(Locale.ROOT), record);
            }
        }
    }

    public static SkinRecord getSkinRecord(String playerName) {
        if (playerName == null)
            return null;
        return skinRegistry.get(playerName.toLowerCase(Locale.ROOT));
    }

    public static void putSkinRecord(SkinRecord record) {
        if (record != null && !record.playerName.isEmpty()) {
            skinRegistry.put(record.playerName.toLowerCase(Locale.ROOT), record);
        }
    }

    public static void createCache() {
        ClientDataController.Instance();
        loaded = true;
    }

    public static void updateSkinRecord(String playerName, String url, int modelType, byte headwear) {
        if (playerName == null || playerName.isEmpty())
            return;
        skinRegistry.put(playerName.toLowerCase(Locale.ROOT), new SkinRecord(playerName, url, modelType, headwear));
    }

    public static void clearAllCache() {
        ClientDataController.ClearInstance();
        ClientCacheController.imageDataCache.clear();
        skinRegistry.clear();
        loaded = false;
    }

    public static void clearDataCache() {
        ClientDataController.ClearInstance();
        ClientCacheController.imageDataCache.clear();
       }

    public static void clearSkinData() {
        ClientCacheController.imageDataCache.clear();
    }
}
