package com.luxhome.phiendich;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.speech.SpeechRecognizer;
import android.view.*;
import android.widget.*;
import static com.luxhome.phiendich.LanguageCatalog.*;

public class MainActivity extends Activity {
    private ConversationState state;

    @Override public Object onRetainNonConfigurationInstance(){
        return state;
    }
    private final TranslationEngine engine = new TranslationEngine();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SpeechInput input;
    private AlertDialog confirmation;
    private final LanguagePair pair=new LanguagePair();
    private SharedPreferences prefs;
    private boolean active,automatic,review,lockVietnamese;
    private int primary;
    private boolean flagMode;
    private boolean filtered,onDevice;
    private MidnightButton guestFlag,ownerFlag,mic;
    private ConversationPanel top,bottom;

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        state=(ConversationState)getLastNonConfigurationInstance();
        if(state==null)state=new ConversationState();
        prefs=getSharedPreferences("midnight",MODE_PRIVATE);
        pair.restore(prefs.getInt("guest",1),prefs.getInt("owner",2),
                !prefs.getBoolean("order406",false));
        savePair();
        onDevice=prefs.getBoolean("onDevice",false);
        filtered=Build.VERSION.SDK_INT>=33 && prefs.getBoolean("filtered",false);
        lockVietnamese=prefs.getBoolean("lockVi",false);
        automatic=prefs.getBoolean("auto",true);
        review=prefs.getBoolean("review",false);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff192b3c);
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        top=new ConversationPanel(this,true);
        bottom=new ConversationPanel(this,false);
        LinearLayout bar=new LinearLayout(this);
        bar.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.addView(top,new LinearLayout.LayoutParams(-1,0,47));
        root.addView(bar,new LinearLayout.LayoutParams(-1,0,6));
        root.addView(bottom,new LinearLayout.LayoutParams(-1,0,47));
        control(bar,MidnightButton.Icon.SETTINGS,"Cài đặt",this::settings);
        control(bar,MidnightButton.Icon.STOP,"Dừng",()->stop("Đã dừng"));
        control(bar,MidnightButton.Icon.COPY,"Sao chép",this::copy);
        mic=control(bar,MidnightButton.Icon.MIC,"Bắt đầu phiên dịch",()->begin(-1));
        guestFlag=control(bar,MidnightButton.Icon.GUEST,"Khách",()->begin(pair.guest));
        ownerFlag=control(bar,MidnightButton.Icon.OWNER,"Bạn",()->begin(pair.owner));
        guestFlag.setOnLongClickListener(v->{choose(true);return true;});
        ownerFlag.setOnLongClickListener(v->{choose(false);return true;});
        setContentView(root);
        render(false);
    }

    private MidnightButton control(LinearLayout bar,MidnightButton.Icon icon,String label,Runnable run){
        MidnightButton button=new MidnightButton(this,icon,label,run);
        bar.addView(button,new LinearLayout.LayoutParams(0,-1,1));
        return button;
    }

    private void choose(boolean upper){
        stop("");
        String[] names=new String[LanguagePair.SUPPORTED.length];
        for(int i=0;i<names.length;i++)names[i]=NAMES[LanguagePair.SUPPORTED[i]];
        new AlertDialog.Builder(this).setTitle(upper?"Ngôn ngữ của khách":"Ngôn ngữ của bạn")
            .setItems(names,(d,i)->{
                pair.select(upper,LanguagePair.SUPPORTED[i]);
                savePair();
                render(false);
            }).show();
    }

    private void savePair(){
        prefs.edit().putInt("guest",pair.guest).putInt("owner",pair.owner)
                .putBoolean("order406",true).apply();
    }

    private boolean locked(){return lockVietnamese && pair.preferred()==0;}
    private boolean bilingual(){return automatic && !locked();}

    private void settings(){
        stop("");
        String[] items={(bilingual()?"✓ ":"")+"Tự nhận diện hai ngôn ngữ",
                (review?"✓ ":"")+"Duyệt câu","Gõ câu","Xóa lịch sử",
                "Đổi chỗ hai ngôn ngữ",(locked()?"✓ ":"")+"Mic chỉ nghe tiếng Việt",
                (filtered?"✓ ":"")+"Giảm tiếng ồn (thử nghiệm)",
                (onDevice?"✓ ":"")+"Chỉ nhận giọng trên máy",
                "Tải trước gói dịch • "+CODES[pair.owner]+" ↔ "+CODES[pair.guest]};
        new AlertDialog.Builder(this).setTitle("Cài đặt").setItems(items,(d,i)->{
            if(i==2){typeText();return;}
            if(i==3){
                new AlertDialog.Builder(this).setTitle("Xóa toàn bộ hội thoại?")
                    .setNegativeButton("Hủy",null).setPositiveButton("Xóa",(a,w)->{
                        state.clear();render(false);
                    }).show();
                return;
            }
            if(i==4){
                pair.select(true,pair.owner);
                savePair();
                render(false);
                return;
            }
            if(i==8){
                String source=CODES[pair.owner],target=CODES[pair.guest];
                notice("Đang chuẩn bị gói dịch. Lần đầu nên dùng Wi-Fi.");
                engine.prepare(source,target).addOnCompleteListener(this,t->
                    notice(t.isSuccessful()?"Gói dịch "+source+" ↔ "+target+" đã sẵn sàng"
                        :"Chưa tải được gói dịch. Kiểm tra mạng và dung lượng máy."));
                return;
            }
            if(i==7){
                if(!onDevice && !SpeechInput.localAvailable(this)){
                    notice("Thiết bị chưa có dịch vụ nhận giọng trên máy.");
                    return;
                }
                onDevice=!onDevice;
                prefs.edit().putBoolean("onDevice",onDevice).apply();
                settings();
                return;
            }
            if(i==6){
                if(Build.VERSION.SDK_INT<33){notice("Cần Android 13 trở lên");return;}
                filtered=!filtered;
                prefs.edit().putBoolean("filtered",filtered).apply();
                settings();
                return;
            }
            if(i==5){
                if(pair.preferred()!=0){notice("Hãy chọn tiếng Việt ở một trong hai lá cờ");return;}
                lockVietnamese=!lockVietnamese;
            }else if(i==0){
                automatic=!bilingual();
                lockVietnamese=false;
            }else review=!review;
            prefs.edit().putBoolean("lockVi",lockVietnamese).apply();
            prefs.edit().putBoolean("auto",automatic).putBoolean("review",review).apply();
            settings();
        }).show();
    }

    private void copy(){
        StringBuilder s=new StringBuilder();
        for(ConversationState.Turn t:state.history()){
            if(!t.original.equals(t.source))s.append("Gốc: ").append(t.original).append("\n");
            s.append(t.source).append("\n").append(t.target).append("\n\n");
        }
        if(s.length()==0){notice("Chưa có hội thoại");return;}
        getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("LuxHome",s.toString()));
        if(Build.VERSION.SDK_INT<33)notice("Đã sao chép");
    }

    private void render(boolean animate){
        top.receiving(false);bottom.receiving(false);
        top.language(LanguageCatalog.LOCAL[pair.guest]);
        bottom.language(LanguageCatalog.LOCAL[pair.owner]);
        guestFlag.flag(pair.guest);
        ownerFlag.flag(pair.owner);
        StringBuilder upper=new StringBuilder(),lower=new StringBuilder();
        String u="",l="";
        for(ConversationState.Turn t:state.history()){
            boolean fromOwner=t.sourceLanguage.equals(CODES[pair.owner]);
            if(!(fromOwner?t.targetLanguage:t.sourceLanguage).equals(CODES[pair.guest])
                || !(fromOwner?t.sourceLanguage:t.targetLanguage).equals(CODES[pair.owner]))continue;
            if(!u.isEmpty())upper.append(u).append('\n');
            if(!l.isEmpty())lower.append(l).append('\n');
            if(!t.original.equals(t.source))(fromOwner?lower:upper).append("Gốc: ").append(t.original).append('\n');
            u=fromOwner?t.target:t.source;
            l=fromOwner?t.source:t.target;
        }
        top.display(upper.toString().trim(),u,animate);
        bottom.display(lower.toString().trim(),l,animate);
    }

    private void notice(String msg){
        if(!msg.isEmpty())Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
    }

    private void begin(int requested){
        if(active && flagMode && requested==primary)return;
        stop("");
        if(!prefs.getBoolean("notice",false)){
            new AlertDialog.Builder(this).setMessage("Xin phép khách trước khi thu. Dịch vụ nhận giọng có thể gửi âm thanh qua mạng.")
                .setPositiveButton("Tiếp tục",(d,w)->{prefs.edit().putBoolean("notice",true).apply();begin(requested);})
                .setNegativeButton("Hủy",null).show();
        }else if(requested>=0)start(requested,true);
        else if(locked()||automatic)start(pair.preferred(),false);
        else new AlertDialog.Builder(this).setTitle("Ai đang nói?")
            .setItems(new String[]{NAMES[pair.owner],NAMES[pair.guest]},(d,i)->start(i==0?pair.owner:pair.guest,true)).show();
    }
    private final LiveQueue drafts=new LiveQueue();

    private void translateDraft(){
        LiveQueue.Draft draft=drafts.take();
        if(draft==null)return;
        int dst=pair.other(draft.source);
        engine.translate(draft.text,CODES[draft.source],CODES[dst]).addOnCompleteListener(task->{
            if(!drafts.finish(draft)||!state.acceptsMicrophone())return;
            if(task.isSuccessful() && task.getResult()!=null){
                (dst==pair.owner?bottom:top).write("… "+task.getResult(),true);
            }
            translateDraft();
        });
    }

    private void speaking(int language){
        guestFlag.speaking(language==pair.guest);
        ownerFlag.speaking(language==pair.owner);
    }

    private void start(int source,boolean manual){
        stop("");
        flagMode=manual;
        primary=source;
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},1);
            return;
        }
        if(onDevice && !SpeechInput.localAvailable(this)){
            stop("Không có bộ nhận giọng trên máy. Kiểm tra Cài đặt.");
            return;
        }
        if(!onDevice && !SpeechRecognizer.isRecognitionAvailable(this)){
            stop("Không có dịch vụ giọng nói. Chọn Gõ câu để dịch.");
            return;
        }
        active=true;
        SpeechRecognizer service;
        try{
            service=onDevice?SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
                    :SpeechRecognizer.createSpeechRecognizer(this);
        }catch(UnsupportedOperationException|SecurityException e){
            stop("Không thể mở dịch vụ nhận giọng. Kiểm tra Cài đặt.");
            return;
        }
        input=new SpeechInput(service,new SpeechInput.Callback(){
            private int preview=-1;
            private boolean ended;
            public void voice(boolean talking,String tag){
                ended=!talking;
                int src=flagMode||!bilingual()?primary:pair.identify(tag,-1);
                speaking(talking?src:-1);
            }
            public void partial(String text,String tag){
                if(!state.acceptsMicrophone()||text==null)return;
                int src=!flagMode && bilingual()?pair.spoken(text,tag,primary):primary;
                if(preview!=-1 && preview!=src)render(false);
                preview=src;
                if(!ended)speaking(src);
                top.receiving(src==pair.guest);
                bottom.receiving(src==pair.owner);
                (src==pair.owner?bottom:top).write("… "+text,false);
                if(!review&&!text.trim().isEmpty()){
                    drafts.offer(text,src);
                    translateDraft();
                }
            }
            public void result(java.util.ArrayList<String> choices,String tag){
                String text=choices.get(0);
                speaking(-1);
                ended=false;
                drafts.reset();
                int src=!flagMode && bilingual()?pair.spoken(text,tag,primary):primary;
                mic.listening(false);
                render(false);
                preview=-1;
                if(review)confirm(text,src,choices);
                else translate(text,text,src);
            }
            public void error(int code){
                speaking(-1);
                ended=false;
                drafts.reset();
                if(code==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                        code==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED){
                    stop("Thiếu gói nhận giọng. Kiểm tra ngôn ngữ trong Android hoặc thử chạm từng cờ.");
                    return;
                }
                if(filtered && code!=SpeechRecognizer.ERROR_NETWORK
                        && code!=SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        && code!=SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS){
                    fallbackMic();
                    return;
                }
                if(code==SpeechRecognizer.ERROR_NO_MATCH || code==SpeechRecognizer.ERROR_SPEECH_TIMEOUT){
                    render(false);
                    handler.postDelayed(()->listen(),700);
                } else stop("Lỗi mic "+code+". Thử tắt tự nhận diện và chọn người nói.");
            }
        });
        listen();
    }

    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request==1 && results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED)start(primary,flagMode);
        else notice("Cần quyền mic để phiên dịch");
    }

    private void fallbackMic(){
        if(!active||!filtered)return;
        filtered=false;
        prefs.edit().putBoolean("filtered",false).apply();
        stop("Không nhận được câu qua bộ lọc. Đã chuyển về mic thường.");
        handler.postDelayed(()->start(primary,flagMode),400);
    }

    private void listen(){
        if(!active)return;
        state.start();
        mic.listening(true);
        guestFlag.setSelected(flagMode && primary==pair.guest);
        ownerFlag.setSelected(flagMode && primary==pair.owner);
        try {
            input.start(TAGS[primary],TAGS[pair.other(primary)],!flagMode && bilingual(),filtered,this::fallbackMic);
        } catch(SecurityException e){
            stop("Không truy cập được mic. Kiểm tra quyền hoặc chọn Gõ câu.");
        }
    }

    private void typeText(){
        stop("Chế độ nhập chữ • Mic đã tắt");
        if(!state.beginTyping())return;
        EditText edit=new EditText(this);
        edit.setHint("Nhập câu cần dịch");
        edit.setMinLines(2);
        edit.setMaxLines(5);
        confirmation=new AlertDialog.Builder(this)
                .setTitle("Chọn ngôn ngữ của câu bạn nhập")
                .setView(edit)
                .setPositiveButton(NAMES[pair.owner],(d,w)->typed(edit,pair.owner))
                .setNegativeButton(NAMES[pair.guest],(d,w)->typed(edit,pair.guest))
                .setNeutralButton("Hủy",(d,w)->stop("Đã dừng"))
                .setOnCancelListener(d->stop("Đã dừng"))
                .show();
    }

    private void typed(EditText edit,int src){
        String text=edit.getText().toString();
        if(text.trim().isEmpty()){stop("Chưa nhập câu");return;}
        translate(text,text,src);
    }

    private void confirm(String original,int src,java.util.List<String> choices){
        if(original==null || original.trim().isEmpty()){stop("Vui lòng nói lại");return;}
        if(!state.review())return;
        notice("Mic đã tạm dừng");
        EditText edit=new EditText(this);
        edit.setText(original);
        edit.setSelection(original.length());
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.addView(edit);
        java.util.LinkedHashSet<String> variants=new java.util.LinkedHashSet<>(choices);
        variants.remove(null);
        if(variants.size()>1){
            Button alternatives=new Button(this);
            alternatives.setText("Xem các câu máy nghe được");
            alternatives.setAllCaps(false);
            alternatives.setOnClickListener(v->{
                String[] options=variants.toArray(new String[0]);
                new AlertDialog.Builder(this).setTitle("Chọn câu đúng")
                    .setItems(options,(d,i)->{
                        edit.setText(options[i]);
                        edit.setSelection(edit.length());
                    }).show();
            });
            form.addView(alternatives);
        }
        confirmation=new AlertDialog.Builder(this)
                .setTitle("Kiểm tra câu • "+NAMES[src])
                .setMessage("Đối chiếu tên, số tiền và diện tích. Câu gốc sẽ được giữ lại nếu bạn sửa."
                        +(src==0?ReviewHints.forVietnamese(original):""))
                .setView(form)
                .setPositiveButton("Dịch",(dialog,which)->translate(original,edit.getText().toString(),src))
                .setNegativeButton("Nói lại",(dialog,which)->listen())
                .setOnCancelListener(dialog->stop("Đã dừng"))
                .show();
    }

    private void translate(String original,String text,int src){
        if(text==null || text.trim().isEmpty()){stop("Vui lòng nói lại");return;}
        long token=state.beginTranslation();
        if(token<0)return;
        int dst=pair.other(src);
        top.receiving(src==pair.guest);
        bottom.receiving(src==pair.owner);
        (src==pair.owner?bottom:top).write(text,false);
        engine.translate(text,CODES[src],CODES[dst]).addOnCompleteListener(task->{
            if(!task.isSuccessful()){
                if(state.translating(token))stop("Không dịch được. Kiểm tra kết nối mạng.");
                return;
            }
            String result=task.getResult();
            if(result==null||result.trim().isEmpty()){
                if(state.translating(token))stop("Chưa có bản dịch. Hãy thử lại.");
                return;
            }
            if(!state.translated(token,new ConversationState.Turn(original,text,result,CODES[src],CODES[dst])))return;
            if(!active){
                state.stop();
            }else if(state.resume(token)){
                // Keep the initial locale stable across consecutive utterances.
                listen();
            }
            render(true);
        });
    }

    private void stop(String message){
        drafts.reset();
        speaking(-1);
        active=false;
        guestFlag.setSelected(false);
        ownerFlag.setSelected(false);
        if(confirmation!=null){confirmation.dismiss();confirmation=null;}
        state.stop();
        handler.removeCallbacksAndMessages(null);
        if(input!=null){input.close();input=null;}
        mic.listening(false);
        render(false);
        notice(message);
    }

    @Override protected void onStop(){
        stop("");
        super.onStop();
    }

    @Override protected void onDestroy(){
        engine.close();
        super.onDestroy();
    }
}
