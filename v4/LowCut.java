package com.luxhome.phiendich;

/** First-order 80 Hz high-pass at 16 kHz, retaining state across PCM frames. */
final class LowCut {
    private double previous, output;

    void process(short[] samples,int count,byte[] pcm){
        for(int i=0;i<count;i++){
            double x=samples[i];
            output=0.96954*(output+x-previous);
            previous=x;
            int y=(int)Math.max(-32768,Math.min(32767,Math.round(output)));
            pcm[2*i]=(byte)y;
            pcm[2*i+1]=(byte)(y>>8);
        }
    }
}
