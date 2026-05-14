package com.lesotho.pinball.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public final class ParticleSystem {
    private final List<Particle> particles = new ArrayList<>();

    public void burst(double x, double y, Color color, int count, double speed) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble(0, Math.PI * 2);
            double velocity = random.nextDouble(speed * 0.4, speed);
            particles.add(new Particle(x, y, Math.cos(angle) * velocity, Math.sin(angle) * velocity, random.nextDouble(2, 6), random.nextDouble(0.25, 0.65), color));
        }
    }

    public void update(double deltaSeconds) {
        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle particle = iterator.next();
            particle.life -= deltaSeconds;
            particle.x += particle.vx * deltaSeconds;
            particle.y += particle.vy * deltaSeconds;
            particle.vx *= 0.985;
            particle.vy = particle.vy * 0.985 + 12 * deltaSeconds;
            if (particle.life <= 0) {
                iterator.remove();
            }
        }
    }

    public void render(GraphicsContext graphics) {
        for (Particle particle : particles) {
            graphics.setFill(new Color(particle.color.getRed(), particle.color.getGreen(), particle.color.getBlue(), Math.max(0, particle.life)));
            graphics.fillOval(particle.x - particle.size / 2, particle.y - particle.size / 2, particle.size, particle.size);
        }
    }
}
