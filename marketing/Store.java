import java.awt.*;
import java.awt.image.*;
import java.awt.geom.*;
import java.io.*;
import javax.imageio.*;
class Store {
 static Color violet=new Color(0x5142ac),ink=new Color(0x181815),cream=new Color(0xfffdef),yellow=new Color(0xffea32),deep=new Color(0x30236d);
 static BufferedImage im; static Graphics2D g; static Font dm;
 static void start(int w,int h,Color c){im=new BufferedImage(w,h,w==512?2:1);g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.setColor(c);g.fillRect(0,0,w,h);}
 static void save(String n)throws Exception{g.dispose();ImageIO.write(im,"png",new File("build/"+n+".png"));}
 static void mark(int x,int y,int size){
 Graphics2D a=(Graphics2D)g.create(); a.translate(x,y);a.scale(size/100.,size/100.);
 for(int j=0;j<4;j++){a.setStroke(new BasicStroke(j%2==0?12:8,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));a.setColor(j%2==0?ink:j==1?cream:yellow);
 if(j<2){a.drawPolyline(new int[]{18,69,69},new int[]{31,31,82},3);a.drawPolyline(new int[]{31,31,82},new int[]{18,69,69},3);}
 else for(int i=0;i<3;i++)a.drawLine(30+i*16,70-i*16,37+i*16,63-i*16);}
 a.dispose();}
 static void label(String s,int x,int y,int size,Color c,boolean bold){g.setFont(dm.deriveFont(bold?Font.BOLD:Font.PLAIN,(float)size));g.setColor(c);int w=g.getFontMetrics().stringWidth(s);if(x<0)x=(im.getWidth()-w)/2;if(x<0||x+w>im.getWidth())throw new Error(s);g.drawString(s,x,y);}
 static void corners(int x,int y,int w,int h,int len,int stroke,Color c){g.setColor(c);g.setStroke(new BasicStroke(stroke));for(int i:new int[]{0,1})for(int j:new int[]{0,1}){int a=x+w*i,b=y+h*j;g.drawPolyline(new int[]{a+(1-i*2)*len,a,a},new int[]{b,b,b+(1-j*2)*len},3);}}
 public static void main(String[]args)throws Exception{
 dm=Font.createFont(0,new File("../android/app/src/main/res/font/dm_sans.ttf"));
 start(512,512,violet);mark(0,0,512);save("icon");
 start(1024,500,violet);g.setColor(deep);g.fillOval(585,-100,700,700);
 mark(52,86,94);label("PixelHem",157,160,78,cream,true);
 label("Resize photos and",70,240,48,cream,true);label("signatures offline.",70,298,48,yellow,true);
 label("Open source. No ads. No tracking.",72,382,30,cream,false);
 g.drawImage(ImageIO.read(new File("source/portrait.png")),655,65,296,370,null);corners(655,65,296,370,40,10,yellow);save("feature");
 String[][] rows={{"home","Resize offline","Open source. No ads."},{"limits","Set exact limits","No tracking. No data collection."},{"crop","Adjust the crop","No permission prompts."},{"preview","Check the result","Save a copy. Keep the original."}};
 int i=0;for(String[] r:rows){i++;Color bg=i%2==1?violet:deep;start(1080,1920,bg);
 g.setColor(i%2==1?deep:violet);g.fillOval(-340,810,1760,1760);
 label(r[1],-1,162,96,yellow,true);label(r[2],-1,255,49,cream,false);
 BufferedImage shot=ImageIO.read(new File("source/phone/"+r[0]+".png"));
 g.setColor(ink);g.fillRoundRect(187,348,706,1542,65,65);g.drawImage(shot,198,359,684,1520,null);
 corners(180,341,720,1556,66,12,yellow);save("0"+i+"-"+r[0]);}
 }}
