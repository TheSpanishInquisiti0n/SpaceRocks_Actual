package spacerocks.states;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.entities.Asteroid;
import spacerocks.entities.Enemy;
import spacerocks.entities.Entity;
import spacerocks.entities.EntityFactory;
import spacerocks.entities.Player;
import spacerocks.entities.PowerUp;
import spacerocks.entities.SpeedEffect;
import spacerocks.entities.Ufo;

public class SpawnerTest{
    private final EntityFactory factory=new EntityFactory(new Random(6));
    private final Spawner spawner=new Spawner(factory);
    private final Player player=new Player();

    private List<Enemy> enemies(List<Entity> spawned){
        List<Enemy> out=new ArrayList<>();
        for(Entity e:spawned){
            if(e instanceof Enemy enemy){
                out.add(enemy);
            }
        }
        return out;
    }

    @Test
    void boundsStayPutThenGrowEveryThirtySeconds(){
        assertEquals(Spawner.START_MIN,spawner.minEnemies(0));
        assertEquals(Spawner.START_MAX,spawner.maxEnemies(0));
        assertEquals(Spawner.START_MIN,spawner.minEnemies(Spawner.RAMP_START-1));
        assertEquals(Spawner.START_MIN+1,spawner.minEnemies(Spawner.RAMP_START+Spawner.RAMP_EVERY));
        assertEquals(Spawner.START_MAX+3,spawner.maxEnemies(Spawner.RAMP_START+3*Spawner.RAMP_EVERY));
    }

    @Test
    void emptyScreenFillsToTheMinimumRightAway(){
        assertEquals(Spawner.START_MIN,enemies(spawner.update(1,0,player)).size());
    }

    @Test
    void extraEnemiesComeOnATwoToFourSecondTimer(){
        List<Integer> spawnFrames=new ArrayList<>();
        for(int frame=1;frame<=Spawner.MAX_DELAY*6;frame++){
            if(!enemies(spawner.update(frame,Spawner.START_MIN,player)).isEmpty()){
                spawnFrames.add(frame);
            }
        }
        assertTrue(spawnFrames.size()>=5);
        int first=spawnFrames.get(0);
        assertTrue(first>=Spawner.MIN_DELAY&&first<=Spawner.MAX_DELAY);
        for(int i=1;i<spawnFrames.size();i++){
            int gap=spawnFrames.get(i)-spawnFrames.get(i-1);
            assertTrue(gap>=Spawner.MIN_DELAY&&gap<=Spawner.MAX_DELAY);
        }
    }

    @Test
    void nothingSpawnsAtTheMaximum(){
        for(int frame=1;frame<=Spawner.MAX_DELAY*4;frame++){
            assertTrue(enemies(spawner.update(frame,Spawner.START_MAX,player)).isEmpty());
        }
    }

    @Test
    void onlyAsteroidsBeforeUfosAreAllowed(){
        for(int frame=1;frame<Spawner.UFO_START;frame++){
            for(Enemy e:enemies(spawner.update(frame,0,player))){
                assertInstanceOf(Asteroid.class,e);
            }
        }
    }

    @Test
    void ufosShowUpOnceTheyreAllowed(){
        int ufos=0;
        for(int i=0;i<200;i++){
            for(Enemy e:enemies(spawner.update(Spawner.UFO_START,0,player))){
                if(e instanceof Ufo){
                    ufos++;
                }
            }
        }
        assertTrue(ufos>0);
    }

    @Test
    void neverSpawnsRightNextToThePlayer(){
        Player nearEdge=new Player(new Entity.Builder().sprite(Player.SPRITE).position(5,300));
        for(int frame=1;frame<=500;frame++){
            for(Enemy e:enemies(spawner.update(frame,0,nearEdge))){
                assertTrue(Math.hypot(e.getX()-nearEdge.getX(),e.getY()-nearEdge.getY())>=Spawner.SAFE_DISTANCE);
            }
        }
    }

    @Test
    void powerUpsStartOnTimeThenDropEveryTwentyToSixtySeconds(){
        List<Integer> dropFrames=new ArrayList<>();
        for(int frame=1;frame<=Spawner.POWERUP_START+Spawner.POWERUP_MAX_DELAY*5;frame++){
            for(Entity e:spawner.update(frame,1000,player)){
                if(e instanceof PowerUp p){
                    dropFrames.add(frame);
                    assertFalse(p.getEffect() instanceof SpeedEffect);
                }
            }
        }
        assertEquals(Spawner.POWERUP_START,(int)dropFrames.get(0));
        assertTrue(dropFrames.size()>=5);
        for(int i=1;i<dropFrames.size();i++){
            int gap=dropFrames.get(i)-dropFrames.get(i-1);
            assertTrue(gap>=Spawner.POWERUP_MIN_DELAY&&gap<=Spawner.POWERUP_MAX_DELAY);
        }
    }

    @Test
    void someEnemiesSpawnHoldingAnEffect(){
        int total=0;
        int withEffect=0;
        for(int i=0;i<2000;i++){
            for(Enemy e:enemies(spawner.update(Spawner.UFO_START,0,player))){
                total++;
                boolean triple=e.shoot(factory).size()==3;
                if(e.hasShield()||e.isFast()||triple){
                    withEffect++;
                }
                if(e instanceof Asteroid){
                    assertFalse(triple);
                }
            }
        }
        double share=(double)withEffect/total;
        assertTrue(share>Spawner.EFFECT_CHANCE*0.5&&share<Spawner.EFFECT_CHANCE*1.5);
    }
}
