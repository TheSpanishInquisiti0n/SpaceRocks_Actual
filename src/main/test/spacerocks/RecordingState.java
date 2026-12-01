package spacerocks;

import java.awt.Graphics2D;
import java.util.concurrent.atomic.AtomicInteger;

import spacerocks.states.GameState;

public class RecordingState implements GameState{
    public final AtomicInteger updates=new AtomicInteger();
    public volatile boolean drawn;
    public volatile int lastPressed=-1;
    public volatile int lastReleased=-1;

    @Override
    public void update(){
        updates.incrementAndGet();
    }

    @Override
    public void draw(Graphics2D g){
        drawn=true;
    }

    @Override
    public void keyPressed(int keyCode){
        lastPressed=keyCode;
    }

    @Override
    public void keyReleased(int keyCode){
        lastReleased=keyCode;
    }
}
