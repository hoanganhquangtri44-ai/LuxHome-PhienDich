package com.luxhome.phiendich;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConversationTest {
    private final ConversationState state = new ConversationState();
    private final ConversationState.Turn sample = new ConversationState.Turn(
        "Căn ni giá mười lăm triệu một tháng.", "15 million a month", "vi", "en");

    @Test public void displayPreservesOriginal() {
        state.start();
        long id = state.beginTranslation();
        assertFalse(state.acceptsMicrophone());
        assertEquals(-1,state.beginTranslation());
        assertTrue(state.translated(id,sample));
        assertFalse(state.acceptsMicrophone());
        assertFalse(state.translated(id,sample));
        assertEquals(sample.source,state.history().get(0).source);
        assertTrue(state.resume(id));
        assertTrue(state.acceptsMicrophone());
    }

    @Test public void staleCallbackCannotRestartMicrophone() {
        state.start();
        long id = state.beginTranslation();
        state.stop();
        assertFalse(state.resume(id));
        state.start();
        long next = state.beginTranslation();
        assertFalse(state.translated(id,sample));
        assertTrue(state.translated(next,sample));
        state.stop();
        state.clear();
        assertFalse(state.resume(next));
        assertFalse(state.acceptsMicrophone());
        assertTrue(state.history().isEmpty());
    }

    @Test public void languageTagsMatchModelCodes() {
        assertEquals(7,LanguageCatalog.CODES.length);
        for (int i=0;i<7;i++)
            assertEquals(LanguageCatalog.CODES[i],
                java.util.Locale.forLanguageTag(LanguageCatalog.TAGS[i]).getLanguage());
    }

    @Test public void resumeRequiresCompletedTranslationAndOnlyRunsOnce() {
        state.start();
        long token = state.beginTranslation();
        assertTrue(state.translating(token));
        assertFalse(state.resume(token));
        assertFalse(state.acceptsMicrophone());
        assertTrue(state.translated(token,sample));
        assertFalse(state.translating(token));
        assertTrue(state.resume(token));
        assertFalse(state.resume(token));
    }

    @Test public void reviewRetainsDialectAndAmounts() {
        String edited = "Căn này giá mười lăm triệu một tháng.";
        state.start();
        assertTrue(state.review());
        assertFalse(state.acceptsMicrophone());
        assertFalse(state.review());
        long token = state.beginTranslation();
        assertTrue(state.translated(token,new ConversationState.Turn(
                sample.source,edited,sample.target,"vi","en")));
        assertEquals(sample.source,state.history().get(0).original);
        assertEquals(edited,state.history().get(0).source);
    }

    @Test public void stoppedResultCannotResumeAfterSpeakerSwitch() {
        state.start();
        long token = state.beginTranslation();
        assertTrue(state.translated(token,sample));
        state.stop();
        state.start();
        long second = state.beginTranslation();
        assertFalse(state.resume(token));
        assertTrue(state.translating(second));
    }

    @Test public void typingNeverOpensMicrophone(){
        assertTrue(state.beginTyping());
        assertFalse(state.acceptsMicrophone());
        long token=state.beginTranslation();
        assertTrue(state.translated(token,sample));
        state.stop();
        assertFalse(state.resume(token));
        assertFalse(state.acceptsMicrophone());
    }

    @Test public void clearingStopsPendingTranslation(){
        state.start();
        long token=state.beginTranslation();
        state.clear();
        assertFalse(state.translated(token,sample));
        assertFalse(state.acceptsMicrophone());
        assertTrue(state.history().isEmpty());
    }

    @Test public void dialectHintsMatchWordsOnly(){
        String hints=ReviewHints.forVietnamese("Nhà NI ở mô?");
        assertTrue(hints.contains("ni ≈ này"));
        assertTrue(hints.contains("mô ≈ ở đâu"));
        assertEquals("",ReviewHints.forVietnamese("Chính chủ, diện tích 69 mét vuông"));
        assertEquals("",ReviewHints.forVietnamese("Ninh Bình, chung cư 15 triệu"));
    }

    @Test public void repeatedSessionsIgnorePreviousResult(){
        long previous=-1;
        for(int i=0;i<100;i++){
            state.start();
            long id=state.beginTranslation();
            assertTrue(state.translated(id,sample));
            assertFalse(state.resume(previous));
            assertFalse(state.acceptsMicrophone());
            assertTrue(state.resume(id));
            previous=id;
        }
        assertEquals(100,state.history().size());
    }

    @Test public void allMidnightDirections(){
        for(int upper:LanguagePair.SUPPORTED)for(int lower:LanguagePair.SUPPORTED){
            if(upper==lower)continue;
            LanguagePair p=new LanguagePair();
            p.select(true,upper);
            p.select(false,lower);
            assertEquals(upper,p.guest);
            assertEquals(lower,p.owner);
            assertEquals(lower,p.other(upper));
            assertEquals(upper,p.other(lower));
            assertEquals(upper,p.identify(LanguageCatalog.TAGS[upper],lower));
            assertEquals(lower,p.identify(LanguageCatalog.TAGS[lower],upper));
            assertEquals(lower,p.identify("de-DE",lower));
        }
    }

    @Test public void selectingOppositeFlagSwapsSides(){
        LanguagePair p=new LanguagePair();
        assertEquals("Русский",LanguageCatalog.LOCAL[p.guest]);
        assertEquals("English",LanguageCatalog.LOCAL[p.owner]);
        p.select(false,1);
        assertEquals(2,p.guest);
        assertEquals(1,p.owner);
        p.select(true,1);
        assertEquals(1,p.guest);
        assertEquals(2,p.owner);
    }

    @Test public void liveQueueSkipsIntermediateDrafts(){
        LiveQueue q=new LiveQueue();
        q.offer("15",0);
        LiveQueue.Draft first=q.take();
        q.offer("15 triệu",0);
        q.offer("15 triệu một tháng",0);
        assertNull(q.take());
        assertTrue(q.finish(first));
        assertEquals("15 triệu một tháng",q.take().text);
    }

    @Test public void finalOrLanguageChangeDiscardsLateDraft(){
        LiveQueue q=new LiveQueue();
        q.offer("hello",2);
        LiveQueue.Draft old=q.take();
        q.offer("xin chào",0);
        LiveQueue.Draft next=q.take();
        assertFalse(q.finish(old));
        q.reset();
        assertFalse(q.finish(next));
        assertNull(q.take());
    }

    @Test public void migrateOrderOnlyOnce(){
        LanguagePair pair=new LanguagePair();
        pair.restore(0,1,true);
        assertEquals(0,pair.owner);
        pair.restore(pair.guest,pair.owner,false);
        assertEquals(0,pair.owner);
        assertEquals(1,pair.guest);
    }

    @Test public void consecutiveVietnameseDoesNotForceRussian(){
        LanguagePair pair=new LanguagePair();
        pair.restore(1,0,false);
        for(String text:new String[]{"Căn ni giá bao nhiêu?","Tiền cọc hai tháng","Diện tích 69 mét vuông"}){
            assertEquals(0,pair.spoken(text,"ru-RU",pair.preferred()));
        }
        assertEquals(1,pair.spoken("Сколько стоит квартира?",null,pair.preferred()));
        assertEquals(0,pair.preferred());
    }

    @Test public void recognizerStaysWithinSelectedPair(){
        LanguagePair pair=new LanguagePair();
        pair.restore(0,2,false);
        assertEquals(0,pair.preferred());
        assertEquals(2,pair.spoken("How much is it?","en-GB",0));
        assertEquals(0,pair.spoken("Nhà ni ở mô?","en-GB",2));
        pair.restore(1,2,false);
        assertEquals(2,pair.spoken("15","vi-VN",2));
    }

    private double retainedEnergy(double hz){
        LowCut filter=new LowCut();
        short[] frame=new short[320];
        byte[] bytes=new byte[640];
        double before=0,after=0;
        for(int i=0;i<50;i++){
            for(int j=0;j<320;j++)
                frame[j]=(short)(10000*Math.sin(2*Math.PI*hz*(320*i+j)/16000));
            filter.process(frame,320,bytes);
            for(int j=0;j<320;j++){
                int y=(short)((bytes[j*2]&255)|(bytes[j*2+1]<<8));
                before+=frame[j]*frame[j];
                after+=y*y;
            }
        }
        return after/before;
    }

    @Test public void lowFrequencyRumbleIsReduced(){
        assertTrue(retainedEnergy(20)<0.08);
    }

    @Test public void speechBandToneIsPreserved(){
        assertTrue(retainedEnergy(1000)>0.94);
    }

    @Test public void partialFrameDoesNotLeakOldSamples(){
        byte[] out=new byte[4];
        new LowCut().process(new short[]{1000,32767},1,out);
        assertEquals(970,(out[0]&255)|(out[1]<<8));
        assertEquals(0,out[2]);
        assertEquals(0,out[3]);
    }
}
