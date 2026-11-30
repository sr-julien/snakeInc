package org.snakeinc.snake.model.spawner;

import java.util.List;
import java.util.Objects;
import org.snakeinc.snake.model.GameContext;

/**
 * Runs a group of spawners, one after the other, in the order given.
 */
public record GroupSpawner(List<Spawner> spawners) implements Spawner {

    public GroupSpawner {
        Objects.requireNonNull(spawners, "spawners");
        spawners = List.copyOf(spawners);
    }

    public GroupSpawner(Spawner... spawners) {
        this(List.of(spawners));
    }

    @Override
    public void spawn(GameContext context) {
        for (Spawner spawner : spawners) {
            spawner.spawn(context);
        }
    }
}
