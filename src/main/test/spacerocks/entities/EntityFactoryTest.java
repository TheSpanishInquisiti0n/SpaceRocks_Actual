package spacerocks.entities;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.GamePanel;

public class EntityFactoryTest{
    private boolean onEdge(Entity e){
        return e.getX()==0||e.getX()==GamePanel.WIDTH||e.getY()==0||e.getY()==GamePanel.HEIGHT;
    }

    @Test
    void asteroidsSpawnOnAnEdgeAtEnemySpeed(){
        EntityFactory factory=new EntityFactory(new Random(3));
        for(int i=0;i<100;i++){
            Asteroid a=factory.createAsteroid();
            assertTrue(onEdge(a));
            assertEquals(Enemy.VELOCITY,Math.hypot(a.getDx(),a.getDy()),1e-9);
            assertFalse(a.isChild());
        }
    }

    @Test
    void ufosSpawnOnAnEdge(){
        EntityFactory factory=new EntityFactory(new Random(3));
        for(int i=0;i<100;i++){
            Ufo u=factory.createUfo();
            assertTrue(onEdge(u));
        }
    }

    @Test
    void childStartsAtParentWithParentSpeedAndEffects(){
        EntityFactory factory=new EntityFactory(new Random(3));
        Asteroid parent=new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).position(300,200).launch(0,2),new Random(1),false);
        parent.speedUp(1.5);
        parent.giveShield();
        Asteroid child=factory.createChildAsteroid(parent,1);
        assertTrue(child.isChild());
        assertEquals(300,child.getX(),1e-9);
        assertEquals(200,child.getY(),1e-9);
        assertEquals(1,child.getTheta(),1e-9);
        assertEquals(3,Math.hypot(child.getDx(),child.getDy()),1e-9);
        assertTrue(child.hasShield());
        assertTrue(child.isFast());
    }

    @Test
    void powerUpsLandInsideTheMargins(){
        EntityFactory factory=new EntityFactory(new Random(3));
        for(int i=0;i<200;i++){
            PowerUp p=factory.createPowerUp(new ShieldEffect());
            assertTrue(p.getX()>=EntityFactory.MARGIN&&p.getX()<=GamePanel.WIDTH-EntityFactory.MARGIN);
            assertTrue(p.getY()>=EntityFactory.MARGIN&&p.getY()<=GamePanel.HEIGHT-EntityFactory.MARGIN);
        }
    }

    @Test
    void randomDropsAreNeverSpeed(){
        EntityFactory factory=new EntityFactory(new Random(3));
        Set<Class<?>> kinds=new HashSet<>();
        for(int i=0;i<300;i++){
            PowerEffect effect=factory.randomDrop();
            assertFalse(effect instanceof SpeedEffect);
            kinds.add(effect.getClass());
        }
        assertEquals(Set.of(ShieldEffect.class,TripleShotEffect.class,TeleportEffect.class),kinds);
    }

    @Test
    void bulletStartsAtTheTipAndCarriesOwnerSpeed(){
        EntityFactory factory=new EntityFactory(new Random(3));
        Player owner=new Player(new Entity.Builder().sprite(Player.SPRITE).position(400,300).velocity(3,0).radius(10));
        Bullet b=factory.createBullet(owner,0);
        assertInstanceOf(Bullet.class,b);
        assertSame(owner,b.getOwner());
        assertEquals(410,b.getX(),1e-9);
        assertEquals(300,b.getY(),1e-9);
        assertEquals(3+Bullet.SPEED,b.getDx(),1e-9);
        assertEquals(0,b.getDy(),1e-9);
    }

    @Test
    void sharesItsRandom(){
        Random random=new Random(3);
        assertSame(random,new EntityFactory(random).getRandom());
    }
}
