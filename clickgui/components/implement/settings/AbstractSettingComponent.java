package nexis.lol.ui.screen.clickgui.components.implement.settings;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import nexis.lol.functions.api.setting.Setting;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;

@Getter
@RequiredArgsConstructor
public abstract class AbstractSettingComponent extends AbstractComponent {
    private final Setting setting;
}
