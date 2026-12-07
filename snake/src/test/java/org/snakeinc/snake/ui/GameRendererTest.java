package org.snakeinc.snake.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.snakeinc.snake.model.Game;
import org.snakeinc.snake.model.GameConfig;
import org.snakeinc.snake.model.grid.Direction;
import org.snakeinc.snake.model.grid.Position;

class GameRendererTest {

    @Test
    void renders_power_ups_with_color_and_transparency() {
        assertEquals(new Color(0, 255, 0), renderSnakeColor(false, false));
        assertEquals(new Color(255, 215, 0), renderSnakeColor(true, false));
        assertEquals(new Color(0, 110, 0), renderSnakeColor(false, true));
        assertEquals(new Color(110, 93, 0), renderSnakeColor(true, true));
    }

    private Color renderSnakeColor(boolean invincible, boolean ghost) {
        Game game = new Game(
                new GameConfig(4, 4, new Position(1, 1), Direction.RIGHT, 100),
                new Random(0),
                List.of());
        if (invincible) {
            game.snake().becomeInvincible(10);
        }
        if (ghost) {
            game.snake().becomeGhost(10);
        }

        BufferedImage image = new BufferedImage(80, 80, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(Color.BLACK);
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
            new GameRenderer(20).draw(graphics, game);
        } finally {
            graphics.dispose();
        }
        return new Color(image.getRGB(30, 30));
    }
}
