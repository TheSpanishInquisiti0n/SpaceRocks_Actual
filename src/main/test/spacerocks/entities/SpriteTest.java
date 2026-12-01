package spacerocks.entities;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import spacerocks.Pixels;

public class SpriteTest{
    @Test
    void longestSideMatchesTheSize(){
        Sprite wide=new Sprite(Ufo.SPRITE,40);
        assertEquals(40,wide.getWidth());
        assertTrue(wide.getHeight()<40);
        Sprite tall=new Sprite("/sprites/Null.png",30);
        assertEquals(30,tall.getHeight());
        assertTrue(tall.getWidth()<30);
    }

    @Test
    void emptyBorderGetsCroppedOff(){
        Sprite rock=new Sprite(Asteroid.SPRITE,30);
        assertTrue(Math.abs(rock.getWidth()-rock.getHeight())<=2);
    }

    @Test
    void missingFileThrows(){
        assertThrows(RuntimeException.class,()->new Sprite("/sprites/does_not_exist.png",10));
    }

    @Test
    void drawsCenteredOnThePosition(){
        BufferedImage img=Pixels.canvas();
        new Sprite(Bullet.SPRITE,20).draw(Pixels.pen(img),100,60,0);
        int[] box=Pixels.bounds(img);
        assertEquals(100,(box[0]+box[2])/2.0,1.5);
        assertEquals(60,(box[1]+box[3])/2.0,1.5);
    }

    @Test
    void tintTurnsWhiteIntoTheColorAndNullUndoesIt(){
        Sprite dot=new Sprite(Bullet.SPRITE,20);
        Color red=new Color(255,80,80);
        dot.setTint(red);
        BufferedImage tinted=Pixels.canvas();
        dot.draw(Pixels.pen(tinted),50,50,0);
        assertEquals(red.getRGB(),tinted.getRGB(50,50));
        dot.setTint(null);
        BufferedImage plain=Pixels.canvas();
        dot.draw(Pixels.pen(plain),50,50,0);
        assertEquals(Color.WHITE.getRGB(),plain.getRGB(50,50));
    }

    @Test
    void rotationTurnsTheDrawing(){
        BufferedImage flat=Pixels.canvas();
        BufferedImage turned=Pixels.canvas();
        new Sprite(Ufo.SPRITE,40).draw(Pixels.pen(flat),100,100,0);
        new Sprite(Ufo.SPRITE,40).draw(Pixels.pen(turned),100,100,Math.PI/2);
        int[] a=Pixels.bounds(flat);
        int[] b=Pixels.bounds(turned);
        assertTrue(a[2]-a[0]>a[3]-a[1]);
        assertTrue(b[3]-b[1]>b[2]-b[0]);
    }
}
