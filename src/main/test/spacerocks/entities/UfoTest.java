package spacerocks.entities;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;

public class UfoTest{
    private final EntityFactory factory=new EntityFactory(new Random(1));

    private Ufo ufo(double x,double y,double heading,long seed){
        return new Ufo(new Entity.Builder().sprite(Ufo.SPRITE).size(Ufo.SIZE).position(x,y).heading(heading),new Random(seed));
    }

    @Test
    void waitsBetweenShots(){
        Ufo u=ufo(100,300,0,5);
        Player target=new Player();
        List<Integer> shotFrames=new ArrayList<>();
        for(int frame=1;frame<=60*30;frame++){
            if(!u.fireAt(target,factory).isEmpty()){
                shotFrames.add(frame);
            }
        }
        assertTrue(shotFrames.size()>5);
        assertTrue(shotFrames.get(0)>=Ufo.MIN_FIRE_DELAY);
        for(int i=1;i<shotFrames.size();i++){
            int gap=shotFrames.get(i)-shotFrames.get(i-1);
            assertTrue(gap>=Ufo.MIN_FIRE_DELAY&&gap<=Ufo.MAX_FIRE_DELAY);
        }
    }

    @Test
    void aimsAtTheTargetWithinItsError(){
        Player target=new Player(new Entity.Builder().sprite(Player.SPRITE).position(700,300));
        for(long seed=0;seed<20;seed++){
            Ufo u=ufo(100,300,2,seed);
            List<Bullet> shot=List.of();
            while(shot.isEmpty()){
                shot=u.fireAt(target,factory);
            }
            assertTrue(Math.abs(shot.get(0).getTheta())<=Ufo.AIM_ERROR+1e-9);
        }
    }

    @Test
    void firesThreeWithTripleShot(){
        Ufo u=ufo(100,300,0,5);
        u.setFireStrategy(new TripleShot());
        List<Bullet> shot=List.of();
        while(shot.isEmpty()){
            shot=u.fireAt(new Player(),factory);
        }
        assertEquals(3,shot.size());
    }

    @Test
    void worthUfoPoints(){
        assertEquals(Ufo.POINTS,ufo(0,0,0,1).getPoints());
    }

    @Test
    void alwaysDrawsUpright(){
        BufferedImage flat=Pixels.canvas();
        BufferedImage aimed=Pixels.canvas();
        ufo(200,200,0,1).draw(Pixels.pen(flat));
        ufo(200,200,1.2,1).draw(Pixels.pen(aimed));
        assertTrue(Pixels.lit(flat)>0);
        assertTrue(Pixels.same(flat,aimed));
    }
}
