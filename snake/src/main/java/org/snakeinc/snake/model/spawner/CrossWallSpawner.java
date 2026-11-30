package org.snakeinc.snake.model.spawner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.snakeinc.snake.model.GameContext;
import org.snakeinc.snake.model.entity.Wall;
import org.snakeinc.snake.model.grid.Position;

/**
 * Keeps {@code count} cross-shaped walls on the board. Each cross is a horizontal line and a vertical
 * line of {@code size} tiles that share their middle tile (9 tiles for the default size of 5).
 * <p>
 * Only the crosses placed by this spawner are counted, so it can be combined with other wall spawners.
 * The spawner remembers its crosses: use a new instance for each game.
 */
public final class CrossWallSpawner implements Spawner {

    /** Tries per cross before giving up when no free spot is found. */
    private static final int MAX_ATTEMPTS = 50;

    private static final int DEFAULT_SIZE = 5;

    private final int count;
    private final int size;
    private final List<List<Wall>> placedCrosses = new ArrayList<>();

    /**
     * @param size length of each line of the cross; must be odd so that the cross has a middle tile.
     */
    public CrossWallSpawner(int count, int size) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (size <= 0 || size % 2 == 0) {
            throw new IllegalArgumentException("size must be odd and > 0");
        }
        this.count = count;
        this.size = size;
    }

    /** Crosses of 5 tiles horizontally and 5 tiles vertically. */
    public CrossWallSpawner(int count) {
        this(count, DEFAULT_SIZE);
    }

    public int count() {
        return count;
    }

    public int size() {
        return size;
    }

    @Override
    public void spawn(GameContext context) {
        // Forget crosses that are no longer fully on the board.
        placedCrosses.removeIf(cross -> !isOnBoard(cross, context));

        int missing = count - placedCrosses.size();
        for (int i = 0; i < missing; i++) {
            Optional<List<Position>> tiles = findCross(context);
            if (tiles.isEmpty()) {
                return;
            }
            List<Wall> cross = tiles.get().stream().map(Wall::new).toList();
            cross.forEach(context.board()::add);
            placedCrosses.add(cross);
        }
    }

    private static boolean isOnBoard(List<Wall> cross, GameContext context) {
        return cross.stream()
                .allMatch(tile -> context.board().entityAt(tile.position()).filter(tile::equals).isPresent());
    }

    private Optional<List<Position>> findCross(GameContext context) {
        Set<Position> free = new HashSet<>(context.freeTiles());
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Optional<Position> center = context.randomFreeTile();
            if (center.isEmpty()) {
                return Optional.empty();
            }
            List<Position> tiles = crossAround(center.get());
            if (free.containsAll(tiles)) {
                return Optional.of(tiles);
            }
        }
        return Optional.empty();
    }

    /** The tiles of a cross centred on {@code center}, the middle tile listed once. */
    private List<Position> crossAround(Position center) {
        int arm = size / 2;
        List<Position> tiles = new ArrayList<>(2 * size - 1);
        tiles.add(center);
        for (int offset = 1; offset <= arm; offset++) {
            tiles.add(new Position(center.x() - offset, center.y()));
            tiles.add(new Position(center.x() + offset, center.y()));
            tiles.add(new Position(center.x(), center.y() - offset));
            tiles.add(new Position(center.x(), center.y() + offset));
        }
        return tiles;
    }
}
