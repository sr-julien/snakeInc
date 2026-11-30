// Pour faire les levels.
package org.snakeinc.snake.model;

import org.snakeinc.snake.model.grid.Direction;
import org.snakeinc.snake.model.spawner.CrossWallSpawner;
import org.snakeinc.snake.model.spawner.GoldenAppleOnScore;
import org.snakeinc.snake.model.spawner.GroupSpawner;
import org.snakeinc.snake.model.spawner.KeepApples;
import org.snakeinc.snake.model.spawner.WallSpawner;

/**
 * Ready-made levels, each one a {@link GroupSpawner} to give to {@link Game}.
 */
public final class Levels {

    private Levels() {
    }

    public static GroupSpawner level1() {
        return new GroupSpawner(
                new KeepApples(1),
                new GoldenAppleOnScore(10),
                new WallSpawner(1));
    }

    public static GroupSpawner level2() {
        return new GroupSpawner(
            new KeepApples(1),
            new GoldenAppleOnScore(10),
            new WallSpawner(1, 5, Direction.RIGHT),
            new WallSpawner(5, 2, Direction.UP)
        );
    }

    public static GroupSpawner level3() {
        return new GroupSpawner(
            new KeepApples(1),
            new GoldenAppleOnScore(10),
            new WallSpawner(1, 5, Direction.RIGHT),
            new WallSpawner(5, 2, Direction.UP),
            new WallSpawner(5, 3, Direction.LEFT)
        );
    }

    public static GroupSpawner level4() {
        return new GroupSpawner(
            new KeepApples(1),
            new GoldenAppleOnScore(10),
            new WallSpawner(1, 5, Direction.RIGHT),
            new WallSpawner(5, 2, Direction.UP),
            new WallSpawner(5, 3, Direction.LEFT),
            new CrossWallSpawner(2)
        );
    }
}
