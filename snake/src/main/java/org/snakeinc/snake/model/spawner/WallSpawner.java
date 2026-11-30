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
 * <p>
 * Only the walls placed by this spawner are counted, so several wall spawners can be combined.
 * The spawner remembers its walls: use a new instance for each game.
 */
public final class WallSpawner implements Spawner {

    /** Tries per wall before giving up when no straight line of free tiles is found. */
    private static final int MAX_ATTEMPTS = 50;

    private final int count;
    private final int length;
    private final Direction direction;
    private final List<List<Wall>> placedWalls = new ArrayList<>();

    public WallSpawner(int count, int length, Direction direction) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("length must be > 0");
        }
        this.count = count;
        this.length = length;
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    /** Walls going to the right. */
    public WallSpawner(int count, int length) {
        this(count, length, Direction.RIGHT);
    }

    /** Single-tile walls. */
    public WallSpawner(int count) {
        this(count, 1);
    }

    public int count() {
        return count;
    }

    public int length() {
        return length;
    }

    public Direction direction() {
        return direction;
    }

    @Override
    public void spawn(GameContext context) {
        // Forget walls that are no longer fully on the board.
        placedWalls.removeIf(wall -> !isOnBoard(wall, context));

        int missing = count - placedWalls.size();
        for (int i = 0; i < missing; i++) {
            Optional<List<Position>> tiles = findWall(context);
            if (tiles.isEmpty()) {
                return;
            }
            List<Wall> wall = tiles.get().stream().map(Wall::new).toList();
            wall.forEach(context.board()::add);
            placedWalls.add(wall);
        }
    }

    private static boolean isOnBoard(List<Wall> wall, GameContext context) {
        return wall.stream()
                .allMatch(tile -> context.board().entityAt(tile.position()).filter(tile::equals).isPresent());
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
