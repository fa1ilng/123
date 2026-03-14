package nexis.lol.ui.screen.clickgui.components.implement.other;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import nexis.lol.functions.impl.render.Hud;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.utils.render.shape.ShapeProperties;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.ui.screen.clickgui.components.implement.window.implement.settings.color.ColorWindow;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.Direction;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;

public class ColorPickerComponent extends AbstractComponent {
    private boolean expanded = false;

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrix = context.getMatrices();

        rectangle.render(ShapeProperties.create(matrix, x, y, 30, 30)
                .round(4).thickness(2).outlineColor(ColorUtil.getOutline()).color(ColorUtil.getGuiRectColor(1)).build());

        rectangle.render(ShapeProperties.create(matrix, x + 5, y + 5, 20, 20)
                .round(2).color(ColorUtil.getClientColor()).build());

        Fonts.getSize(10).drawString(matrix, "Color", x + 35, y + 11, 0xFFD4D6E1);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (MathUtil.isHovered(mouseX, mouseY, x, y, 30, 30) && button == 0) {
            ColorWindow colorWindow = new ColorWindow(Hud.getInstance().colorSetting);
            colorWindow.position(x - 120, y - 205).size(150, 200);
            windowManager.add(colorWindow);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
