package com.luxhome.phiendich;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.util.Locale;
public final class SpeechOutput implements AutoCloseable {
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final TextToSpeech tts;
 private volatile boolean ready;
 private long sequence;
 private Runnable completion, failure;
 public SpeechOutput(Context context){
  tts=new TextToSpeech(context,status->ready=status==TextToSpeech.SUCCESS);
  tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
   public void onStart(String id){}
   public void onDone(String id){finish(id,true);}
   public void onError(String id){finish(id,false);}
   public void onStop(String id,boolean interrupted){finish(id,false);}
  });
 }
 private void finish(String id,boolean success){
  handler.post(()->{
   if(!Long.toString(sequence).equals(id)||completion==null)return;
   handler.removeCallbacksAndMessages(null);
   Runnable callback=success?completion:failure;
   completion=failure=null;
   // Let the speaker fall silent before starting a new recognition session.
   handler.postDelayed(callback,success?500:0);
  });
 }
 public boolean speak(String text,String tag,float rate,Runnable done,Runnable failed){
  stop();
  if(!ready||tts.setLanguage(Locale.forLanguageTag(tag))<0)return false;
  tts.setSpeechRate(rate);
  completion=done;failure=failed;
  String id=Long.toString(++sequence);
  if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR){stop();return false;}
  handler.postDelayed(()->{if(id.equals(Long.toString(sequence))&&completion!=null){tts.stop();finish(id,false);}},Math.max(15000,text.length()*250L));
  return true;
 }
 public void stop(){++sequence;handler.removeCallbacksAndMessages(null);completion=failure=null;tts.stop();}
 public void close(){stop();tts.shutdown();handler.removeCallbacksAndMessages(null);}
}
