package nexis.lol.ui.screen.clickgui.components.implement.settings.blockselect;

import net.minecraft.block.Block;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import nexis.lol.functions.api.setting.implement.BlockSelectSetting;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.utils.render.font.Fonts;

import static nexis.lol.utils.render.font.Fonts.Type.BOLD;

public class BlockSelectButton extends AbstractComponent {
    private final BlockSelectSetting setting;
    private final Block block;
    private float alpha = 1;

    public BlockSelectButton(BlockSelectSetting setting, Block block) {
        this.setting = setting;
        this.block = block;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();
        boolean hovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
        boolean selected = setting.contains(block);

        int textColor = selected ? ColorUtil.getClientColor() : ColorUtil.getText(alpha);
        if (hovered) {
            textColor = ColorUtil.multBright(textColor, 1.3f);
        }

        String blockName = getBlockName();
        Fonts.getSize(11, BOLD).drawString(matrices, blockName, (int) (x + 3), (int) (y + 3), textColor);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (MathUtil.isHovered(mouseX, mouseY, x, y, width, height)) {
            if (button == 0) {
                if (setting.contains(block)) {
                    setting.remove(block);
                } else {
                    setting.add(block);
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    private String getBlockName() {
        String id = Registries.BLOCK.getId(block).toString();
        return id.replace("minecraft:", "")
                .replace("_", " ")
                .substring(0, 1).toUpperCase() + 
                id.replace("minecraft:", "")
                .replace("_", " ")
                .substring(1);
    }
}
