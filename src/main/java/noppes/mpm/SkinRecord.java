package noppes.mpm;

import net.minecraft.nbt.NBTTagCompound;

public class SkinRecord {
    public String playerName = "";
    public String url = "";
    public int modelType;
    public byte headwear = 2;

    public SkinRecord() {
    }

    public SkinRecord(String playerName, String url, int modelType, byte headwear) {
        this.playerName = playerName == null ? "" : playerName;
        this.url = url == null ? "" : url;
        this.modelType = modelType;
        this.headwear = headwear;
    }

    public void writeToNBT(NBTTagCompound compound) {
        compound.setString("PlayerName", playerName);
        compound.setString("CustomSkinUrl", url);
        compound.setInteger("ModelType", modelType);
        compound.setByte("Headwear", headwear);
    }

    public void readFromNBT(NBTTagCompound compound) {
        playerName = compound.getString("PlayerName");
        url = compound.getString("CustomSkinUrl");
        modelType = compound.getInteger("ModelType");
        headwear = compound.hasKey("Headwear") ? compound.getByte("Headwear") : (byte) 2;
    }
}