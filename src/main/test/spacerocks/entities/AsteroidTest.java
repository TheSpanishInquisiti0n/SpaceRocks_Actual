package spacerocks.entities;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class AsteroidTest{
    private final EntityFactory factory=new EntityFactory(new Random(1));

    private Asteroid rock(double heading,boolean child){
        return new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE).size(Asteroid.SIZE).position(250,150).launch(heading,Enemy.VELOCITY),new Random(1),child);
    }

    @Test
    void bigRockSplitsIntoTwoChildrenAtFortyFiveDegrees(){
        List<Entity> pieces=rock(0.3,false).breakApart(factory);
        assertEquals(2,pieces.size());
        Asteroid a=(Asteroid)pieces.get(0);
        Asteroid b=(Asteroid)pieces.get(1);
        assertTrue(a.isChild());
        assertTrue(b.isChild());
        assertEquals(0.3+Asteroid.SPLIT_ANGLE,a.getTheta(),1e-9);
        assertEquals(0.3-Asteroid.SPLIT_ANGLE,b.getTheta(),1e-9);
        assertEquals(250,a.getX(),1e-9);
        assertEquals(150,a.getY(),1e-9);
    }

    @Test
    void childrenDoNotSplitAgain(){
        assertTrue(rock(0,true).breakApart(factory).isEmpty());
    }

    @Test
    void bigAndSmallRocksAreWorthDifferentPoints(){
        assertEquals(Asteroid.POINTS,rock(0,false).getPoints());
        assertEquals(Asteroid.CHILD_POINTS,rock(0,true).getPoints());
    }

    @Test
    void childrenGetAShieldIfTheParentEverHadOne(){
        Asteroid parent=rock(0,false);
        parent.giveShield();
        parent.takeHit();
        assertFalse(parent.hasShield());
        for(Entity piece:parent.breakApart(factory)){
            assertTrue(piece.hasShield());
        }
    }

    @Test
    void childrenOfAPlainRockArePlain(){
        for(Entity piece:rock(0,false).breakApart(factory)){
            assertFalse(piece.hasShield());
            assertFalse(piece.isFast());
        }
    }
}
