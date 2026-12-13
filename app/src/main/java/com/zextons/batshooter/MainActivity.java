package com.zextons.batshooter;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.*;
import android.media.*;
import java.util.*;
public class MainActivity extends Activity {
 Game game;
 @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(5894); game=new Game(this);setContentView(game);}
 @Override public void onPause(){super.onPause();game.paused=true;}
 @Override public void onDestroy(){game.tone.release();super.onDestroy();}
 class Bat {float x,y,v,phase; Bat(float x,float y,float v,float phase){this.x=x;this.y=y;this.v=v;this.phase=phase;}}
 class Game extends View {
 Paint p=new Paint(3); Random r=new Random(); ArrayList<Bat> bats=new ArrayList<>(); SharedPreferences prefs; ToneGenerator tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);
 int level,coins,best,score,kills,hp,ammo,weapon; boolean paused=true,started=false,over=false,won=false; long last; float spawn,flash,fx,fy; float w,h; 
 Game(Context c){super(c);prefs=c.getSharedPreferences("progress",0);level=prefs.getInt("level",1);coins=prefs.getInt("coins",0);best=prefs.getInt("best",0);weapon=prefs.getInt("weapon",0);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
 void save(){prefs.edit().putInt("level",level).putInt("coins",coins).putInt("best",best).putInt("weapon",weapon).apply();}
 void start(){bats.clear();kills=0;hp=5;ammo=12;spawn=0;over=false;won=false;started=true;paused=false;last=0;invalidate();}
 int target(){return 8+level*2;}
 void text(Canvas c,String s,float x,float y,float size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));c.drawText(s,x,y,p);}
 void button(Canvas c,String s,float x,float y,float width){p.setColor(0xff315e57);c.drawRoundRect(x,y,x+width,y+52,14,14,p);text(c,s,x+14,y+34,22,Color.WHITE);}
 @Override protected void onDraw(Canvas actual){super.onDraw(actual);w=960;h=540;actual.save();actual.scale(getWidth()/w,getHeight()/h);Canvas c=actual;long now=android.os.SystemClock.uptimeMillis();float dt=last==0?0:Math.min(.05f,(now-last)/1000f);last=now;
 p.setShader(new LinearGradient(0,0,0,h,new int[]{0xff10152e,0xff32465b,0xff132e2c},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);p.setColor(0xfff4e7bb);c.drawCircle(790,110,62,p);
 for(int i=0;i<65;i++){p.setColor(0xffa1afc7);c.drawCircle((i*137)%950,45+(i*83)%280,1.5f,p);}for(int i=0;i<17;i++){float x=i*63; p.setColor(0xff10232b);c.drawRect(x+20,360,x+28,540,p);Path t=new Path();t.moveTo(x-25,465);t.lineTo(x+24,280+(i%3)*25);t.lineTo(x+73,465);t.close();c.drawPath(t,p);}
 if(started&&!paused&&!over&&!won){spawn-=dt;if(spawn<=0&&kills+bats.size()<target()){float y=110+r.nextFloat()*300; bats.add(new Bat(-45,y,95+level*3+r.nextInt(65),r.nextFloat()*6));spawn=Math.max(.22f,1.2f-level*.008f);}Iterator<Bat> it=bats.iterator();while(it.hasNext()){Bat b=it.next();b.x+=b.v*dt;b.phase+=dt*5;b.y+=(float)Math.sin(b.phase)*dt*35;if(b.x>1010){it.remove();hp--;}}if(hp<=0){over=true;best=Math.max(best,score);save();}if(kills>=target()){won=true;coins+=20;best=Math.max(best,score);save();}}
 for(Bat b:bats){float flap=(float)Math.sin(b.phase*2)*18; p.setColor(0xff090e19);Path wing=new Path();wing.moveTo(b.x,b.y);wing.quadTo(b.x-20,b.y-38+flap,b.x-55,b.y-12+flap);wing.lineTo(b.x-35,b.y+12);wing.quadTo(b.x-22,b.y-2,b.x-10,b.y+15);wing.lineTo(b.x+10,b.y+15);wing.quadTo(b.x+22,b.y-2,b.x+35,b.y+12);wing.lineTo(b.x+55,b.y-12+flap);wing.quadTo(b.x+20,b.y-38+flap,b.x,b.y);c.drawPath(wing,p);c.drawOval(b.x-12,b.y-18,b.x+12,b.y+19,p);p.setColor(0xffffcb66);c.drawCircle(b.x-5,b.y-5,2,p);c.drawCircle(b.x+5,b.y-5,2,p);}
 text(c,"LEVEL "+level+"/100   SCORE "+score+"   BEST "+best,20,32,24,Color.WHITE);text(c,"HEALTH "+Math.max(0,hp)+"   AMMO "+ammo+"   COINS "+coins,20,62,22,0xffe8d69d);button(c,"PAUSE",840,12,108);button(c,"RELOAD",810,475,140);text(c,kills+" / "+target()+" bats",24,510,24,Color.WHITE);
 if(flash>0){flash-=dt;p.setColor(0xfffce59a);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(fx,fy,24,p);c.drawLine(fx-32,fy,fx+32,fy,p);c.drawLine(fx,fy-32,fx,fy+32,p);p.setStyle(Paint.Style.FILL);}
 if(!started||paused||over||won){p.setColor(0xdd101827);c.drawRoundRect(235,125,725,450,24,24,p);String title=!started?"BAT SHOOTER":over?"TRY AGAIN":won?(level==100?"ALL LEVELS COMPLETE":"LEVEL COMPLETE"):"PAUSED";text(c,title,270,187,38,Color.WHITE);text(c,"Tap flying bats. Reload when empty.",270,230,22,0xffb9d5d2);button(c,!started?"PLAY":over?"RETRY":won?(level==100?"REPLAY":"NEXT LEVEL"):"RESUME",270,265,410);button(c,weapon==1?"WIDE AIM EQUIPPED":"UPGRADE AIM - 100 COINS",270,335,410);text(c,"Progress saved on this device",270,425,18,0xffb9d5d2);}
 actual.restore();postInvalidateOnAnimation();}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;float x=e.getX()*960/getWidth(),y=e.getY()*540/getHeight();if(!started||paused||over||won){if(x>=270&&x<=680&&y>=335&&y<=387){if(weapon==0&&coins>=100){coins-=100;weapon=1;save();}return true;}if(x>=270&&x<=680&&y>=265&&y<=317){if(won){level=Math.min(100,level+1);save();start();}else if(over||!started)start();else paused=false;}return true;}if(x>840&&y<65){paused=true;return true;}if(x>810&&y>475){ammo=12;tone.startTone(ToneGenerator.TONE_PROP_ACK,90);return true;}if(ammo<=0){tone.startTone(ToneGenerator.TONE_PROP_NACK,100);return true;}ammo--;flash=.2f;fx=x;fy=y;tone.startTone(ToneGenerator.TONE_PROP_BEEP,65);for(int i=bats.size()-1;i>=0;i--){Bat b=bats.get(i);if(Math.abs(x-b.x)<(weapon==1?80:55)&&Math.abs(y-b.y)<(weapon==1?55:32)){bats.remove(i);kills++;score+=10;coins+=2;best=Math.max(best,score);save();tone.startTone(ToneGenerator.TONE_PROP_ACK,100);break;}}return true;}
 }
}
