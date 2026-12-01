package spacerocks.states;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.FakeContext;
import spacerocks.GamePanel;
import spacerocks.Pixels;
import spacerocks.entities.ShieldEffect;
import spacerocks.entities.SpeedEffect;
import spacerocks.entities.TeleportEffect;
import spacerocks.entities.TripleShotEffect;

public class ControlsStateTest{
    private final FakeContext game=new FakeContext();
    private final ControlsState controls=new ControlsState(game);

    @Test
    void escapeGoesBackToTheTitle(){
        controls.keyPressed(KeyEvent.VK_ESCAPE);
        assertInstanceOf(TitleState.class,game.current);
    }

    @Test
    void enterGoesBackToTheTitle(){
        controls.keyPressed(KeyEvent.VK_ENTER);
        assertInstanceOf(TitleState.class,game.current);
    }

    @Test
    void otherKeysStayPut(){
        controls.keyPressed(KeyEvent.VK_SPACE);
        controls.keyReleased(KeyEvent.VK_ESCAPE);
        controls.update();
        assertNull(game.current);
    }

    @Test
    void powerUpLinesAreDrawnInTheirOwnColors(){
        BufferedImage img=Pixels.canvas();
        controls.draw(Pixels.pen(img));
        assertTrue(Pixels.bright(img)>0);
        assertTrue(Pixels.matching(img,ShieldEffect.COLOR,0,0,GamePanel.WIDTH,GamePanel.HEIGHT)>0);
        assertTrue(Pixels.matching(img,TripleShotEffect.COLOR,0,0,GamePanel.WIDTH,GamePanel.HEIGHT)>0);
        assertTrue(Pixels.matching(img,TeleportEffect.COLOR,0,0,GamePanel.WIDTH,GamePanel.HEIGHT)>0);
        assertTrue(Pixels.matching(img,SpeedEffect.COLOR,0,0,GamePanel.WIDTH,GamePanel.HEIGHT)>0);
    }
}
