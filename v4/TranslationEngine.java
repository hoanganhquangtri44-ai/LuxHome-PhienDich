package com.luxhome.phiendich;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
public final class TranslationEngine implements AutoCloseable {
 private Translator client;
 private String pair="";
 public synchronized Task<String> translate(String text,String source,String target){
  if(source.equals(target))return Tasks.forResult(text);
  String key=source+":"+target;
  if(!key.equals(pair)||client==null){
   close();
   client=Translation.getClient(new TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build());
   pair=key;
  }
  final Translator selected=client;
  return selected.downloadModelIfNeeded(new DownloadConditions.Builder().build()).onSuccessTask(v->selected.translate(text));
 }
 @Override public synchronized void close(){if(client!=null){client.close();client=null;}pair="";}
}
