package com.violettune.player;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.*;
import android.view.*;
import android.provider.OpenableColumns;
import android.database.Cursor;
public class MainActivity extends Activity {
 MediaPlayer player; TextView title; Button toggle; SeekBar seek; android.os.Handler handler=new android.os.Handler(); boolean dragging=false;
 Runnable tick=new Runnable(){public void run(){if(player!=null&&!dragging){try{seek.setProgress(player.getCurrentPosition());}catch(Exception e){}} handler.postDelayed(this,500);}};
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(32,48,32,32);root.setBackgroundColor(Color.BLACK);setContentView(root);
 TextView heading=new TextView(this);heading.setText("VioletTune");heading.setTextColor(Color.WHITE);heading.setTextSize(34);root.addView(heading);
 TextView subtitle=new TextView(this);subtitle.setText("Local music • Android preview");subtitle.setTextColor(0xff8e8e93);root.addView(subtitle);
 Button pick=new Button(this);pick.setText("Choose audio file");root.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 title=new TextView(this);title.setText("No track selected");title.setTextColor(Color.WHITE);title.setTextSize(22);root.addView(title);
 seek=new SeekBar(this);root.addView(seek);seek.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff8b5cf6));seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){dragging=true;}public void onStopTrackingTouch(SeekBar s){if(player!=null)player.seekTo(s.getProgress());dragging=false;}public void onProgressChanged(SeekBar s,int p,boolean u){}});
 toggle=new Button(this);toggle.setText("Play");toggle.setEnabled(false);root.addView(toggle);toggle.setOnClickListener(v->{if(player==null)return;if(player.isPlaying()){player.pause();toggle.setText("Play");}else{player.start();toggle.setText("Pause");}});handler.post(tick);}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r!=1||c!=RESULT_OK||d==null||d.getData()==null)return;Uri uri=d.getData();if(player!=null)player.release();player=null;toggle.setEnabled(false);try{player=new MediaPlayer();player.setDataSource(this,uri);player.setOnPreparedListener(p->{seek.setMax(p.getDuration());toggle.setEnabled(true);p.start();toggle.setText("Pause");});player.setOnCompletionListener(p->toggle.setText("Play"));player.setOnErrorListener((p,w,e)->{toggle.setEnabled(false);title.setText("Unable to play audio");return true;});String name="Selected track";try(Cursor cur=getContentResolver().query(uri,null,null,null,null)){if(cur!=null&&cur.moveToFirst()){int ix=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)name=cur.getString(ix);}}title.setText(name);player.prepareAsync();}catch(Exception e){if(player!=null)player.release();player=null;title.setText("Unable to open audio");}}
 protected void onDestroy(){handler.removeCallbacks(tick);if(player!=null)player.release();super.onDestroy();}
}