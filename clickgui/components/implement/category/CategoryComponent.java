package nexis.lol.ui.screen.clickgui.components.implement.category;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import nexis.lol.functions.api.Category;
import nexis.lol.functions.api.Function;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.Direction;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.utils.render.shape.ShapeProperties;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.utils.client.common.util.render.ScissorManager;
import nexis.lol.core.NexisKernel;
import nexis.lol.ui.screen.clickgui.MenuScreen;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.ui.screen.clickgui.components.implement.module.ModuleComponent;

import java.util.ArrayList;
import java.util.List;

public class CategoryComponent extends AbstractComponent {
    private final List<ModuleComponent> moduleComponents = new ArrayList<>();
    private final Category category;
    private String searchQuery = "";

    private final Animation alphaAnimation = new DecelerateAnimation().setMs(300).setValue(1);
    private final Animation hoverAnimation = new DecelerateAnimation().setMs(200).setValue(0);
    
    public void setSearchQuery(String query) {
        this.searchQuery = query != null ? query.toLowerCase() : "";
    }

    private void initialize() {
        List<Function> modules = NexisKernel.getInstance()
                .getFunctionManager()
                .modules();

        for (Function module : modules) {
            if (module.getCategory() == category) {
                moduleComponents.add(new ModuleComponent(module));
            }
        }
    }

    public CategoryComponent(Category category) {
        this.category = category;
        initialize();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Matrix4f positionMatrix = context.getMatrices().peek().getPositionMatrix();
        ScissorManager scissorManager = NexisKernel.getInstance().getScissorManager();

        int contentHeight = 0;
        for (ModuleComponent component : moduleComponents) {
            if (shouldRenderComponent(component)) {
                int compHeight = component.getComponentHeight();
                contentHeight += compHeight + 2;
            }
        }
        height = 24 + Math.max(0, contentHeight);
        
        boolean isHeaderHovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, 20);
        hoverAnimation.setDirection(isHeaderHovered ? Direction.FORWARDS : Direction.BACKWARDS);
        float hoverValue = hoverAnimation.getOutput().floatValue();

        rectangle.render(ShapeProperties.create(context.getMatrices(), x, y, width, height - 3)
                .round(4).thickness(2).outlineColor(ColorUtil.getOutline()).color(ColorUtil.getGuiRectColor(1)).build());
        
        rectangle.render(ShapeProperties.create(context.getMatrices(), x, y, width, 2)
                .round(4).color(ColorUtil.getClientColor()).build());
        
        if (hoverValue > 0.01f) {
            rectangle.render(ShapeProperties.create(context.getMatrices(), x, y + 2, width, 20)
                    .round(4).color(ColorUtil.rgba(255, 255, 255, (int)(8 * hoverValue))).build());
        }

        String title = category.getReadableName();
        float titleWidth = Fonts.getSize(18, Fonts.Type.BOLD).getStringWidth(title);
        
        int titleColor = ColorUtil.getText();
        Fonts.getSize(18, Fonts.Type.BOLD).drawString(context.getMatrices(), title, (int) (x + (width - titleWidth) / 2f), (int) (y + 7), titleColor);

        float listX = x + 3;
        float listY = y + 20;
        float listW = width - 6;
        float listH = height - 24;

        scissorManager.push(positionMatrix, listX, listY, listW, listH);

        float offset = 0;
        for (ModuleComponent component : moduleComponents) {
            if (shouldRenderComponent(component)) {
                int compHeight = component.getComponentHeight();
                component.x = listX;
                component.y = listY + offset;
                component.width = (int) listW;
                component.render(context, mouseX, mouseY, delta);
                offset += compHeight + 2;
            }
        }

        scissorManager.pop();
        scroll = 0;
        smoothedScroll = 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float listX = x + 3;
        float listY = y + 20;
        float listW = width - 6;
        layoutModules(listX, listY, listW);
        moduleComponents.stream()
                .filter(this::shouldRenderComponent)
                .forEach(moduleComponent -> moduleComponent.mouseClicked(mouseX, mouseY, button));
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isHover(double mouseX, double mouseY) {
        return MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        layoutModules(x + 3, y + 20, width - 6);
        moduleComponents.stream()
                .filter(this::shouldRenderComponent)
                .forEach(moduleComponent -> moduleComponent.mouseReleased(mouseX, mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        float listX = x + 3;
        float listY = y + 20;
        float listW = width - 6;
        layoutModules(listX, listY, listW);
        moduleComponents.stream()
                .filter(this::shouldRenderComponent)
                .forEach(moduleComponent -> moduleComponent.mouseDragged(mouseX, mouseY, button, deltaX, deltaY));
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        layoutModules(x + 3, y + 20, width - 6);
        moduleComponents.stream()
                .filter(this::shouldRenderComponent)
                .forEach(moduleComponent -> moduleComponent.keyPressed(keyCode, scanCode, modifiers));
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        layoutModules(x + 3, y + 20, width - 6);
        moduleComponents.stream()
                .filter(this::shouldRenderComponent)
                .forEach(moduleComponent -> moduleComponent.charTyped(chr, modifiers));
        return super.charTyped(chr, modifiers);
    }

    private void layoutModules(float listX, float listY, float listW) {
        float offset = 0;
        for (ModuleComponent component : moduleComponents) {
            if (shouldRenderComponent(component)) {
                int compHeight = component.getComponentHeight();
                component.x = listX;
                component.y = listY + offset + (float) smoothedScroll;
                component.width = (int) listW;
                offset += compHeight + 2;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
    }
    
    private void drawCategoryTab(DrawContext context, MatrixStack matrix) {
    }

    private int[] calculateOffsets() { 
        return new int[]{0}; 
    }

    private boolean shouldRenderComponent(ModuleComponent component) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return true;
        }
        
        String moduleName = component.getModule().getName().toLowerCase();
        String visibleName = component.getModule().getVisibleName().toLowerCase();
        
        return moduleName.contains(searchQuery) || visibleName.contains(searchQuery);
    }
}