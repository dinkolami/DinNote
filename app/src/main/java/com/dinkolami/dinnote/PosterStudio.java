package com.dinkolami.dinnote;
import android.graphics.*;
import android.text.*;
import android.text.style.*;
import java.io.OutputStream;
public final class PosterStudio {
 private PosterStudio(){}
 public static final int SQUARE=1080, PORTRAIT=1350, STORY=1920;
 private static void line(Canvas c,Paint p,float x,float y,float x2,float y2){c.drawLine(x,y,x2,y2,p);}
 private static void diamond(Canvas c,Paint p,float x,float y,float r){Path path=new Path();path.moveTo(x,y-r);path.lineTo(x+r,y);path.lineTo(x,y+r);path.lineTo(x-r,y);path.close();c.drawPath(path,p);}
 private static void flower(Canvas c,Paint p,float x,float y,float r){for(int i=0;i<5;i++){double a=i*Math.PI*2/5;c.drawCircle(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,r*.65f,p);}c.drawCircle(x,y,r*.4f,p);}
 public static Bitmap render(String text,Bitmap background,int height,int ink,int paper,int margin,float fontSize){
  if(height!=SQUARE&&height!=PORTRAIT&&height!=STORY)throw new IllegalArgumentException("Poster size");
  int scheme=paper==0xffffedf0?1:paper==0xff174d3a?2:paper==0xffffffff?3:0;
  int accent=scheme==1?0xffbd8596:scheme==3?0xff9ca9a3:0xffc3a35d;
  Bitmap result=Bitmap.createBitmap(1080,height,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(result);c.drawColor(paper);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  if(background!=null){float scale=Math.max(1080f/background.getWidth(),height/(float)background.getHeight());float w=background.getWidth()*scale,h=background.getHeight()*scale;c.drawBitmap(background,null,new RectF((1080-w)/2,(height-h)/2,(1080+w)/2,(height+h)/2),p);p.setColor((paper&0xffffff)|0x99000000);c.drawRoundRect(new RectF(55,55,1025,height-55),24,24,p);}
  p.setColor(accent);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(scheme==3?2:4);c.drawRoundRect(new RectF(30,30,1050,height-30),scheme==1?36:10,scheme==1?36:10,p);
  if(scheme!=3){p.setStrokeWidth(1.5f);c.drawRoundRect(new RectF(44,44,1036,height-44),12,12,p);}
  p.setStyle(Paint.Style.FILL);
  for(float x:new float[]{62,1018})for(float y:new float[]{62,height-62}){if(scheme==1)flower(c,p,x,y,13);else if(scheme!=3)diamond(c,p,x,y,12);}
  margin=Math.max(90,Math.min(400,margin));
  String value=text==null?"":text.trim();int split=value.indexOf('\n');String heading=split<0?value:value.substring(0,split).trim();String body=split<0?"":value.substring(split+1).trim();
  if(heading.length()>100){body=value;heading="";}
  TextPaint tp=new TextPaint(Paint.ANTI_ALIAS_FLAG);tp.setColor(ink);tp.setTypeface(Typeface.create(scheme==0||scheme==2?"serif":"sans-serif",Typeface.NORMAL));
  TextPaint hp=new TextPaint(tp);hp.setTypeface(Typeface.create(scheme==0||scheme==2?"serif":"sans-serif",Typeface.BOLD));
  StaticLayout title,content;float size=Math.max(16,Math.min(120,fontSize));int gap=heading.isEmpty()||body.isEmpty()?0:48;
  while(true){tp.setTextSize(size);hp.setTextSize(size*1.38f);title=layout(heading,hp,1080-2*margin);content=layout(body,tp,1080-2*margin);int total=(heading.isEmpty()?0:title.getHeight())+(body.isEmpty()?0:content.getHeight())+gap;if(total<=height-2*margin)break;if(size<=16){result.recycle();throw new IllegalArgumentException("Teks terlalu panjang untuk satu poster");}size=Math.max(16,size-2);}
  float y=(height-(heading.isEmpty()?0:title.getHeight())-(body.isEmpty()?0:content.getHeight())-gap)/2f;
  if(!heading.isEmpty()){c.save();c.translate(margin,y);title.draw(c);c.restore();y+=title.getHeight();}
  if(gap>0){p.setColor(accent);p.setStrokeWidth(2);float mid=y+gap/2f;line(c,p,320,mid,510,mid);line(c,p,570,mid,760,mid);if(scheme==1)flower(c,p,540,mid,8);else diamond(c,p,540,mid,9);y+=gap;}
  if(!body.isEmpty()){c.save();c.translate(margin,y);content.draw(c);c.restore();}
  return result;
 }
 private static StaticLayout layout(String value,TextPaint paint,int width){return StaticLayout.Builder.obtain(value,0,value.length(),paint,width).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR).setLineSpacing(0,1.18f).setIncludePad(true).build();}
 public static boolean exportPng(Bitmap poster,OutputStream destination){return poster.compress(Bitmap.CompressFormat.PNG,100,destination);}
}
