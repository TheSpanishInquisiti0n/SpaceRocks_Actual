package spacerocks.states;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.FakeContext;
import spacerocks.GamePanel;
import spacerocks.Peek;
import spacerocks.Pixels;
import spacerocks.entities.EntityFactory;

public class PauseStateTest{
    private final FakeContext game=new FakeContext();
    private final PlayState play=new PlayState(game,new EntityFactory(new Random(2)));
    private final PauseState pause=new PauseState(game,play);

    @Test
    void escapeGoesBackToTheSameGame(){
        pause.keyPressed(KeyEvent.VK_ESCAPE);
        assertSame(play,game.current);
    }

    @Test
    void otherKeysDoNotLeaveThePause(){
        pause.keyPressed(KeyEvent.VK_W);
        pause.keyPressed(KeyEvent.VK_ENTER);
        assertNull(game.current);
    }

    @Test
    void theGameIsFrozenWhilePaused(){
        for(int i=0;i<30;i++){
            play.update();
        }
        int frames=Peek.getInt(play,"frames");
        BufferedImage before=Pixels.canvas();
        pause.draw(Pixels.pen(before));
        for(int i=0;i<120;i++){
            pause.update();
        }
        BufferedImage after=Pixels.canvas();
        pause.draw(Pixels.pen(after));
        assertEquals(frames,Peek.getInt(play,"frames"));
        assertTrue(Pixels.same(before,after));
    }

    @Test
    void lettingGoOfAKeyWhilePausedStillReachesTheGame(){
        play.keyPressed(KeyEvent.VK_W);
        play.update();
        pause.keyReleased(KeyEvent.VK_W);
        assertFalse(Peek.getBoolean(play,"up"));
    }

    @Test
    void dimsTheWholeScreen(){
        BufferedImage img=Pixels.canvas();
        pause.draw(Pixels.pen(img));
        assertEquals(GamePanel.WIDTH*GamePanel.HEIGHT,Pixels.lit(img));
    }

    @Test
    void semicolonShowsTheCredit(){
        BufferedImage plain=Pixels.canvas();
        pause.draw(Pixels.pen(plain));
        pause.keyPressed(KeyEvent.VK_SEMICOLON);
        BufferedImage egg=Pixels.canvas();
        pause.draw(Pixels.pen(egg));
        assertTrue(Pixels.bright(egg)>Pixels.bright(plain));
    }
}
