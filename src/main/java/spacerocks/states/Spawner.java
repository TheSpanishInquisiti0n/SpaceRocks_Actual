package spacerocks.states;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import spacerocks.SpaceRocks;
import spacerocks.entities.Enemy;
import spacerocks.entities.Entity;
import spacerocks.entities.EntityFactory;
import spacerocks.entities.PowerEffect;
import spacerocks.entities.ShieldEffect;
import spacerocks.entities.SpeedEffect;
import spacerocks.entities.TripleShotEffect;
import spacerocks.entities.Ufo;

public class Spawner{
    //start range of enemies
    public static final int START_MIN=2;
    public static final int START_MAX=5;
    //how enemies spawn more over time
    public static final int RAMP_START=120*SpaceRocks.FPS;
    public static final int RAMP_EVERY=30*SpaceRocks.FPS;
    //ufo delay and ufo chance to spawn
    public static final int UFO_START=20*SpaceRocks.FPS;
    public static final double UFO_CHANCE=0.5;
    //delay between enemy spawns
    public static final int MIN_DELAY=2*SpaceRocks.FPS;
    public static final int MAX_DELAY=4*SpaceRocks.FPS;
    public static final double SAFE_DISTANCE=150;
    //powerup stuff
    public static final int POWERUP_START=10*SpaceRocks.FPS;
    public static final int POWERUP_MIN_DELAY=20*SpaceRocks.FPS;
    public static final int POWERUP_MAX_DELAY=60*SpaceRocks.FPS;
    //chance enemy spawns with a powerup
    public static final double EFFECT_CHANCE=0.2;

    private final EntityFactory factory;
    private final Random random;
    private int countdown; //frames until next spawn
    private int powerUpCountdown=POWERUP_START; //same as above but for powers

    public Spawner(EntityFactory factory){
        this.factory=factory;
        this.random=factory.getRandom();
        countdown=nextDelay();
    }

    //responsible for saying how many more enemies than at the start
    //there should be on the screen at any given point
    private int extra(int frames){
        if(frames<RAMP_START){
            return 0;
        }
        return (frames-RAMP_START)/RAMP_EVERY;
    }

    public int minEnemies(int frames){
        return START_MIN+extra(frames);
    }

    public int maxEnemies(int frames){
        return START_MAX+extra(frames);
    }

    public List<Entity> update(int frames,int enemyCount,Entity player){
        List<Entity> out=new ArrayList<>();
        while(enemyCount+out.size()<minEnemies(frames)){
            out.add(makeEnemy(frames, player));
        }
        countdown--;
        if(countdown<=0){
            if(enemyCount+out.size()<maxEnemies(frames)){
                out.add(makeEnemy(frames,player));
            }
            countdown=nextDelay();
        }
        powerUpCountdown--;
        if(powerUpCountdown<=0){
            out.add(factory.createPowerUp(factory.randomDrop()));
            powerUpCountdown=POWERUP_MIN_DELAY+random.nextInt(POWERUP_MAX_DELAY-POWERUP_MIN_DELAY+1);
        }
        return out;
    }

    private Enemy makeEnemy(int frames,Entity player){
        Enemy enemy=pickEnemy(frames);
        //making sure we're not spawning too close to the player
        for(int tries=0;tries<10&&tooClose(enemy,player);tries++){
            enemy=pickEnemy(frames);
        }
        maybeGiveEffect(enemy);
        return enemy;
    }

    private void maybeGiveEffect(Enemy enemy){
        if(random.nextDouble()>=EFFECT_CHANCE){
            return;
        }
        List<PowerEffect> options=new ArrayList<>(List.of(new ShieldEffect(),new SpeedEffect()));
        if(enemy instanceof Ufo){
            options.add(new TripleShotEffect());
        }
        options.get(random.nextInt(options.size())).apply(enemy);
    }

    private Enemy pickEnemy(int frames){
        if(frames>=UFO_START&&random.nextDouble()<UFO_CHANCE){
            return factory.createUfo();
        }
        return factory.createAsteroid();
    }

    private boolean tooClose(Entity a,Entity b){
        return Math.hypot(a.getX()-b.getX(),a.getY()-b.getY())<SAFE_DISTANCE;
    }

    private int nextDelay(){
        return MIN_DELAY+random.nextInt(MAX_DELAY-MIN_DELAY+1);
    }
}