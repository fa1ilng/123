package nexis.lol.ui.screen.clickgui.components.implement.module;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import nexis.lol.functions.api.Function;
import nexis.lol.functions.api.setting.SettingComponentAdder;
import nexis.lol.utils.render.font.Fonts;
import nexis.lol.utils.render.shape.ShapeProperties;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.ui.screen.clickgui.components.implement.settings.AbstractSettingComponent;
import nexis.lol.ui.screen.clickgui.components.implement.window.implement.module.ModuleBindWindow;
import nexis.lol.utils.client.common.util.other.StringUtil;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.Direction;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import static nexis.lol.utils.render.font.Fonts.Type.BOLD;

@Getter
public class ModuleComponent extends AbstractComponent {
    private final List<AbstractSettingComponent> components = new ArrayList<>();

    private final Function module;
    private boolean expanded;
    private final Animation hoverAnimation = new DecelerateAnimation().setMs(200).setValue(0);
    private final Animation toggleAnimation = new DecelerateAnimation().setMs(250).setValue(0);
    private final Animation expandAnimation = new DecelerateAnimation().setMs(300).setValue(0);

    private void initialize() {
        new SettingComponentAdder().addSettingComponent(
                module.settings(),
                components
        );
    }

    public ModuleComponent(Function module) {
        this.module = module;
        initialize();
    }


    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean isHovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, 16);
        hoverAnimation.setDirection(isHovered ? Direction.FORWARDS : Direction.BACKWARDS);
        toggleAnimation.setDirection(module.isState() ? Direction.FORWARDS : Direction.BACKWARDS);
        expandAnimation.setDirection(expanded ? Direction.FORWARDS : Direction.BACKWARDS);
        
        float hoverValue = hoverAnimation.getOutput().floatValue();
        float toggleValue = toggleAnimation.getOutput().floatValue();
        
        rectangle.render(ShapeProperties.create(context.getMatrices(), x, y, width, 16)
                .round(2).color(ColorUtil.getGuiRectColor2(1)).build());

        if (hoverValue > 0.01f) {
            rectangle.render(ShapeProperties.create(context.getMatrices(), x, y, width, 16)
                    .round(2).color(ColorUtil.rgba(255, 255, 255, (int)(10 * hoverValue))).build());
        }
        
        int outlineColor = ColorUtil.interpolate(
            ColorUtil.getOutline(),
            ColorUtil.getClientColor(),
            toggleValue * 0.8f
        );
        
        rectangle.render(ShapeProperties.create(context.getMatrices(), x, y, width, height = getComponentHeight())
                .round(3).thickness(1.8F).outlineColor(outlineColor).color(0x00000000).build());

        if (module.isState()) {
            rectangle.render(ShapeProperties.create(context.getMatrices(), x + 1, y + 3, 2.5f, 10)
                    .round(1.25f).color(ColorUtil.getClientColor()).build());
        }

        String name = module.getVisibleName();
        float textWidth = Fonts.getSize(15, BOLD).getStringWidth(name);
        int textX = (int) (x + (width - textWidth) / 2f);
        int textY = (int) (y + 6);
        
        int nameColor = module.isState() ? ColorUtil.getClientColor() : 0xFFD4D6E1;
        Fonts.getSize(15, BOLD).drawString(context.getMatrices(), name, textX, textY, nameColor);
        
        if (module.getKey() != -1) {
            String bindName = StringUtil.getBindName(module.getKey());
            Fonts.getSize(10).drawString(context.getMatrices(), bindName, x + width - Fonts.getSize(10).getStringWidth(bindName) - 4, y + 6, 0xFF8187FF);
        }

        if (expanded) {
            float offsetY = y + 18;
            for (AbstractSettingComponent component : components) {
                Supplier<Boolean> visible = component.getSetting().getVisible();
                if (visible != null && !visible.get()) continue;

                component.x = x;
                component.width = width;
                component.y = offsetY;
                component.render(context, mouseX, mouseY, delta);
                offsetY += component.height + 2;
            }
        }
    }


    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (MathUtil.isHovered(mouseX, mouseY, x, y, width, 16)) {
            if (button == 0) {
                module.switchState();
            } else if (button == 1) {
                expanded = !expanded;
            } else if (button == 2) {
                // Колесико мыши - открыть окно биндинга
                ModuleBindWindow bindWindow = new ModuleBindWindow(module);
                bindWindow.position(x + width / 2 - 75, y + 20).size(150, 60);
                windowManager.add(bindWindow);
            }
            return true;
        }

        if (expanded) {
            layoutSettings();
            for (AbstractSettingComponent abstractComponent : components) {
                abstractComponent.mouseClicked(mouseX, mouseY, button);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isHover(double mouseX, double mouseY) {
        if (MathUtil.isHovered(mouseX, mouseY, x, y, width, 16)) return true;
        if (expanded) {
            for (AbstractSettingComponent abstractComponent : components) {
                if (abstractComponent.isHover(mouseX, mouseY)) return true;
            }
        }
        return false;
    }


    @Override
    public void tick() {
        components.forEach(AbstractComponent::tick);
        super.tick();
    }


    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expanded) {
            layoutSettings();
            components.forEach(abstractComponent -> abstractComponent.mouseDragged(mouseX, mouseY, button, deltaX, deltaY));
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            layoutSettings();
            components.forEach(abstractComponent -> abstractComponent.mouseReleased(mouseX, mouseY, button));
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (expanded) {
            layoutSettings();
            components.forEach(abstractComponent -> abstractComponent.mouseScrolled(mouseX, mouseY, amount));
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (expanded) layoutSettings();
        components.forEach(abstractComponent -> abstractComponent.keyPressed(keyCode, scanCode, modifiers));
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (expanded) {
            layoutSettings();
            components.forEach(abstractComponent -> abstractComponent.charTyped(chr, modifiers));
        }
        return super.charTyped(chr, modifiers);
    }

    public int getComponentHeight() {
        if (!expanded) return 16;
        float offsetY = 16;
        for (AbstractSettingComponent component : components) {
            Supplier<Boolean> visible = component.getSetting().getVisible();
            if (visible != null && !visible.get()) continue;
            int h = component.height > 0 ? (int) component.height : getDefaultSettingHeight(component);
            offsetY += h + 2;
        }
        return (int) offsetY;
    }

    private void layoutSettings() {
        float offsetY = y + 18;
        for (AbstractSettingComponent component : components) {
            Supplier<Boolean> visible = component.getSetting().getVisible();
            if (visible != null && !visible.get()) continue;
            component.x = x;
            component.width = width;
            component.y = offsetY;
            int h = component.height > 0 ? (int) component.height : getDefaultSettingHeight(component);
            offsetY += h + 2;
        }
    }

    private int getDefaultSettingHeight(AbstractSettingComponent component) {
        if (component instanceof nexis.lol.ui.screen.clickgui.components.implement.settings.ValueComponent) return 28;
        return 20;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ModuleComponent that = (ModuleComponent) o;
        return module.equals(that.module);
    }


    @Override
    public int hashCode() {
        return Objects.hash(module);
    }
}