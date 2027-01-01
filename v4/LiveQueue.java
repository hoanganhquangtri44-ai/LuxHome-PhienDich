package com.luxhome.phiendich;

// Main thread only. Keep at most one translation running and one fresh draft.
final class LiveQueue {
    private long generation;
    private boolean busy;
    private String pending;
    private int source;

    long reset(){
        pending=null;
        busy=false;
        return ++generation;
    }

    void offer(String text,int src){
        if(source!=src)reset();
        source=src;
        pending=text;
    }

    static final class Draft {
        final long id;
        final String text;
        final int source;
        Draft(long id,String text,int source){
            this.id=id;this.text=text;this.source=source;
        }
    }

    Draft take(){
        if(busy||pending==null)return null;
        Draft next=new Draft(++generation,pending,source);
        pending=null;
        busy=true;
        return next;
    }

    boolean finish(Draft draft){
        if(!busy||draft.id!=generation)return false;
        busy=false;
        return true;
    }
}
