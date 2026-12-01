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

public class GameOverStateTest{
    private final FakeContext game=new FakeContext();
    private final GameOverState over=new GameOverState(game,1234);

    @Test
    void rStartsANewGame(){
        over.keyPressed(KeyEvent.VK_R);
        assertInstanceOf(PlayState.class,game.current);
    }

    @Test
    void enterGoesToTheTitle(){
        over.keyPressed(KeyEvent.VK_ENTER);
        assertInstanceOf(TitleState.class,game.current);
    }

    @Test
    void escapeQuits(){
        over.keyPressed(KeyEvent.VK_ESCAPE);
        assertTrue(game.quit);
    }

    @Test
    void otherKeysDoNothing(){
        over.keyPressed(KeyEvent.VK_SPACE);
        over.keyReleased(KeyEvent.VK_R);
        over.update();
        assertNull(game.current);
        assertFalse(game.quit);
    }

    @Test
    void theScoreShowsUpOnScreen(){
        BufferedImage low=Pixels.canvas();
        BufferedImage high=Pixels.canvas();
        new GameOverState(game,0).draw(Pixels.pen(low));
        over.draw(Pixels.pen(high));
        assertTrue(Pixels.bright(low)>0);
        assertFalse(Pixels.same(low,high));
    }
}
