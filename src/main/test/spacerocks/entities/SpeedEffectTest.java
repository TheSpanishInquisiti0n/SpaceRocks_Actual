package spacerocks.entities;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class SpeedEffectTest{
    @Test
    void speedsUpEnemies(){
        Asteroid rock=new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).launch(0,2),new Random(1),false);
        new SpeedEffect().apply(rock);
        assertTrue(rock.isFast());
        assertEquals(2*SpeedEffect.BOOST,Math.hypot(rock.getDx(),rock.getDy()),1e-9);
    }

    @Test
    void neverTouchesThePlayer(){
        Player p=new Player(new Entity.Builder().sprite(Player.SPRITE).velocity(2,0));
        new SpeedEffect().apply(p);
        assertFalse(p.isFast());
        assertEquals(2,p.getDx(),1e-9);
    }

    @Test
    void isGreen(){
        assertEquals(SpeedEffect.COLOR,new SpeedEffect().getColor());
    }
}
