package com.luxhome.phiendich;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.util.ArrayList;
import java.util.Arrays;
public final class SpeechInput implements AutoCloseable {
 public interface Callback {void voice(boolean active,String tag);void partial(String text,String tag);void result(ArrayList<String> choices,String language);void error(int code);}
 private final SpeechRecognizer recognizer;
 private String detected;
 private int confidence;
 private boolean enabled;
 private FilteredMic mic;
 private long session;
 private final android.os.Handler main=new android.os.Handler(android.os.Looper.getMainLooper());
 private void endCapture(){
  ++session;
  main.removeCallbacksAndMessages(null);
  if(mic!=null){mic.close();mic=null;}
 }
 public static boolean localAvailable(Context context){
  return Build.VERSION.SDK_INT>=31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context);
 }
 public SpeechInput(SpeechRecognizer service,Callback callback){
  recognizer=service;
  recognizer.setRecognitionListener(new RecognitionListener(){
   public void onReadyForSpeech(Bundle b){}
   public void onBeginningOfSpeech(){if(enabled)callback.voice(true,detected);}
   public void onRmsChanged(float rms){}
   public void onBufferReceived(byte[] b){}
   public void onEndOfSpeech(){if(enabled)callback.voice(false,detected);}
   public void onError(int e){if(enabled){enabled=false;endCapture();callback.error(e);}}
   public void onResults(Bundle b){if(!enabled)return;enabled=false;endCapture();ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())callback.result(a,detected);else callback.error(SpeechRecognizer.ERROR_NO_MATCH);}
   public void onPartialResults(Bundle b){if(!enabled)return;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())callback.partial(a.get(0),detected);}
   public void onEvent(int e,Bundle b){}
   public void onLanguageDetection(Bundle b){
    if(!enabled||Build.VERSION.SDK_INT<34)return;
    String tag=b.getString(SpeechRecognizer.DETECTED_LANGUAGE);
    int level=b.getInt(SpeechRecognizer.LANGUAGE_DETECTION_CONFIDENCE_LEVEL);
    boolean switched=b.getInt(SpeechRecognizer.LANGUAGE_SWITCH_RESULT)
        ==SpeechRecognizer.LANGUAGE_SWITCH_RESULT_SUCCEEDED;
    if(tag!=null && (switched || (level>=SpeechRecognizer.LANGUAGE_DETECTION_CONFIDENCE_LEVEL_CONFIDENT
        && level>=confidence))){
     detected=tag;
     confidence=level;
    }
   }
  });
 }
 public void start(String primary,String secondary,boolean automatic,boolean filtered,Runnable fallback){
  detected=null;
  confidence=0;
  Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,primary);
  i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);
  i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,5);
  if(Build.VERSION.SDK_INT>=33 && ("vi-VN".equals(primary) ||
      (automatic && "vi-VN".equals(secondary)))){
   i.putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS,new ArrayList<>(Arrays.asList(
       "căn hộ","nhà cho thuê","đặt cọc","tiền cọc","hợp đồng","diện tích","mét vuông",
       "phòng ngủ","nội thất","giá thuê","triệu đồng","Quảng Trị")));
  }
  if(automatic&&Build.VERSION.SDK_INT>=34){
   i.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_DETECTION,true);
   i.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED_LANGUAGES,new ArrayList<>(Arrays.asList(primary,secondary)));
   i.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH,RecognizerIntent.LANGUAGE_SWITCH_BALANCED);
   i.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES,new ArrayList<>(Arrays.asList(primary,secondary)));
  }
  if(filtered && Build.VERSION.SDK_INT>=33){
   long id=++session;
   Runnable failure=()->{if(session==id)fallback.run();};
   try{
    mic=new FilteredMic(i,()->main.post(failure));
    main.postDelayed(failure,30000);
   }catch(java.io.IOException|RuntimeException e){
    endCapture();
    fallback.run();
    return;
   }
  }
  enabled=true;
  try{recognizer.startListening(i);}
  catch(RuntimeException e){
   enabled=false;
   endCapture();
   if(filtered)fallback.run();else throw e;
  }
 }
 public void cancel(){enabled=false;endCapture();recognizer.cancel();}
 public void close(){cancel();recognizer.destroy();}
}
