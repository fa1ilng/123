package nexis.lol.ui.screen.clickgui.components.implement.window.implement.settings;

import lombok.RequiredArgsConstructor;
import nexis.lol.functions.api.setting.implement.CheckBoxSetting;
import nexis.lol.ui.screen.clickgui.components.implement.window.implement.AbstractBindWindow;

@RequiredArgsConstructor
public class BindCheckboxWindow extends AbstractBindWindow {
    private final CheckBoxSetting setting;

    @Override
    protected int getKey() {
        return setting.getKey();
    }

    @Override
    protected void setKey(int key) {
        setting.setKey(key);
    }

    @Override
    protected int getType() {
        return setting.getType();
    }

    @Override
    protected void setType(int type) {
        setting.setType(type);
    }
}