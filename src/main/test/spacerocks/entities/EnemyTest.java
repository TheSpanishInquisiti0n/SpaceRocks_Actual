package spacerocks.entities;

import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;

public class EnemyTest{
    private Enemy enemy(double heading){
        return new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).size(Asteroid.SIZE).position(400,300).launch(heading,Enemy.VELOCITY),new Random(1),false);
    }

    @Test
    void movesAtAConstantSpeed(){
        Enemy e=enemy(0.7);
        for(int i=0;i<10;i++){
            e.update();
        }
        assertEquals(10*Enemy.VELOCITY,Math.hypot(e.getX()-400,e.getY()-300),1e-9);
    }

    @Test
    void canBeHitAndWraps(){
        Enemy e=enemy(0);
        assertTrue(e.canBeHit());
        assertTrue(e.willWrap());
    }

    @Test
    void drawsTurnedToItsHeading(){
        BufferedImage flat=Pixels.canvas();
        BufferedImage turned=Pixels.canvas();
        enemy(0).draw(Pixels.pen(flat));
        enemy(1).draw(Pixels.pen(turned));
        assertTrue(Pixels.lit(flat)>0);
        assertTrue(!Pixels.same(flat,turned));
    }
}
