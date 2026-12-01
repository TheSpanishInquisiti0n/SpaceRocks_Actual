package spacerocks.entities;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

public class SingleShotTest{
    @Test
    void firesOneBulletStraightAhead(){
        Player shooter=new Player(new Entity.Builder().sprite(Player.SPRITE).heading(0.8));
        List<Bullet> shot=new SingleShot().fire(shooter,new EntityFactory(new Random(1)));
        assertEquals(1,shot.size());
        assertEquals(0.8,shot.get(0).getTheta(),1e-9);
        assertSame(shooter,shot.get(0).getOwner());
    }
}
