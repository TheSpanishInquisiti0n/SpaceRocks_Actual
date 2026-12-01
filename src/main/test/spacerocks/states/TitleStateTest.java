package spacerocks.states;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.FakeContext;
import spacerocks.Pixels;

public class TitleStateTest{
    private final FakeContext game=new FakeContext();
    private final TitleState title=new TitleState(game);

    @Test
    void enterStartsAGame(){
        title.keyPressed(KeyEvent.VK_ENTER);
        assertInstanceOf(PlayState.class,game.current);
    }

    @Test
    void cOpensHowToPlay(){
        title.keyPressed(KeyEvent.VK_C);
        assertInstanceOf(ControlsState.class,game.current);
    }

    @Test
    void escapeQuits(){
        title.keyPressed(KeyEvent.VK_ESCAPE);
        assertTrue(game.quit);
    }

    @Test
    void otherKeysDoNothing(){
        title.keyPressed(KeyEvent.VK_W);
        title.keyReleased(KeyEvent.VK_ENTER);
        title.update();
        assertNull(game.current);
        assertFalse(game.quit);
    }

    @Test
    void drawsTheTitle(){
        BufferedImage img=Pixels.canvas();
        title.draw(Pixels.pen(img));
        assertTrue(Pixels.bright(img)>0);
    }
}
