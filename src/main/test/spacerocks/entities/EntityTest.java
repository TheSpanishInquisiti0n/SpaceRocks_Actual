package spacerocks.entities;

import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.GamePanel;

public class EntityTest{
    private Entity thing(Entity.Builder b,boolean wraps){
        return new Entity(b){
            @Override
            public void draw(Graphics2D g){
            }

            @Override
            public boolean willWrap(){
                return wraps;
            }
        };
    }

    @Test
    void builderDefaultsToCenterAndStill(){
        Entity e=thing(new Entity.Builder(),true);
        assertEquals(GamePanel.WIDTH/2.0,e.getX(),1e-9);
        assertEquals(GamePanel.HEIGHT/2.0,e.getY(),1e-9);
        assertEquals(0,e.getTheta(),1e-9);
        assertEquals(0,e.getDx(),1e-9);
        assertEquals(0,e.getDy(),1e-9);
        assertTrue(e.isAlive());
    }

    @Test
    void hitBoxDefaultsToEightyPercentOfTheSprite(){
        Entity e=thing(new Entity.Builder().sprite(Asteroid.SPRITE).size(50),true);
        double expected=Entity.HITBOX_SCALE*(e.sprite.getWidth()+e.sprite.getHeight())/4.0;
        assertEquals(50,e.sprite.getWidth());
        assertEquals(expected,e.getHitBox().getRadius(),1e-9);
    }

    @Test
    void builderRadiusOverridesTheSprite(){
        Entity e=thing(new Entity.Builder().radius(7),true);
        assertEquals(7,e.getHitBox().getRadius(),1e-9);
    }

    @Test
    void updateMovesAndSpinsByVelocity(){
        Entity e=thing(new Entity.Builder().position(100,200).heading(1).velocity(3,-4).spin(0.5),true);
        e.update();
        assertEquals(103,e.getX(),1e-9);
        assertEquals(196,e.getY(),1e-9);
        assertEquals(1.5,e.getTheta(),1e-9);
    }

    @Test
    void launchSetsHeadingAndSpeed(){
        Entity e=thing(new Entity.Builder().launch(Math.PI/2,5),true);
        assertEquals(Math.PI/2,e.getTheta(),1e-9);
        assertEquals(0,e.getDx(),1e-9);
        assertEquals(5,e.getDy(),1e-9);
    }

    @Test
    void wrapsAroundEveryEdge(){
        Entity left=thing(new Entity.Builder().position(2,300).velocity(-5,0),true);
        Entity right=thing(new Entity.Builder().position(GamePanel.WIDTH-2,300).velocity(5,0),true);
        Entity top=thing(new Entity.Builder().position(400,2).velocity(0,-5),true);
        Entity bottom=thing(new Entity.Builder().position(400,GamePanel.HEIGHT-2).velocity(0,5),true);
        left.update();
        right.update();
        top.update();
        bottom.update();
        assertEquals(GamePanel.WIDTH-3,left.getX(),1e-9);
        assertEquals(3,right.getX(),1e-9);
        assertEquals(GamePanel.HEIGHT-3,top.getY(),1e-9);
        assertEquals(3,bottom.getY(),1e-9);
    }

    @Test
    void nonWrappingEntityLeavesTheScreen(){
        Entity e=thing(new Entity.Builder().position(GamePanel.WIDTH-2,300).velocity(5,0),false);
        e.update();
        assertEquals(GamePanel.WIDTH+3,e.getX(),1e-9);
    }

    @Test
    void killStopsBeingAlive(){
        Entity e=thing(new Entity.Builder(),true);
        e.kill();
        assertFalse(e.isAlive());
    }

    @Test
    void hitWithoutShieldKills(){
        Entity e=thing(new Entity.Builder(),true);
        e.takeHit();
        assertFalse(e.isAlive());
    }

    @Test
    void shieldSoaksUpExactlyOneHit(){
        Entity e=thing(new Entity.Builder(),true);
        e.giveShield();
        assertTrue(e.hasShield());
        e.takeHit();
        assertTrue(e.isAlive());
        assertFalse(e.hasShield());
        e.takeHit();
        assertFalse(e.isAlive());
    }

    @Test
    void speedUpOnlyWorksOnce(){
        Entity e=thing(new Entity.Builder().velocity(2,-2),true);
        e.speedUp(1.5);
        e.speedUp(1.5);
        assertTrue(e.isFast());
        assertEquals(3,e.getDx(),1e-9);
        assertEquals(-3,e.getDy(),1e-9);
    }

    @Test
    void teleportKeepsVelocityAndHeading(){
        Entity e=thing(new Entity.Builder().position(10,10).heading(2).velocity(1,1),true);
        e.teleport(500,400);
        assertEquals(500,e.getX(),1e-9);
        assertEquals(400,e.getY(),1e-9);
        assertEquals(2,e.getTheta(),1e-9);
        assertEquals(1,e.getDx(),1e-9);
        assertEquals(1,e.getDy(),1e-9);
    }

    @Test
    void tintFollowsShieldThenTripleShotThenSpeed(){
        Entity e=thing(new Entity.Builder().velocity(1,0),true);
        assertNull(e.currentTint());
        e.speedUp(2);
        assertEquals(SpeedEffect.COLOR,e.currentTint());
        e.setFireStrategy(new TripleShot());
        assertEquals(TripleShotEffect.COLOR,e.currentTint());
        e.giveShield();
        assertEquals(ShieldEffect.COLOR,e.currentTint());
        e.takeHit();
        assertEquals(TripleShotEffect.COLOR,e.currentTint());
    }

    @Test
    void hooksDoNothingByDefault(){
        Entity e=thing(new Entity.Builder(),true);
        EntityFactory factory=new EntityFactory(new Random(1));
        assertFalse(e.canBeHit());
        assertEquals(0,e.getPoints());
        assertTrue(e.breakApart(factory).isEmpty());
        assertTrue(e.fireAt(e,factory).isEmpty());
    }

    @Test
    void shootUsesTheCurrentFireStrategy(){
        Entity e=thing(new Entity.Builder(),true);
        EntityFactory factory=new EntityFactory(new Random(1));
        List<Bullet> one=e.shoot(factory);
        assertEquals(1,one.size());
        assertSame(e,one.get(0).getOwner());
        e.setFireStrategy(new TripleShot());
        assertEquals(3,e.shoot(factory).size());
    }

    @Test
    void collidesWhenHitBoxesOverlap(){
        Entity a=thing(new Entity.Builder().position(100,100).radius(10),true);
        Entity near=thing(new Entity.Builder().position(119,100).radius(10),true);
        Entity far=thing(new Entity.Builder().position(121,100).radius(10),true);
        assertTrue(a.collidesWith(near));
        assertFalse(a.collidesWith(far));
    }
}
