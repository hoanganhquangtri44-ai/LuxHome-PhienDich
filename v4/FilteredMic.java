package com.luxhome.phiendich;

import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.audiofx.NoiseSuppressor;
import android.os.ParcelFileDescriptor;
import android.speech.RecognizerIntent;
import android.system.Os;
import android.system.OsConstants;
import java.io.IOException;

/** Streams live mono PCM to a compatible recognition service. No recordings on disk. */
final class FilteredMic implements AutoCloseable {
    private static final int RATE=16000;
    private final ParcelFileDescriptor[] pipe;
    private final AudioRecord recorder;
    private NoiseSuppressor suppressor;
    private volatile boolean closed;

    FilteredMic(Intent intent,Runnable failed) throws IOException {
        int channel=AudioFormat.CHANNEL_IN_MONO, format=AudioFormat.ENCODING_PCM_16BIT;
        int min=AudioRecord.getMinBufferSize(RATE,channel,format);
        if(min<=0)throw new IOException("Unsupported capture format");
        recorder=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,RATE,channel,
                format,Math.max(min*2,6400));
        try{
            pipe=ParcelFileDescriptor.createPipe();
        }catch(IOException e){recorder.release();throw e;}
        try{
            // Nonblocking writes let the capture thread exit if a service ignores the pipe.
            Os.fcntlInt(pipe[1].getFileDescriptor(),OsConstants.F_SETFL,OsConstants.O_NONBLOCK);
            if(NoiseSuppressor.isAvailable()){
                suppressor=NoiseSuppressor.create(recorder.getAudioSessionId());
                if(suppressor!=null)suppressor.setEnabled(true);
            }
            recorder.startRecording();
            if(recorder.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)
                throw new IOException("Mic unavailable");
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE,pipe[0]);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT,1);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING,format);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE,RATE);
            new Thread(()->capture(failed),"LuxHomeMic").start();
        }catch(Exception e){
            close();
            release();
            throw new IOException(e);
        }
    }

    private void capture(Runnable failed){
        short[] frame=new short[320];
        byte[] pcm=new byte[640];
        LowCut filter=new LowCut();
        try{
            while(!closed){
                int n=recorder.read(frame,0,frame.length);
                if(closed)break;
                if(n<=0)throw new IOException("Capture failed");
                filter.process(frame,n,pcm);
                if(Os.write(pipe[1].getFileDescriptor(),pcm,0,2*n)!=2*n)
                    throw new IOException("Short write");
            }
        }catch(Exception e){
            if(!closed)failed.run();
        }finally{release();}
    }

    private void release(){
        if(suppressor!=null)suppressor.release();
        recorder.release();
        try{pipe[1].close();}catch(IOException ignored){}
    }

    @Override public void close(){
        closed=true;
        try{recorder.stop();}catch(IllegalStateException ignored){}
        try{pipe[0].close();}catch(IOException ignored){}
    }
}
