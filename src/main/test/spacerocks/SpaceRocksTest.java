package spacerocks;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import spacerocks.states.TitleState;

public class SpaceRocksTest{
    private int openWindows(){
        int count=0;
        for(Frame frame:Frame.getFrames()){
            if(frame.isDisplayable()&&"Space Rocks".equals(frame.getTitle())){
                count++;
            }
        }
        return count;
    }

    @BeforeEach
    void needsAScreen(){
        assumeFalse(GraphicsEnvironment.isHeadless());
    }

    @Test
    void startsOnTheTitleScreen(){
        SpaceRocks game=new SpaceRocks();
        try{
            BufferedImage actual=Pixels.canvas();
            BufferedImage title=Pixels.canvas();
            game.draw(Pixels.pen(actual));
            new TitleState(new FakeContext()).draw(Pixels.pen(title));
            assertTrue(Pixels.same(title,actual));
        }
        finally{
            game.quit();
        }
    }

    @Test
    void forwardsKeysAndDrawingToTheCurrentState(){
        SpaceRocks game=new SpaceRocks();
        try{
            RecordingState state=new RecordingState();
            game.setState(state);
            game.keyPressed(65);
            game.keyReleased(66);
            game.draw(Pixels.pen(Pixels.canvas()));
            assertEquals(65,state.lastPressed);
            assertEquals(66,state.lastReleased);
            assertTrue(state.drawn);
        }
        finally{
            game.quit();
        }
    }

    @Test
    void loopUpdatesUntilQuit() throws InterruptedException{
        SpaceRocks game=new SpaceRocks();
        RecordingState state=new RecordingState();
        game.setState(state);
        Thread.sleep(1000);
        game.quit();
        int afterQuit=state.updates.get();
        assertTrue(afterQuit>10);
        Thread.sleep(300);
        assertTrue(state.updates.get()-afterQuit<=1);
    }

    @Test
    void quitClosesTheWindow(){
        int before=openWindows();
        SpaceRocks game=new SpaceRocks();
        assertEquals(before+1,openWindows());
        game.quit();
        assertEquals(before,openWindows());
    }
}
