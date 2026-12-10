package com.violettune.player;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.*;
import android.view.*;
import android.provider.OpenableColumns;
import android.database.Cursor;
public class MainActivity extends Activity {
 MediaPlayer player; TextView title,status,clock; Button toggle; SeekBar seek; Handler handler=new Handler(); boolean dragging=false,ready=false;
 int violet=0xffa78bfa;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 String time(int ms){return String.format(java.util.Locale.US,"%d:%02d",ms/60000,(ms/1000)%60);}
 Runnable tick=new Runnable(){public void run(){if(player!=null&&ready&&!dragging){try{seek.setProgress(player.getCurrentPosition());clock.setText(time(player.getCurrentPosition())+" / "+time(player.getDuration()));}catch(Exception e){}}handler.postDelayed(this,500);}};
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 GradientDrawable bg(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(18));return d;}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff30234b));return b;}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff101014);getWindow().setNavigationBarColor(0xff101014);
 ScrollView scroll=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(24),dp(22),dp(24));root.setBackgroundColor(0xff101014);scroll.setFillViewport(true);scroll.addView(root);setContentView(scroll);
 root.addView(label("VioletTune",32,Color.WHITE));root.addView(label("YOUR MUSIC  /  0.2",12,violet));
 TextView art=label("♫",88,violet);art.setGravity(Gravity.CENTER);art.setBackground(bg(0xff241b38));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(220));ap.setMargins(0,dp(24),0,dp(20));root.addView(art,ap);
 title=label("Choose a track",24,Color.WHITE);root.addView(title);status=label("Ready to listen",14,0xffb5b2bf);root.addView(status);
 seek=new SeekBar(this);seek.setEnabled(false);seek.setProgressTintList(android.content.res.ColorStateList.valueOf(violet));root.addView(seek);clock=label("0:00 / 0:00",12,0xffb5b2bf);root.addView(clock);
 seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){dragging=true;}public void onStopTrackingTouch(SeekBar s){if(ready&&player!=null)player.seekTo(s.getProgress());dragging=false;}public void onProgressChanged(SeekBar s,int p,boolean u){}});
 toggle=button("Play");toggle.setEnabled(false);root.addView(toggle);toggle.setOnClickListener(v->{if(!ready||player==null)return;if(player.isPlaying()){player.pause();toggle.setText("Play");status.setText("Paused");}else{player.start();toggle.setText("Pause");status.setText("Playing");}});
 Button pick=button("Browse local music");root.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 Button online=button("Open online audio URL");root.addView(online);online.setOnClickListener(v->{EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);input.setHint("https://…");new AlertDialog.Builder(this).setTitle("Stream direct audio").setMessage("Enter an HTTPS audio file or compatible stream URL. YouTube page links are not supported.").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Play",(d,w)->{Uri u=Uri.parse(input.getText().toString().trim());if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null){Toast.makeText(this,"Enter a valid HTTPS URL",Toast.LENGTH_SHORT).show();return;}load(u,"Online audio");}).show();});handler.post(tick);}
 void load(Uri uri,String name){ready=false;toggle.setEnabled(false);seek.setEnabled(false);seek.setProgress(0);clock.setText("0:00 / 0:00");if(player!=null)player.release();player=null;title.setText(name);status.setText("Loading…");toggle.setText("Play");try{player=new MediaPlayer();player.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build());player.setDataSource(this,uri);player.setOnPreparedListener(p->{if(p!=player)return;ready=true;seek.setMax(Math.max(0,p.getDuration()));seek.setEnabled(p.getDuration()>0);toggle.setEnabled(true);p.start();toggle.setText("Pause");status.setText("Playing");});player.setOnCompletionListener(p->{toggle.setText("Play");status.setText("Finished");});player.setOnErrorListener((p,w,e)->{ready=false;toggle.setEnabled(false);seek.setEnabled(false);status.setText("Unable to play this audio");return true;});player.prepareAsync();}catch(Exception e){if(player!=null)player.release();player=null;status.setText("Unable to open audio");}}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r!=1||c!=RESULT_OK||d==null||d.getData()==null)return;Uri uri=d.getData();String name="Selected track";try(Cursor cur=getContentResolver().query(uri,null,null,null,null)){if(cur!=null&&cur.moveToFirst()){int ix=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)name=cur.getString(ix);}}catch(Exception e){}load(uri,name);}
 protected void onDestroy(){handler.removeCallbacks(tick);if(player!=null)player.release();super.onDestroy();}
}