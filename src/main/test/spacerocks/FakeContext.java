package spacerocks;

import spacerocks.states.GameState;

public class FakeContext implements GameContext{
    public GameState current;
    public boolean quit;

    @Override
    public void setState(GameState next){
        current=next;
    }

    @Override
    public void quit(){
        quit=true;
    }
}
