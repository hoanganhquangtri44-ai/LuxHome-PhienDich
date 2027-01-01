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
 private boolean ready;
 private long sequence;
 private Runnable completion;
 public SpeechOutput(Context context){
  tts=new TextToSpeech(context,status->ready=status==TextToSpeech.SUCCESS);
  tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
   public void onStart(String id){}
   public void onDone(String id){finish(id);}
   public void onError(String id){finish(id);}
  });
 }
 private void finish(String id){handler.postDelayed(()->{if(id.equals(Long.toString(sequence))&&completion!=null){Runnable r=completion;completion=null;r.run();}},300);}
 public boolean speak(String text,String tag,float rate,Runnable done){
  stop();
  if(!ready||tts.setLanguage(Locale.forLanguageTag(tag))<0)return false;
  tts.setSpeechRate(rate);
  completion=done;
  String id=Long.toString(++sequence);
  if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR){completion=null;return false;}
  handler.postDelayed(()->{if(id.equals(Long.toString(sequence))&&completion!=null){tts.stop();finish(id);}},Math.max(15000,text.length()*250L));
  return true;
 }
 public void stop(){++sequence;completion=null;tts.stop();}
 public void close(){stop();tts.shutdown();handler.removeCallbacksAndMessages(null);}
}
