package noppes.mpm;

import net.minecraft.nbt.NBTTagCompound;

public class ModelDataShared{
	public byte cloak = 0;
	public byte headwear = 2;
	public byte bodywear = 0;
	public byte armwear = 0;
	public byte legwear = 0;
	public byte solidArmwear = 0;
	public byte solidLegwear = 0;

	public NBTTagCompound getNBT() {
		NBTTagCompound compound = new NBTTagCompound();
		compound.setByte("Cloak", cloak);
		compound.setByte("Headwear", headwear);
		compound.setByte("Bodywear", bodywear);
		compound.setByte("Armwear", armwear);
		compound.setByte("Legwear", legwear);
		compound.setByte("SolidArmwear", solidArmwear);
		compound.setByte("SolidLegwear", solidLegwear);
		return compound;
	}

	public void setNBT(NBTTagCompound compound) {
		cloak = compound.getByte("Cloak");
		headwear = compound.hasKey("Headwear") ? compound.getByte("Headwear") : (byte) 2;
		bodywear = compound.getByte("Bodywear");
		armwear = compound.getByte("Armwear");
		legwear = compound.getByte("Legwear");
		solidArmwear = compound.getByte("SolidArmwear");
		solidLegwear = compound.getByte("SolidLegwear");
	}
}
