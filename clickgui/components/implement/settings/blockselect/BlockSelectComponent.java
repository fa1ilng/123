package nexis.lol.ui.screen.clickgui.components.implement.settings.blockselect;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import nexis.lol.functions.api.setting.implement.BlockSelectSetting;
import nexis.lol.ui.screen.clickgui.components.implement.settings.AbstractSettingComponent;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.utils.client.common.util.render.ScissorManager;
import nexis.lol.core.NexisKernel;
import org.joml.Matrix4f;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.Direction;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;
import nexis.lol.utils.render.font.FontRenderer;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.utils.render.shape.ShapeProperties;

import java.util.ArrayList;
import java.util.List;

import static nexis.lol.utils.render.font.Fonts.Type.BOLD;

public class BlockSelectComponent extends AbstractSettingComponent {
    private final List<BlockSelectButton> blockButtons = new ArrayList<>();
    private final BlockSelectSetting setting;
    private boolean open;
    private float scroll = 0;
    private float maxScroll = 0;

    private float dropdownListX;
    private float dropDownListY;
    private float dropDownListWidth;
    private float dropDownListHeight;

    private final Animation alphaAnimation = new DecelerateAnimation().setMs(300).setValue(1);

    public BlockSelectComponent(BlockSelectSetting setting) {
        super(setting);
        this.setting = setting;
        alphaAnimation.setDirection(Direction.BACKWARDS);

        // Add all blocks from registry
        for (Block block : Registries.BLOCK) {
            if (block != Blocks.AIR && block != Blocks.CAVE_AIR && block != Blocks.VOID_AIR) {
                blockButtons.add(new BlockSelectButton(setting, block));
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MatrixStack matrices = context.getMatrices();

        float innerX = x + 3;
        float innerW = width - 6;

        this.dropdownListX = innerX;
        this.dropDownListY = y + 10 + 14 + 2;
        this.dropDownListWidth = innerW;
        this.dropDownListHeight = Math.min(200, blockButtons.size() * 12);

        height = 28 + (open ? (int) dropDownListHeight + 2 : 0);

        alphaAnimation.setDirection(open ? Direction.FORWARDS : Direction.BACKWARDS);

        renderSelected(matrices, innerX, innerW);
        if (!alphaAnimation.isFinished(Direction.BACKWARDS)) {
            renderSelectList(context, mouseX, mouseY, delta);
        }

        Fonts.getSize(14, BOLD).drawString(matrices, setting.getName(), (int) (x + 4), (int) (y + 3), 0xFFD4D6E1);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 || button == 1) {
            if (MathUtil.isHovered(mouseX, mouseY, dropdownListX, y + 10, dropDownListWidth, 14)) {
                open = !open;
            } else if (open && !isHoveredList(mouseX, mouseY)) {
                open = false;
            }

            if (open) {
                for (BlockSelectButton blockButton : blockButtons) {
                    blockButton.mouseClicked(mouseX, mouseY, button);
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (open && isHoveredList(mouseX, mouseY)) {
            scroll = (float) Math.max(0, Math.min(maxScroll, scroll - amount * 10));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean isHover(double mouseX, double mouseY) {
        return open && isHoveredList(mouseX, mouseY);
    }

    private void renderSelected(MatrixStack matrix, float innerX, float innerW) {
        rectangle.render(ShapeProperties.create(matrix, innerX, y + 10, innerW, 14)
                .round(2).thickness(2).outlineColor(ColorUtil.getOutline()).color(ColorUtil.getGuiRectColor(1)).build());

        int selectedCount = setting.getBlocks().size();
        String selectedName = selectedCount > 0 ? selectedCount + " blocks selected" : "Click to select blocks";
        Fonts.getSize(12, BOLD).drawString(matrix, selectedName, (int) (innerX + 3), (int) (y + 17 - 1), ColorUtil.getText());
    }

    private void renderSelectList(DrawContext context, int mouseX, int mouseY, float delta) {
        float opacity = alphaAnimation.getOutput().floatValue();

        rectangle.render(ShapeProperties.create(context.getMatrices(), dropdownListX, dropDownListY, dropDownListWidth, dropDownListHeight)
                .round(4).thickness(2).outlineColor(ColorUtil.getOutline(opacity, 1)).color(ColorUtil.getGuiRectColor(opacity)).build());

        Matrix4f positionMatrix = context.getMatrices().peek().getPositionMatrix();
        ScissorManager scissorManager = NexisKernel.getInstance().getScissorManager();
        scissorManager.push(positionMatrix, dropdownListX, dropDownListY, dropDownListWidth, dropDownListHeight);

        float offset = dropDownListY - scroll;
        maxScroll = Math.max(0, blockButtons.size() * 12 - dropDownListHeight);

        for (BlockSelectButton button : blockButtons) {
            button.x = dropdownListX;
            button.y = offset;
            button.width = dropDownListWidth;
            button.height = 12;
            button.setAlpha(opacity);

            if (offset + 12 >= dropDownListY && offset <= dropDownListY + dropDownListHeight) {
                button.render(context, mouseX, mouseY, delta);
            }
            offset += 12;
        }

        scissorManager.pop();
    }

    private boolean isHoveredList(double mouseX, double mouseY) {
        return MathUtil.isHovered(mouseX, mouseY, dropdownListX, dropDownListY - 16, dropDownListWidth, dropDownListHeight + 16);
    }
}
