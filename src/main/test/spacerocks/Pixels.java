package spacerocks;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Pixels{
    public static BufferedImage canvas(){
        return new BufferedImage(GamePanel.WIDTH,GamePanel.HEIGHT,BufferedImage.TYPE_INT_ARGB);
    }

    public static Graphics2D pen(BufferedImage img){
        return img.createGraphics();
    }

    public static int lit(BufferedImage img){
        return lit(img,0,0,img.getWidth(),img.getHeight());
    }

    public static int lit(BufferedImage img,int x0,int y0,int x1,int y1){
        int count=0;
        for(int y=Math.max(0,y0);y<Math.min(img.getHeight(),y1);y++){
            for(int x=Math.max(0,x0);x<Math.min(img.getWidth(),x1);x++){
                if((img.getRGB(x,y)>>>24)>0){
                    count++;
                }
            }
        }
        return count;
    }

    public static int bright(BufferedImage img){
        int count=0;
        for(int y=0;y<img.getHeight();y++){
            for(int x=0;x<img.getWidth();x++){
                Color c=new Color(img.getRGB(x,y),true);
                if(c.getAlpha()>200&&c.getRed()>200&&c.getGreen()>200&&c.getBlue()>200){
                    count++;
                }
            }
        }
        return count;
    }

    public static int matching(BufferedImage img,Color color,int x0,int y0,int x1,int y1){
        int count=0;
        for(int y=Math.max(0,y0);y<Math.min(img.getHeight(),y1);y++){
            for(int x=Math.max(0,x0);x<Math.min(img.getWidth(),x1);x++){
                if((img.getRGB(x,y)|0xFF000000)==(color.getRGB()|0xFF000000)&&(img.getRGB(x,y)>>>24)>0){
                    count++;
                }
            }
        }
        return count;
    }

    public static int maxRed(BufferedImage img){
        int max=0;
        for(int y=0;y<img.getHeight();y++){
            for(int x=0;x<img.getWidth();x++){
                int argb=img.getRGB(x,y);
                if((argb>>>24)>=128){
                    max=Math.max(max,(argb>>16)&0xFF);
                }
            }
        }
        return max;
    }

    public static int[] bounds(BufferedImage img){
        int minX=img.getWidth(),minY=img.getHeight(),maxX=-1,maxY=-1;
        for(int y=0;y<img.getHeight();y++){
            for(int x=0;x<img.getWidth();x++){
                if((img.getRGB(x,y)>>>24)>0){
                    minX=Math.min(minX,x);
                    maxX=Math.max(maxX,x);
                    minY=Math.min(minY,y);
                    maxY=Math.max(maxY,y);
                }
            }
        }
        return new int[]{minX,minY,maxX,maxY};
    }

    public static boolean same(BufferedImage a,BufferedImage b){
        for(int y=0;y<a.getHeight();y++){
            for(int x=0;x<a.getWidth();x++){
                if(a.getRGB(x,y)!=b.getRGB(x,y)){
                    return false;
                }
            }
        }
        return true;
    }
}
