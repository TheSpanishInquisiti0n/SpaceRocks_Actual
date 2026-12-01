package spacerocks.entities;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class TripleShotEffectTest{
    @Test
    void handsOutTripleShot(){
        Player p=new Player();
        new TripleShotEffect().apply(p);
        assertEquals(3,p.shoot(new EntityFactory(new Random(1))).size());
    }

    @Test
    void isRed(){
        assertEquals(TripleShotEffect.COLOR,new TripleShotEffect().getColor());
    }
}
