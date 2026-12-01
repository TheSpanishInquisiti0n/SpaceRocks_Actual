package spacerocks.entities;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;

public class HitBoxTest{
    private Asteroid at(double x,double y,double radius){
        return new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).position(x,y).radius(radius),new Random(1),false);
    }

    @Test
    void touchingCirclesIntersect(){
        HitBox a=at(100,100,10).getHitBox();
        HitBox b=at(130,100,20).getHitBox();
        assertTrue(a.intersects(b));
        assertTrue(b.intersects(a));
    }

    @Test
    void separateCirclesDoNotIntersect(){
        HitBox a=at(100,100,10).getHitBox();
        HitBox b=at(100,131,20).getHitBox();
        assertFalse(a.intersects(b));
    }

    @Test
    void keepsItsRadius(){
        assertEquals(12.5,at(0,0,12.5).getHitBox().getRadius(),1e-9);
    }

    @Test
    void drawsARedCircle(){
        BufferedImage img=Pixels.canvas();
        at(200,200,20).getHitBox().draw(Pixels.pen(img));
        assertEquals(Color.RED.getRGB(),img.getRGB(220,200));
        assertEquals(0,img.getRGB(200,200));
    }
}
