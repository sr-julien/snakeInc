package org.snakeinc.snake.model.spawner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.snakeinc.snake.model.GameContext;
import org.snakeinc.snake.model.entity.Wall;
import org.snakeinc.snake.model.grid.Direction;
import org.snakeinc.snake.model.grid.Position;

/**
 * Keeps {@code count} walls on the board, each one a straight line of {@code length} tiles
 * going from its start tile towards {@code direction}.
 */
public record WallSpawner(int count, int length, Direction direction) implements Spawner {

    /** Tries per wall before giving up when no straight line of free tiles is found. */
    private static final int MAX_ATTEMPTS = 50;

    public WallSpawner {
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("length must be > 0");
        }
        Objects.requireNonNull(direction, "direction");
    }

    /** Walls going to the right. */
    public WallSpawner(int count, int length) {
        this(count, length, Direction.RIGHT);
    }

    /** Single-tile walls. */
    public WallSpawner(int count) {
        this(count, 1);
    }

    @Override
    public void spawn(GameContext context) {
        int missing = count - context.board().count(Wall.class) / length;
        for (int i = 0; i < missing; i++) {
            Optional<List<Position>> wall = findWall(context);
            if (wall.isEmpty()) {
                return;
            }
            wall.get().forEach(tile -> context.board().add(new Wall(tile)));
        }
    }

    private Optional<List<Position>> findWall(GameContext context) {
        Set<Position> free = new HashSet<>(context.freeTiles());
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Optional<Position> start = context.randomFreeTile();
            if (start.isEmpty()) {
                return Optional.empty();
            }
            List<Position> tiles = new ArrayList<>(length);
            Position tile = start.get();
            for (int j = 0; j < length && free.contains(tile); j++) {
                tiles.add(tile);
                tile = tile.next(direction);
            }
            if (tiles.size() == length) {
                return Optional.of(tiles);
            }
        }
        return Optional.empty();
    }
}
