package com.violettune.player;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
public class PlaybackService extends Service {
 static PlaybackService instance;
 MediaPlayer player; boolean ready=false; String title="",status="Ready"; MediaSession session;
 public void onCreate(){super.onCreate();instance=this;
 if(Build.VERSION.SDK_INT>=26)getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("music","Music playback",NotificationManager.IMPORTANCE_LOW));
 session=new MediaSession(this,"VioletTune");session.setCallback(new MediaSession.Callback(){public void onPlay(){if(ready&&!player.isPlaying())toggle();}public void onPause(){if(ready&&player.isPlaying())toggle();}public void onSeekTo(long p){seek((int)p);}public void onStop(){stopSelf();}});session.setActive(true);}
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){if(i==null){stopSelf();return START_NOT_STICKY;}String a=i.getAction();if("stop".equals(a)){stopSelf();return START_NOT_STICKY;}if("toggle".equals(a)){toggle();return START_NOT_STICKY;}if("load".equals(a)){title=i.getStringExtra("title");status="Loading";ready=false;startForeground(1,notification());if(player!=null)player.release();player=new MediaPlayer();try{player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);player.setDataSource(this,i.getData());player.setOnPreparedListener(p->{if(p!=player)return;ready=true;p.start();status="Playing";publish();});player.setOnCompletionListener(p->{status="Finished";publish();});player.setOnErrorListener((p,w,e)->{ready=false;status="Unable to play audio";publish();return true;});player.prepareAsync();}catch(Exception e){ready=false;status="Unable to open audio";publish();}}return START_NOT_STICKY;}
 void toggle(){if(!ready||player==null)return;if(player.isPlaying()){player.pause();status="Paused";}else{player.start();status="Playing";}publish();}
 void seek(int p){if(ready&&player!=null){player.seekTo(p);publish();}}
 boolean playing(){return ready&&player!=null&&player.isPlaying();}
 int position(){return ready?player.getCurrentPosition():0;} int duration(){return ready?Math.max(0,player.getDuration()):0;}
 PendingIntent action(String a,int n){return PendingIntent.getService(this,n,new Intent(this,PlaybackService.class).setAction(a),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 Notification notification(){Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"music"):new Notification.Builder(this);return b.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(title).setContentText(status).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).setVisibility(Notification.VISIBILITY_PUBLIC).setOngoing(playing()).addAction(playing()?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play,playing()?"Pause":"Play",action("toggle",1)).addAction(android.R.drawable.ic_menu_close_clear_cancel,"Stop",action("stop",2)).setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1)).build();}
 void publish(){session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,title).putLong(MediaMetadata.METADATA_KEY_DURATION,duration()).build());session.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_STOP).setState(playing()?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,position(),playing()?1:0).build());getSystemService(NotificationManager.class).notify(1,notification());}
 public void onDestroy(){instance=null;ready=false;if(player!=null)player.release();session.release();stopForeground(true);super.onDestroy();}
}