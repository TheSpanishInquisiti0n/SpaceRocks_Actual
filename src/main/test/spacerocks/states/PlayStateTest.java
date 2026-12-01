package spacerocks.states;

import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.FakeContext;
import spacerocks.Peek;
import spacerocks.Pixels;
import spacerocks.SpaceRocks;
import spacerocks.entities.Asteroid;
import spacerocks.entities.Bullet;
import spacerocks.entities.Enemy;
import spacerocks.entities.Entity;
import spacerocks.entities.EntityFactory;
import spacerocks.entities.Player;
import spacerocks.entities.PowerUp;
import spacerocks.entities.ShieldEffect;
import spacerocks.entities.TripleShot;
import spacerocks.entities.TripleShotEffect;
import spacerocks.entities.Ufo;

public class PlayStateTest{
    private final FakeContext game=new FakeContext();
    private final EntityFactory factory=new EntityFactory(new Random(2));
    private final PlayState play=new PlayState(game,factory);

    @SuppressWarnings("unchecked")
    private List<Entity> entities(){
        return (List<Entity>)Peek.get(play,"entities");
    }

    private Player player(){
        return (Player)Peek.get(play,"player");
    }

    private int score(){
        return Peek.getInt(play,"score");
    }

    private Asteroid rockAt(double x,double y){
        Asteroid rock=new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).size(Asteroid.SIZE).position(x,y),new Random(1),false);
        entities().add(rock);
        return rock;
    }

    @Test
    void spawnerFillsTheScreenOnTheFirstFrame(){
        play.update();
        long enemies=entities().stream().filter(e->e instanceof Enemy).count();
        assertTrue(enemies>=Spawner.START_MIN);
    }

    @Test
    void spaceFiresBulletsFromThePlayer(){
        play.keyPressed(KeyEvent.VK_SPACE);
        play.update();
        play.keyReleased(KeyEvent.VK_SPACE);
        long bullets=entities().stream().filter(e->e instanceof Bullet b&&b.getOwner()==player()).count();
        assertEquals(1,bullets);
    }

    @Test
    void shootingABigRockScoresAndSplitsIt(){
        Asteroid rock=rockAt(450,300);
        play.keyPressed(KeyEvent.VK_SPACE);
        play.update();
        play.keyReleased(KeyEvent.VK_SPACE);
        for(int i=0;i<20&&rock.isAlive();i++){
            play.update();
        }
        assertFalse(rock.isAlive());
        assertEquals(Asteroid.POINTS,score());
        long children=entities().stream().filter(e->e instanceof Asteroid a&&a.isChild()).count();
        assertEquals(2,children);
    }

    @Test
    void ufoBulletsBreakRocksWithoutScoring(){
        Asteroid rock=rockAt(200,200);
        Ufo ufo=factory.createUfo();
        entities().add(new Bullet(new Entity.Builder().sprite(Bullet.SPRITE).size(Bullet.SIZE).position(200,200),ufo));
        play.update();
        assertFalse(rock.isAlive());
        assertEquals(0,score());
    }

    @Test
    void yourOwnBulletsNeverHurtYou(){
        entities().add(new Bullet(new Entity.Builder().sprite(Bullet.SPRITE).size(Bullet.SIZE).position(400,300),player()));
        play.update();
        assertTrue(player().isAlive());
        assertNull(game.current);
    }

    @Test
    void enemyBulletsKillThePlayer(){
        entities().add(new Bullet(new Entity.Builder().sprite(Bullet.SPRITE).size(Bullet.SIZE).position(400,300),factory.createUfo()));
        play.update();
        assertInstanceOf(GameOverState.class,game.current);
    }

    @Test
    void crashingIntoARockEndsTheGame(){
        rockAt(400,300);
        play.update();
        assertFalse(player().isAlive());
        assertInstanceOf(GameOverState.class,game.current);
    }

    @Test
    void shieldLetsYouSurviveACrash(){
        Asteroid rock=rockAt(400,300);
        player().giveShield();
        play.update();
        assertTrue(player().isAlive());
        assertTrue(player().isInvulnerable());
        assertFalse(rock.isAlive());
        assertNull(game.current);
    }

    @Test
    void playerGrabsPowerUpsForPoints(){
        PowerUp pickup=factory.createPowerUp(new ShieldEffect());
        pickup.teleport(400,300);
        entities().add(pickup);
        play.update();
        assertTrue(player().hasShield());
        assertFalse(pickup.isAlive());
        assertEquals(PowerUp.POINTS,score());
    }

    @Test
    void enemiesCanGrabPowerUpsToo(){
        Asteroid rock=rockAt(200,200);
        PowerUp pickup=factory.createPowerUp(new ShieldEffect());
        pickup.teleport(200,200);
        entities().add(pickup);
        play.update();
        assertTrue(rock.hasShield());
        assertFalse(pickup.isAlive());
        assertEquals(0,score());
    }

    @Test
    void survivingGivesAPointEverySecond(){
        for(int i=0;i<SpaceRocks.FPS;i++){
            play.update();
        }
        assertEquals(1,score());
    }

    @Test
    void steeringKeysTurnAndThrustTheShip(){
        play.keyPressed(KeyEvent.VK_A);
        play.update();
        play.keyReleased(KeyEvent.VK_A);
        assertTrue(player().getTheta()<0);
        play.keyPressed(KeyEvent.VK_D);
        play.update();
        play.update();
        play.keyReleased(KeyEvent.VK_D);
        assertTrue(player().getTheta()>0);
        play.keyPressed(KeyEvent.VK_W);
        play.update();
        assertTrue(Peek.getBoolean(player(),"flameOn"));
        assertTrue(Math.hypot(player().getDx(),player().getDy())>0);
        play.keyReleased(KeyEvent.VK_W);
        assertFalse(Peek.getBoolean(player(),"flameOn"));
        assertFalse(Peek.getBoolean(play,"up"));
    }

    @Test
    void escapePausesTheGame(){
        play.keyPressed(KeyEvent.VK_ESCAPE);
        assertInstanceOf(PauseState.class,game.current);
    }

    @Test
    void drawShowsTheTripleShotTimerOnlyWhileActive(){
        BufferedImage before=Pixels.canvas();
        play.draw(Pixels.pen(before));
        assertTrue(Pixels.lit(before)>0);
        assertEquals(0,Pixels.matching(before,TripleShotEffect.COLOR,0,30,300,55));
        player().setFireStrategy(new TripleShot());
        BufferedImage after=Pixels.canvas();
        play.draw(Pixels.pen(after));
        assertTrue(Pixels.matching(after,TripleShotEffect.COLOR,0,30,300,55)>0);
    }
}
