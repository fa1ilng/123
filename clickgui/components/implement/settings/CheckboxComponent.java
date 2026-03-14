package nexis.lol.ui.screen.clickgui.components.implement.settings;

import net.minecraft.client.gui.DrawContext;
import nexis.lol.functions.api.setting.implement.CheckBoxSetting;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.ui.screen.clickgui.components.implement.other.CheckComponent;

import static nexis.lol.utils.render.font.Fonts.Type.BOLD;

public class CheckboxComponent extends AbstractSettingComponent {
    private final CheckComponent checkComponent = new CheckComponent();
    private final CheckBoxSetting setting;

    public CheckboxComponent(CheckBoxSetting setting) {
        super(setting);
        this.setting = setting;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        height = 22;

        Fonts.getSize(14, BOLD).drawString(context.getMatrices(), setting.getName(), x + 9, y + 10, 0xFFD4D6E1);

        ((CheckComponent) checkComponent.position(x + width - 16, y + 7.5F))
                .setRunnable(() -> setting.setValue(!setting.isValue()))
                .setState(setting.isValue())
                .render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        checkComponent.mouseClicked(mouseX, mouseY, button);
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
