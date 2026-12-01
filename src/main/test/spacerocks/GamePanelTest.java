package spacerocks;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GamePanelTest{
    private SpaceRocks game;
    private RecordingState state;
    private GamePanel panel;

    @BeforeEach
    void setUp(){
        assumeFalse(GraphicsEnvironment.isHeadless());
        game=new SpaceRocks();
        state=new RecordingState();
        game.setState(state);
        panel=new GamePanel(game);
    }

    @AfterEach
    void tearDown(){
        if(game!=null){
            game.quit();
        }
    }

    private KeyEvent key(int type,int code){
        return new KeyEvent(panel,type,0,0,code,KeyEvent.CHAR_UNDEFINED);
    }

    @Test
    void isTheRightSizeAndCanTakeKeys(){
        assertEquals(new Dimension(GamePanel.WIDTH,GamePanel.HEIGHT),panel.getPreferredSize());
        assertEquals(Color.BLACK,panel.getBackground());
        assertTrue(panel.isFocusable());
        assertEquals(1,panel.getKeyListeners().length);
    }

    @Test
    void passesKeyPressesAndReleasesToTheGame(){
        panel.keyPressed(key(KeyEvent.KEY_PRESSED,KeyEvent.VK_W));
        panel.keyReleased(key(KeyEvent.KEY_RELEASED,KeyEvent.VK_D));
        panel.keyTyped(new KeyEvent(panel,KeyEvent.KEY_TYPED,0,0,KeyEvent.VK_UNDEFINED,'x'));
        assertEquals(KeyEvent.VK_W,state.lastPressed);
        assertEquals(KeyEvent.VK_D,state.lastReleased);
    }

    @Test
    void paintsBlackThenTheCurrentState(){
        panel.setSize(GamePanel.WIDTH,GamePanel.HEIGHT);
        BufferedImage img=new BufferedImage(GamePanel.WIDTH,GamePanel.HEIGHT,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0,0,GamePanel.WIDTH,GamePanel.HEIGHT);
        panel.print(g);
        assertTrue(state.drawn);
        assertEquals(Color.BLACK.getRGB(),img.getRGB(10,10));
    }
}
