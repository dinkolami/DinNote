package com.dinkolami.dinnote;
import android.graphics.*;
import android.text.*;
import android.os.Build;
import java.io.OutputStream;
public final class PosterStudio {
 private PosterStudio(){}
 public static final int SQUARE=1080, PORTRAIT=1350, STORY=1920;
 public static Bitmap render(String text, Bitmap background,int height,int ink,int paper,int margin,float fontSize){
  if(height!=SQUARE&&height!=PORTRAIT&&height!=STORY)throw new IllegalArgumentException("Poster size");
  Bitmap result=Bitmap.createBitmap(1080,height,Bitmap.Config.ARGB_8888);
  Canvas canvas=new Canvas(result);canvas.drawColor(paper);
  if(background!=null){float scale=Math.max(1080f/background.getWidth(),height/(float)background.getHeight());float w=background.getWidth()*scale,h=background.getHeight()*scale;canvas.drawBitmap(background,null,new RectF((1080-w)/2,(height-h)/2,(1080+w)/2,(height+h)/2),new Paint(Paint.FILTER_BITMAP_FLAG));}
  margin=Math.max(24,Math.min(400,margin));TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG);paint.setColor(ink);paint.setTextSize(Math.max(16,Math.min(120,fontSize)));
  String value=text==null?"":text;StaticLayout layout;
  do{layout=StaticLayout.Builder.obtain(value,0,value.length(),paint,1080-2*margin).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR).setLineSpacing(0,1.15f).setIncludePad(true).build();if(layout.getHeight()<=height-2*margin)break;paint.setTextSize(paint.getTextSize()-2);}while(paint.getTextSize()>=16);
  if(layout.getHeight()>height-2*margin){result.recycle();throw new IllegalArgumentException("Teks terlalu panjang untuk satu poster");}
  canvas.save();canvas.translate(margin,(height-layout.getHeight())/2f);layout.draw(canvas);canvas.restore();return result;
 }
 public static boolean exportPng(Bitmap poster,OutputStream destination){return poster.compress(Bitmap.CompressFormat.PNG,100,destination);}
}
