package spacerocks.entities;

import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;
import spacerocks.SpaceRocks;

public class PlayerTest{
    private final EntityFactory factory=new EntityFactory(new Random(1));

    @Test
    void startsInTheMiddleFacingRight(){
        Player p=new Player();
        assertEquals(400,p.getX(),1e-9);
        assertEquals(300,p.getY(),1e-9);
        assertEquals(0,p.getTheta(),1e-9);
        assertEquals(8,p.getHitBox().getRadius(),1e-9);
    }

    @Test
    void rotatesBothWays(){
        Player p=new Player();
        p.rotateLeft();
        assertTrue(p.getTheta()<0);
        p.rotateRight();
        p.rotateRight();
        assertTrue(p.getTheta()>0);
    }

    @Test
    void thrustPushesAlongTheHeading(){
        Player p=new Player(new Entity.Builder().sprite(Player.SPRITE).heading(Math.PI/2));
        p.thrust();
        assertEquals(0,p.getDx(),1e-9);
        assertTrue(p.getDy()>0);
    }

    @Test
    void frictionSlowsTheShipDown(){
        Player p=new Player(new Entity.Builder().sprite(Player.SPRITE).velocity(10,0));
        p.update();
        assertEquals(9.9,p.getDx(),1e-9);
        assertEquals(400+9.9,p.getX(),1e-9);
    }

    @Test
    void cooldownLimitsHowFastYouShoot(){
        Player p=new Player();
        assertEquals(1,p.tryShoot(factory).size());
        assertTrue(p.tryShoot(factory).isEmpty());
        for(int i=0;i<Player.FIRE_DELAY;i++){
            p.update();
        }
        assertEquals(1,p.tryShoot(factory).size());
    }

    @Test
    void hitWithoutShieldKills(){
        Player p=new Player();
        p.takeHit();
        assertFalse(p.isAlive());
        assertFalse(p.isInvulnerable());
    }

    @Test
    void breakingTheShieldGivesAGracePeriod(){
        Player p=new Player();
        p.giveShield();
        p.takeHit();
        assertTrue(p.isAlive());
        assertTrue(p.isInvulnerable());
        p.takeHit();
        assertTrue(p.isAlive());
        for(int i=0;i<Player.GRACE_FRAMES;i++){
            p.update();
        }
        assertFalse(p.isInvulnerable());
        p.takeHit();
        assertFalse(p.isAlive());
    }

    @Test
    void tripleShotRunsOutAfterItsTimer(){
        Player p=new Player();
        p.setFireStrategy(new TripleShot());
        assertEquals(Player.TRIPLE_SHOT_FRAMES/SpaceRocks.FPS,p.getTripleShotSeconds());
        assertEquals(3,p.shoot(factory).size());
        for(int i=0;i<Player.TRIPLE_SHOT_FRAMES-1;i++){
            p.update();
        }
        assertEquals(1,p.getTripleShotSeconds());
        assertEquals(3,p.shoot(factory).size());
        p.update();
        assertEquals(0,p.getTripleShotSeconds());
        assertEquals(1,p.shoot(factory).size());
    }

    @Test
    void grabbingTripleShotAgainRestartsTheTimer(){
        Player p=new Player();
        p.setFireStrategy(new TripleShot());
        for(int i=0;i<600;i++){
            p.update();
        }
        p.setFireStrategy(new TripleShot());
        assertEquals(Player.TRIPLE_SHOT_FRAMES/SpaceRocks.FPS,p.getTripleShotSeconds());
    }

    @Test
    void anyOtherStrategyClearsTheTimer(){
        Player p=new Player();
        p.setFireStrategy(new TripleShot());
        p.setFireStrategy(new SingleShot());
        assertEquals(0,p.getTripleShotSeconds());
    }

    @Test
    void blinksWhileInvulnerable(){
        Player p=new Player();
        p.giveShield();
        p.takeHit();
        BufferedImage hidden=Pixels.canvas();
        p.draw(Pixels.pen(hidden));
        assertEquals(0,Pixels.lit(hidden));
        for(int i=0;i<5;i++){
            p.update();
        }
        BufferedImage shown=Pixels.canvas();
        p.draw(Pixels.pen(shown));
        assertTrue(Pixels.lit(shown)>0);
    }

    @Test
    void flameShowsOnlyWhileThrusting(){
        Player p=new Player();
        BufferedImage off=Pixels.canvas();
        p.draw(Pixels.pen(off));
        p.setThrusting(true);
        BufferedImage on=Pixels.canvas();
        p.draw(Pixels.pen(on));
        p.setThrusting(false);
        BufferedImage offAgain=Pixels.canvas();
        p.draw(Pixels.pen(offAgain));
        assertTrue(Pixels.lit(on)>Pixels.lit(off));
        assertTrue(Pixels.same(off,offAgain));
    }

    @Test
    void flamePictureGetsTintedToo(){
        Player p=new Player();
        p.giveShield();
        p.setThrusting(true);
        BufferedImage img=Pixels.canvas();
        p.draw(Pixels.pen(img));
        assertTrue(Pixels.lit(img)>0);
        assertTrue(Pixels.maxRed(img)<=ShieldEffect.COLOR.getRed()+10);
    }

    @Test
    void canBeHitAndWraps(){
        Player p=new Player();
        assertTrue(p.canBeHit());
        assertTrue(p.willWrap());
    }
}
