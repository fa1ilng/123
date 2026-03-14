package nexis.lol.ui.screen.clickgui.components;// Particle.java

// ParticleManager.java
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ParticleManager {
    private final List<Particle> activeParticles = new ArrayList<>();
    private final Random random = new Random();

    public void addParticles(double startX, double startY, int count, int baseColor) {
        for (int i = 0; i < count; i++) {
            double motionX = (random.nextDouble() - 0.5) * 4; // От -2 до 2
            double motionY = (random.nextDouble() - 0.5) * 4 - 2; // От -4 до 0 (немного вверх)
            float size = 0.0f + random.nextFloat() * 3.0f; // От 2 до 5
            int lifeTime = 20 + random.nextInt(40); // От 20 до 60 тиков

            activeParticles.add(new Particle(startX, startY, motionX, motionY, baseColor, size, lifeTime));
        }
    }

    public void update() {
        Iterator<Particle> iterator = activeParticles.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.update();
            if (particle.isDead()) {
                iterator.remove();
            }
        }
    }

    public void render(DrawContext context) {
        for (Particle particle : activeParticles) {
            particle.render(context);
        }
    }
}