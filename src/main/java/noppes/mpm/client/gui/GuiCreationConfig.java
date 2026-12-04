package noppes.mpm.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.EntityPlayer;
import noppes.mpm.ModelData;
import noppes.mpm.client.controller.ClientCacheController;
import noppes.mpm.client.controller.ClientDataController;
import noppes.mpm.client.gui.util.GuiNpcButton;
import noppes.mpm.client.gui.util.GuiNpcLabel;
import noppes.mpm.client.gui.util.GuiNpcTextField;
import noppes.mpm.client.gui.util.ITextfieldListener;

public class GuiCreationConfig extends GuiCreationScreenInterface implements ITextfieldListener{
	
	public GuiCreationConfig(){
		hasSaving = false;
		xOffset = 150;
		active = 0;
	}

    @Override
    public void initGui() {
    	super.initGui();
		int y = guiTop + 50;
		addTextField(new GuiNpcTextField(52, this, guiLeft + 80, y, 200, 20, playerdata.url));
		addLabel(new GuiNpcLabel(52, "config.skinurl", guiLeft, y + 5, 0xFFFFFF));
		addTextField(new GuiNpcTextField(53, this, guiLeft + 80, y += 28, 200, 20, playerdata.cloakUrl));
		addLabel(new GuiNpcLabel(53, "config.capeurl", guiLeft, y + 5, 0xFFFFFF));
		addButton(new GuiNpcButton(46, guiLeft, y + 32, 100, 20, "config.reloadskins"));
	}

    @Override
	protected void actionPerformed(GuiButton btn) {
		super.actionPerformed(btn);
		if (btn.id != 46 || mc.theWorld == null)
			return;
		save(); // Применит текст из Skin Url, даже если курсор всё ещё в поле ввода
		for (Object object : mc.theWorld.playerEntities) {
			if (object instanceof EntityPlayer) {
				EntityPlayer p = (EntityPlayer) object;
				ModelData data = ClientDataController.Instance().getPlayerData(p);
				data.resourceInit = false;
				data.resourceLoaded = false;
				ClientCacheController.updateSkinRecord(p.getCommandSenderName(), data.url, data.modelType, data.headwear);
			}
		}
		ClientCacheController.clearSkinData();
	}
    

	@Override
	public void unFocused(GuiNpcTextField guiNpcTextField) {
		if(guiNpcTextField.id == 52){
			playerdata.url = guiNpcTextField.getText().trim();
			playerdata.resourceInit = false;
			playerdata.resourceLoaded = false;
		} else if (guiNpcTextField.id == 53) {
			playerdata.cloakUrl = guiNpcTextField.getText().trim();
			playerdata.cloak = (byte) (playerdata.cloakUrl.isEmpty() ? 0 : 1);
		}
	}
}
