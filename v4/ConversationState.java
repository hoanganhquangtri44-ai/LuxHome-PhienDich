package com.luxhome.phiendich;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public final class ConversationState {
 public enum Phase { STOPPED, LISTENING, REVIEWING, TRANSLATING, DISPLAYED }
 public static final class Turn {
  public final String original,source,target,sourceLanguage,targetLanguage;
  public Turn(String s,String t,String sl,String tl){this(s,s,t,sl,tl);}
  public Turn(String raw,String s,String t,String sl,String tl){original=raw;source=s;target=t;sourceLanguage=sl;targetLanguage=tl;}
 }
 private final ArrayList<Turn> history=new ArrayList<>();
 private Phase phase=Phase.STOPPED;
 private long generation=0;
 public synchronized long start(){phase=Phase.LISTENING;return ++generation;}
 public synchronized void stop(){phase=Phase.STOPPED;++generation;}
 public synchronized boolean beginTyping(){
  if(phase!=Phase.STOPPED)return false;
  ++generation;
  phase=Phase.REVIEWING;
  return true;
 }
 public synchronized boolean review(){if(phase!=Phase.LISTENING)return false;phase=Phase.REVIEWING;return true;}
 public synchronized long beginTranslation(){if(phase!=Phase.LISTENING&&phase!=Phase.REVIEWING)return -1;phase=Phase.TRANSLATING;return ++generation;}
 public synchronized boolean translated(long token,Turn turn){if(token!=generation||phase!=Phase.TRANSLATING)return false;history.add(turn);phase=Phase.DISPLAYED;return true;}
 public synchronized boolean translating(long token){return token==generation&&phase==Phase.TRANSLATING;}
 public synchronized boolean resume(long token){if(token!=generation||phase!=Phase.DISPLAYED)return false;phase=Phase.LISTENING;return true;}
 public synchronized boolean acceptsMicrophone(){return phase==Phase.LISTENING;}
 public synchronized Phase phase(){return phase;}
 public synchronized List<Turn> history(){return Collections.unmodifiableList(new ArrayList<>(history));}
 public synchronized void clear(){history.clear();stop();}
}
