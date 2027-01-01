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
 public interface Callback {void partial(String text,String tag);void result(String text,String language);void error(int code);}
 private final SpeechRecognizer recognizer;
 private String detected;
 private boolean enabled;
 public SpeechInput(Context context,Callback callback){
  recognizer=SpeechRecognizer.createSpeechRecognizer(context);
  recognizer.setRecognitionListener(new RecognitionListener(){
   public void onReadyForSpeech(Bundle b){}
   public void onBeginningOfSpeech(){}
   public void onRmsChanged(float rms){}
   public void onBufferReceived(byte[] b){}
   public void onEndOfSpeech(){}
   public void onError(int e){if(enabled){enabled=false;callback.error(e);}}
   public void onResults(Bundle b){if(!enabled)return;enabled=false;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())callback.result(a.get(0),detected);else callback.error(SpeechRecognizer.ERROR_NO_MATCH);}
   public void onPartialResults(Bundle b){if(!enabled)return;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())callback.partial(a.get(0),detected);}
   public void onEvent(int e,Bundle b){}
   public void onLanguageDetection(Bundle b){if(enabled&&Build.VERSION.SDK_INT>=34){String s=b.getString(SpeechRecognizer.DETECTED_LANGUAGE);if(s!=null)detected=s;}}
  });
 }
 public void start(String primary,String secondary,boolean automatic){
  detected=primary;
  Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
  i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,primary);
  i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);
  if(automatic&&Build.VERSION.SDK_INT>=34){
   i.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_DETECTION,true);
   i.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED_LANGUAGES,new ArrayList<>(Arrays.asList(primary,secondary)));
   i.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH,RecognizerIntent.LANGUAGE_SWITCH_BALANCED);
   i.putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES,new ArrayList<>(Arrays.asList(primary,secondary)));
  }
  enabled=true;recognizer.startListening(i);
 }
 public void cancel(){enabled=false;recognizer.cancel();}
 public void close(){cancel();recognizer.destroy();}
}
