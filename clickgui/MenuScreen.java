package nexis.lol.ui.screen.clickgui;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import nexis.lol.functions.api.Category;
import nexis.lol.ui.screen.clickgui.components.ParticleManager;
import nexis.lol.ui.screen.clickgui.components.implement.module.ModuleComponent;
import nexis.lol.ui.screen.clickgui.components.implement.other.BackgroundComponent;
import nexis.lol.ui.screen.clickgui.components.implement.other.CategoryContainerComponent;
import nexis.lol.ui.screen.clickgui.components.implement.other.ColorPickerComponent;
import nexis.lol.ui.screen.clickgui.components.implement.other.SearchComponent;
import nexis.lol.ui.screen.clickgui.components.implement.other.UserComponent;

import nexis.lol.utils.client.common.util.math.MathUtil;
import nexis.lol.utils.math.animations.Animation;
import nexis.lol.utils.math.animations.Direction;
import nexis.lol.utils.math.animations.implement.DecelerateAnimation;
import nexis.lol.utils.render.shape.ShapeProperties;
import nexis.lol.utils.sound.SoundManager;
import nexis.lol.utils.client.common.QuickImports;
import nexis.lol.ui.screen.clickgui.components.AbstractComponent;
import nexis.lol.ui.screen.clickgui.components.implement.settings.TextComponent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static nexis.lol.utils.math.animations.Direction.BACKWARDS;
import static nexis.lol.utils.math.animations.Direction.FORWARDS;


@Setter
@Getter
public class MenuScreen extends Screen implements QuickImports {
    public static MenuScreen INSTANCE = new MenuScreen();
    private final List<AbstractComponent> components = new ArrayList<>();
    private final BackgroundComponent backgroundComponent = new BackgroundComponent();
    // private final UserComponent userComponent = new UserComponent(); // Убран отсюда
    private final ParticleManager particleManager = new ParticleManager();
    private final CategoryContainerComponent categoryContainerComponent = new CategoryContainerComponent();
    private final ColorPickerComponent colorPickerComponent = new ColorPickerComponent();
    private final SearchComponent searchComponent = new SearchComponent();
    public final Animation animation = new DecelerateAnimation().setMs(200).setValue(1);
    public Category category = Category.COMBAT;
    public int x, y, width, height;

    public void initialize() {
        animation.setDirection(FORWARDS);
        categoryContainerComponent.initializeCategoryComponents();
        // userComponent теперь является частью CategoryContainerComponent
        components.addAll(Arrays.asList(backgroundComponent, categoryContainerComponent, colorPickerComponent, searchComponent));
    }

    public MenuScreen() {
        super(Text.of("MenuScreen"));
        initialize();
    }

    @Override
    public void tick() {
        close();
        components.forEach(AbstractComponent::tick);
        // particleManager.update(); // Обновляем частицы
        super.tick();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        x = window.getScaledWidth() / 2 - 318;
        y = window.getScaledHeight() / 2 - 160;
        width = 636;
        height = 320;

        categoryContainerComponent.position(x, y);
        categoryContainerComponent.setSearchQuery(searchComponent.getText());
        colorPickerComponent.position(window.getScaledWidth() - 35, window.getScaledHeight() - 35);
        searchComponent.position(x + width / 2 - 40, window.getScaledHeight() - 50);

        MathUtil.scale(context.getMatrices(), x + (float) width / 2, y + (float) height / 2, getScaleAnimation(), () -> {
            components.forEach(component -> component.render(context, mouseX, mouseY, delta));
            windowManager.render(context, mouseX, mouseY, delta);
        });
        super.render(context, mouseX, mouseY, delta);
    }

    public void openGui() {
        animation.setDirection(FORWARDS);
        mc.setScreen(this);
        SoundManager.playSound(SoundManager.OPEN_GUI);
    }

    public float getScaleAnimation() {
        return animation.getOutput().floatValue();
    }
    
    public String getSearchQuery() {
        return searchComponent.getText();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double[] p = unscale(mouseX, mouseY);
        if (windowManager.mouseClicked(p[0], p[1], button)) return true;
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.mouseClicked(p[0], p[1], button);
        }
        return handled || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        double[] p = unscale(mouseX, mouseY);
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.mouseReleased(p[0], p[1], button);
        }
        handled |= windowManager.mouseReleased(p[0], p[1], button);
        return handled || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        double[] p = unscale(mouseX, mouseY);
        if (windowManager.mouseDragged(p[0], p[1], button, deltaX, deltaY)) return true;
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.mouseDragged(p[0], p[1], button, deltaX, deltaY);
        }
        return handled || super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        double[] p = unscale(mouseX, mouseY);
        if (windowManager.mouseScrolled(p[0], p[1], vertical)) return true;
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.mouseScrolled(p[0], p[1], vertical);
        }
        return handled || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && shouldCloseOnEsc()) {
            SoundManager.playSound(SoundManager.CLOSE_GUI);
            animation.setDirection(BACKWARDS);
            return true;
        }

        if (windowManager.keyPressed(keyCode, scanCode, modifiers)) return true;
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.keyPressed(keyCode, scanCode, modifiers);
        }
        return handled || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (windowManager.charTyped(chr, modifiers)) return true;
        boolean handled = false;
        for (AbstractComponent component : components) {
            handled |= component.charTyped(chr, modifiers);
        }
        return handled || super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (animation.isFinished(BACKWARDS)) {
            TextComponent.typing = false;
            super.close();
        }
    }

    private double[] unscale(double mx, double my) {
        float s = getScaleAnimation();
        if (s == 0) s = 1f;
        float cx = x + (float) width / 2f;
        float cy = y + (float) height / 2f;
        double ux = (mx - cx) / s + cx;
        double uy = (my - cy) / s + cy;
        return new double[]{ux, uy};
    }
}