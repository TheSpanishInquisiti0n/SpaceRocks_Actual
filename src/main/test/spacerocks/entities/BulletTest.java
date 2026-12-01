package spacerocks.entities;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.GamePanel;
import spacerocks.Pixels;

public class BulletTest{
    private Bullet bullet(double x,double dx,Entity owner){
        return new Bullet(new Entity.Builder().sprite(Bullet.SPRITE).size(Bullet.SIZE).position(x,300).velocity(dx,0),owner);
    }

    @Test
    void diesOnceItsLifetimeIsUp(){
        Bullet b=bullet(400,0,new Player());
        for(int i=0;i<Bullet.LIFETIME;i++){
            b.update();
        }
        assertTrue(b.isAlive());
        b.update();
        assertFalse(b.isAlive());
    }

    @Test
    void diesWhenItLeavesTheScreenInsteadOfWrapping(){
        Bullet b=bullet(GamePanel.WIDTH-5,10,new Player());
        b.update();
        assertFalse(b.isAlive());
        assertTrue(b.getX()>GamePanel.WIDTH);
        assertFalse(b.willWrap());
    }

    @Test
    void remembersWhoFiredIt(){
        Player owner=new Player();
        assertSame(owner,bullet(400,0,owner).getOwner());
    }

    @Test
    void cannotBeShot(){
        assertFalse(bullet(400,0,new Player()).canBeHit());
    }

    @Test
    void drawsItself(){
        BufferedImage img=Pixels.canvas();
        bullet(400,0,new Player()).draw(Pixels.pen(img));
        assertTrue(Pixels.lit(img,390,290,410,310)>0);
    }
}
