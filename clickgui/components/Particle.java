package nexis.lol.ui.screen.clickgui.components;

import net.minecraft.client.gui.DrawContext;
import nexis.lol.utils.client.common.util.color.ColorUtil;
import nexis.lol.utils.render.shape.ShapeProperties;

import java.awt.Color; // или nexis.lol.utils.client.common.util.color.ColorUtil
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static nexis.lol.utils.client.common.QuickImports.blur;
import static nexis.lol.utils.client.common.QuickImports.rectangle;

public class Particle {
    public double x, y;
    public double motionX, motionY;

    public int color;
    public float size;
    public int lifeTime;
    public float alpha;
    private final int initialLifeTime; // <--- НОВОЕ ПОЛЕ

    public Particle(double x, double y, double motionX, double motionY, int color, float size, int lifeTime) {
        this.x = x;
        this.y = y;
        this.motionX = motionX;
        this.motionY = motionY;
        this.color = color;
        this.size = size;
        this.lifeTime = lifeTime;
        this.initialLifeTime = lifeTime;
        this.alpha = 1.0f;
    }

    public void update() {
        x += motionX;
        y += motionY;

        // Применяем гравитацию (можно настроить)
        motionY += 0.05; // Слегка падают

        // Уменьшаем жизнь и прозрачность
        lifeTime--;
        alpha = (float) lifeTime / (float) initialLifeTime; // <--- ИСПОЛЬЗУЕМ initialLifeTime

        // Уменьшаем размер (опционально)
        size *= 0.98; // Постепенно уменьшаются
    }

    public void render(DrawContext context) {
        if (lifeTime > 0 && alpha > 0.01f) {
            // Отрисовка прямоугольника или круга
            // context.fill(x, y, x + size, y + size, ColorUtil.applyAlpha(color.getRGB(), alpha));
            // Или используйте ваш rectangle.render()
            // Пример:
            int argbColor = color;

            blur.render(ShapeProperties.create(context.getMatrices(), (int)x, (int)y, (int)(4), (int)(4)).round(2).softness(1).thickness(2).quality(50)
                    .outlineColor(ColorUtil.getOutline()).color(ColorUtil.getText(1F)).build());
        }
    }

    public boolean isDead() {
        return lifeTime <= 0 || alpha <= 0.01f || size <= 0.5f;
    }
}