import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import javax.imageio.ImageIO;
public class ProductionAssets {
 static String root="";
 static void save(BufferedImage b,String path)throws Exception{File f=new File(root+path);f.getParentFile().mkdirs();ImageIO.write(b,"png",f);}
 public static void main(String[] args)throws Exception {
 BufferedImage b=new BufferedImage(480,480,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(ImageIO.read(new File(root+"artwork/panel-source.png")),0,0,480,480,null);save(b,"watchface/src/main/res/drawable-nodpi/panel.png");save(b,"bridge/src/main/res/drawable-nodpi/panel.png");
 BufferedImage[] leds=new BufferedImage[3];
 for(int i=0;i<3;i++){BufferedImage led=new BufferedImage(104,72,BufferedImage.TYPE_INT_ARGB);Graphics2D l=led.createGraphics();l.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);Color bright=new Color[]{new Color(255,32,21),new Color(255,214,24),new Color(33,255,86)}[i];for(int j=12;j>0;j--){l.setColor(new Color(bright.getRed(),bright.getGreen(),bright.getBlue(),8));l.fillRoundRect(12-j,12-j,80+j*2,42+j*2,14,14);}l.setPaint(new GradientPaint(12,12,bright.darker(),12,54,bright.darker().darker()));l.fillRoundRect(12,12,80,42,8,8);l.setPaint(new RadialGradientPaint(new Point2D.Float(52,30),43,new float[]{0,0.35f,1},new Color[]{new Color(255,255,165,240),new Color(bright.getRed(),bright.getGreen(),bright.getBlue(),235),new Color(bright.getRed(),bright.getGreen(),bright.getBlue(),0)}));l.fillRoundRect(12,12,80,42,8,8);for(int x=16;x<88;x+=4)for(int y=16;y<52;y+=4){l.setColor(new Color(255,255,255,70));l.fillOval(x,y,2,2);}save(led,"watchface/src/main/res/drawable-nodpi/led_"+new String[]{"red","yellow","green"}[i]+".png");save(led,"bridge/src/main/res/drawable-nodpi/led_"+new String[]{"red","yellow","green"}[i]+".png");l.dispose();leds[i]=led;}
 Font f=Font.createFont(Font.TRUETYPE_FONT,new File(root+"watchface/src/main/res/font/dotmatrix.ttf"));g.setColor(new Color(9,28,2));g.setFont(f.deriveFont(50f));center(g,"CONVALIDARE",237);g.setFont(f.deriveFont(104f));center(g,"13:45",318);g.setFont(f.deriveFont(44f));center(g,"18-12-2026",363);save(b,"anteprima-spento.png");g.drawImage(leds[0],68,104,null);save(b,"watchface/src/main/res/drawable-nodpi/preview.png");save(b,"anteprima-quadrante.png");g.dispose();
 }
 static void center(Graphics2D g,String s,int y){g.drawString(s,(480-g.getFontMetrics().stringWidth(s))/2,y);}
}

