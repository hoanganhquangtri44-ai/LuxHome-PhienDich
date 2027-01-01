package com.luxhome.phiendich;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
public final class TranslationEngine implements AutoCloseable {
 private Translator client;
 private Task<Void> ready;
 private String pair="";
 public synchronized Task<Void> prepare(String source,String target){
  String key=source+":"+target;
  if(!key.equals(pair)||client==null){
   close();
   client=Translation.getClient(new TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build());
   pair=key;
  }
  final Translator selected=client;
  if(ready==null||(ready.isComplete()&&!ready.isSuccessful()))
   ready=selected.downloadModelIfNeeded(new DownloadConditions.Builder().build());
  return ready;
 }
 public synchronized Task<String> translate(String text,String source,String target){
  if(source.equals(target))return Tasks.forResult(text);
  Task<Void> prepared=prepare(source,target);
  final Translator selected=client;
  return prepared.onSuccessTask(v->{
   synchronized(this){
    if(client!=selected)return Tasks.forException(new IllegalStateException("Language changed"));
    return selected.translate(text);
   }
  });
 }
 @Override public synchronized void close(){ready=null;if(client!=null){client.close();client=null;}pair="";}
}
