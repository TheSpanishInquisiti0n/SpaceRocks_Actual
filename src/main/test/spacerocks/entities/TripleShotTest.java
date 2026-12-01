package spacerocks.entities;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

public class TripleShotTest{
    @Test
    void firesStraightAndToEachSide(){
        Player shooter=new Player(new Entity.Builder().sprite(Player.SPRITE).heading(0.8));
        List<Bullet> shot=new TripleShot().fire(shooter,new EntityFactory(new Random(1)));
        assertEquals(3,shot.size());
        assertEquals(0.8,shot.get(0).getTheta(),1e-9);
        assertEquals(0.8-TripleShot.SPREAD,shot.get(1).getTheta(),1e-9);
        assertEquals(0.8+TripleShot.SPREAD,shot.get(2).getTheta(),1e-9);
        for(Bullet b:shot){
            assertSame(shooter,b.getOwner());
        }
    }
}
