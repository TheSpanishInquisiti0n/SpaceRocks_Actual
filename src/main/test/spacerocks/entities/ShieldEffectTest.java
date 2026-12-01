package spacerocks.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class ShieldEffectTest{
    @Test
    void givesAShield(){
        Player p=new Player();
        new ShieldEffect().apply(p);
        assertTrue(p.hasShield());
        p.takeHit();
        assertTrue(p.isAlive());
    }

    @Test
    void isBlue(){
        assertEquals(ShieldEffect.COLOR,new ShieldEffect().getColor());
    }
}
