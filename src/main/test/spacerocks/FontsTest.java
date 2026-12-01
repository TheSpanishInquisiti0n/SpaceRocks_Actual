package spacerocks;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class FontsTest{
    @Test
    void loadsTheRealFontsInsteadOfTheBackup(){
        assertNotEquals("Monospaced",Fonts.HYPERSPACE.getFamily());
        assertNotEquals("Monospaced",Fonts.HYPERSPACE_BOLD.getFamily());
    }

    @Test
    void drawCenteredCentersTheText(){
        BufferedImage img=Pixels.canvas();
        Graphics2D g=Pixels.pen(img);
        g.setFont(Fonts.HYPERSPACE.deriveFont(30f));
        Fonts.drawCentered(g,"SPACE ROCKS",300);
        int[] box=Pixels.bounds(img);
        assertEquals(GamePanel.WIDTH/2.0,(box[0]+box[2])/2.0,3);
        assertTrue(box[3]<=302);
    }
}
