package noppes.mpm.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import noppes.mpm.ModelData;
import noppes.mpm.client.Client;
import noppes.mpm.client.controller.ClientDataController;
import noppes.mpm.client.gui.util.*;
import noppes.mpm.constants.EnumPacketServer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;


public class GuiCreationScreenInterface extends GuiNPCInterface implements ISubGuiListener, ISliderListener {
	private boolean saving = false;
	protected boolean hasSaving = true;
	public int active = -1;

	public EntityPlayer player;
	public int xOffset = 0;
	public ModelData playerdata;

	private GuiNpcButton zoom, unzoom;
	private static float zoomed = 90;

	public static GuiCreationScreenInterface Gui;
	
	protected NBTTagCompound original = new NBTTagCompound();
	
	private static float rotation = 0.5f;
	
	public GuiCreationScreenInterface(){
		player = Minecraft.getMinecraft().thePlayer;
		playerdata = ClientDataController.Instance().getPlayerData(player);
		original = playerdata.getNBT();
		xSize = 400;
		ySize = 240;
		xOffset = 140;
		this.closeOnEsc = true;
	}

    @Override
    public void initGui() {
    	super.initGui();
    	Keyboard.enableRepeatEvents(true);
		guiTop += 2;

		addButton(new GuiNpcButton(0, guiLeft, guiTop, 60, 20, "gui.config"));
		addButton(new GuiNpcButton(250, guiLeft + 124, guiTop, 70, 20, new String[]{"Steve", "Steve64", "Alex"}, playerdata.modelType));
		addButton(new GuiNpcButton(251, guiLeft + 124, guiTop + 23, 70, 20, "gui.limbs"));
		if(active != -1){
			getButton(active).enabled = false;
		}
		addButton(unzoom = new GuiNpcButton(666, guiLeft + xSize - 79, guiTop, 20, 20, "-"));
		addButton(zoom = new GuiNpcButton(667, guiLeft + xSize - 57 , guiTop, 20, 20, "+"));
    	addButton(new GuiNpcButton(66, guiLeft + xSize - 20, guiTop, 20, 20, "X"));
		addSlider(new GuiNpcSlider(this, 500, guiLeft + xOffset + 142, guiTop + 210, 120, 20, rotation));
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
    	super.actionPerformed(btn);
    	if(btn.id == 0){
    		openGui(new GuiCreationConfig());
    	}
		if(btn.id == 250){
			playerdata.modelType = (playerdata.modelType + 1) % 3;
			playerdata.resourceInit = false;
			playerdata.resourceLoaded = false;
			this.initGui();
		}
		if(btn.id == 251){
			openGui(new GuiCreationLimbs());
		}
    	if(btn.id == 66){
    		close();
    	}
    }
    
    @Override
    public void mouseClicked(int i, int j, int k) {
    	if(!saving)
    		super.mouseClicked(i, j, k);
    }
    
	@Override
	public void drawScreen(int x, int y, float f){
		super.drawScreen(x, y, f);

		if(Mouse.isButtonDown(0)){
			if(zoom.mousePressed(mc, x, y) && zoomed < 150)
				zoomed++;
			else if(unzoom.mousePressed(mc, x, y) && zoomed > 50)
				zoomed--;
		}
		float zoom = 1 * (zoomed / 100);
		drawNpc(this.player, xOffset + 200, 80, zoom, (int)(rotation * 360 - 180));
	}

	@Override
    public void onGuiClosed(){
        Keyboard.enableRepeatEvents(false);
    }
	@Override
	public void save(){
		GuiNpcTextField.unfocus();
		NBTTagCompound newCompound = playerdata.getNBT();
		if(!original.equals(newCompound)){
			ClientDataController.Instance().getPlayerData(player).setNBT(newCompound);
			noppes.mpm.client.controller.ClientCacheController.putSkinRecord(
					new noppes.mpm.SkinRecord(player.getCommandSenderName(), playerdata.url, playerdata.modelType, playerdata.headwear)
			);
			Client.sendData(EnumPacketServer.UPDATE_PLAYER_DATA, newCompound);
			original = newCompound;
		}
	}
    
    public void openGui(GuiScreen gui){
    	save();
    	mc.displayGuiScreen(gui);
    	if(gui instanceof GuiCreationScreenInterface)
    		Gui = (GuiCreationScreenInterface) gui;
    }
    
	public void subGuiClosed(SubGuiInterface subgui){
		initGui();
	}


	@Override
	public void mouseDragged(GuiNpcSlider slider) {
		if(slider.id == 500){
			rotation = slider.sliderValue;
			slider.setString("" + (int)(rotation * 360));
		}
	}

	@Override
	public void mousePressed(GuiNpcSlider slider) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseReleased(GuiNpcSlider slider) {
		// TODO Auto-generated method stub
		
	}
}
