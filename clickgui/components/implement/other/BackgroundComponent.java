package nexis.lol.ui.screen.clickgui.components.implement.other;

import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import nexis.lol.ui.screen.clickgui.MenuScreen;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.utils.render.shape.ShapeProperties;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;

@Setter
@Accessors(chain = true)
public class BackgroundComponent extends AbstractComponent {
    private final Animation scaleAnimation = new DecelerateAnimation().setMs(300).setValue(1);

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrix = context.getMatrices();

        rectangle.render(ShapeProperties.create(matrix, x, y, width, height).round(6).softness(1).thickness(2).quality(50)
                .outlineColor(ColorUtil.getOutline()).color(ColorUtil.getMainGuiColor()).build());
        
        rectangle.render(ShapeProperties.create(matrix, x, y, width, 2)
                .round(6).color(ColorUtil.getClientColor()).build());

        rectangle.render(ShapeProperties.create(context.getMatrices(), x + 85, y, 0.5F, height)
                .color(ColorUtil.getOutline(0.5F, 1)).build());
        rectangle.render(ShapeProperties.create(context.getMatrices(), x + 85.5F, y + 28, width - 85.5F, 0.5F)
                .color(ColorUtil.getOutline(0.5F, 1)).build());

        String categoryName = MenuScreen.INSTANCE.getCategory().getReadableName();
        Fonts.getSize(16).drawString(matrix, categoryName, x + 95, y + 13, 0xFFD4D6E1);
    }
    
    @Override
    public void tick() {
        super.tick();
    }
}