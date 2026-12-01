package spacerocks.entities;

import java.awt.image.BufferedImage;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;

public class PowerUpTest{
    private PowerUp pickup(PowerEffect effect){
        return new PowerUp(new Entity.Builder().sprite(PowerUp.SPRITE).size(PowerUp.SIZE).position(100,100),effect);
    }

    @Test
    void touchingItAppliesTheEffectAndUsesItUp(){
        PowerUp p=pickup(new ShieldEffect());
        Asteroid rock=new Asteroid(new Entity.Builder().sprite(Asteroid.SPRITE),new Random(1),false);
        p.doPower(rock);
        assertTrue(rock.hasShield());
        assertFalse(p.isAlive());
    }

    @Test
    void drawnInItsEffectsColor(){
        BufferedImage img=Pixels.canvas();
        pickup(new ShieldEffect()).draw(Pixels.pen(img));
        assertTrue(Pixels.lit(img)>0);
        assertTrue(Pixels.maxRed(img)<=ShieldEffect.COLOR.getRed()+10);
    }

    @Test
    void keepsItsColorWhenRefreshed(){
        PowerUp p=pickup(new TripleShotEffect());
        p.refreshTint();
        BufferedImage img=Pixels.canvas();
        p.draw(Pixels.pen(img));
        assertTrue(Pixels.matching(img,TripleShotEffect.COLOR,0,0,200,200)>0);
    }

    @Test
    void holdsItsEffect(){
        PowerEffect effect=new TeleportEffect(new Random(1));
        assertSame(effect,pickup(effect).getEffect());
    }

    @Test
    void wrapsButCannotBeShot(){
        PowerUp p=pickup(new ShieldEffect());
        assertTrue(p.willWrap());
        assertFalse(p.canBeHit());
    }
}
