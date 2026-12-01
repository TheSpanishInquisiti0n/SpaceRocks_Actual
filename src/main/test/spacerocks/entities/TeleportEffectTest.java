package spacerocks.entities;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.GamePanel;

public class TeleportEffectTest{
    @Test
    void movesSomewhereOnScreenButKeepsSpeedAndHeading(){
        TeleportEffect teleport=new TeleportEffect(new Random(4));
        for(int i=0;i<100;i++){
            Asteroid rock=new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).position(1,1).launch(0.5,2),new Random(1),false);
            teleport.apply(rock);
            assertTrue(rock.getX()>=EntityFactory.MARGIN&&rock.getX()<=GamePanel.WIDTH-EntityFactory.MARGIN);
            assertTrue(rock.getY()>=EntityFactory.MARGIN&&rock.getY()<=GamePanel.HEIGHT-EntityFactory.MARGIN);
            assertEquals(0.5,rock.getTheta(),1e-9);
            assertEquals(2*Math.cos(0.5),rock.getDx(),1e-9);
            assertEquals(2*Math.sin(0.5),rock.getDy(),1e-9);
        }
    }

    @Test
    void doesNotRecolorAnything(){
        Player p=new Player();
        new TeleportEffect(new Random(4)).apply(p);
        assertFalse(p.hasShield());
        assertFalse(p.isFast());
        assertNull(p.currentTint());
    }

    @Test
    void isPurple(){
        assertEquals(TeleportEffect.COLOR,new TeleportEffect(new Random(4)).getColor());
    }
}
