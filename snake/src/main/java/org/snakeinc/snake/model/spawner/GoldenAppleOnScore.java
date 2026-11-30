package org.snakeinc.snake.model.spawner;

import org.snakeinc.snake.model.GameContext;
import org.snakeinc.snake.model.entity.GoldenApple;

/**
 * Adds one golden apple each time the score reaches a new multiple of {@code step} (10, 20, 30... for step = 10).
 */
public final class GoldenAppleOnScore implements Spawner {

    private final int step;
    private int nextThreshold;

    public GoldenAppleOnScore(int step) {
        if (step <= 0) {
            throw new IllegalArgumentException("step must be > 0");
        }
        this.step = step;
        this.nextThreshold = step;
    }

    @Override
    public void spawn(GameContext context) {
        while (context.score() >= nextThreshold) {
            nextThreshold += step;
            context.randomFreeTile().ifPresent(tile -> context.board().add(new GoldenApple(tile)));
        }
    }
}
