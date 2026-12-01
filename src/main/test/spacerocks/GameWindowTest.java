package spacerocks;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameWindowTest{
    @BeforeEach
    void needsAScreen(){
        assumeFalse(GraphicsEnvironment.isHeadless());
    }

    @Test
    void opensAFixedSizeWindowAroundThePanel(){
        SpaceRocks game=new SpaceRocks();
        GameWindow window=new GameWindow(game);
        try{
            JFrame frame=(JFrame)SwingUtilities.getWindowAncestor(window.getPanel());
            assertEquals("Space Rocks",frame.getTitle());
            assertFalse(frame.isResizable());
            assertTrue(frame.isVisible());
            assertEquals(new Dimension(GamePanel.WIDTH,GamePanel.HEIGHT),window.getPanel().getPreferredSize());
        }
        finally{
            window.close();
            game.quit();
        }
    }

    @Test
    void iconIsTheAsteroidOnBlack(){
        SpaceRocks game=new SpaceRocks();
        GameWindow window=new GameWindow(game);
        try{
            JFrame frame=(JFrame)SwingUtilities.getWindowAncestor(window.getPanel());
            BufferedImage icon=(BufferedImage)frame.getIconImage();
            assertEquals(64,icon.getWidth());
            assertEquals(0xFF000000,icon.getRGB(0,0));
            assertTrue(Pixels.bright(icon)>0);
        }
        finally{
            window.close();
            game.quit();
        }
    }

    @Test
    void closeGetsRidOfTheWindow(){
        SpaceRocks game=new SpaceRocks();
        GameWindow window=new GameWindow(game);
        JFrame frame=(JFrame)SwingUtilities.getWindowAncestor(window.getPanel());
        window.close();
        game.quit();
        assertFalse(frame.isDisplayable());
    }
}
