package com.luxhome.phiendich;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.style.RelativeSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.speech.SpeechRecognizer;
import android.view.*;
import android.widget.*;
import java.util.Locale;
import static com.luxhome.phiendich.LanguageCatalog.*;

public class MainActivity extends Activity {
    private ConversationState state;

    @Override public Object onRetainNonConfigurationInstance(){
        return state;
    }
    private final TranslationEngine engine = new TranslationEngine();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private SpeechInput input;
    private SpeechOutput output;
    private Spinner guest;
    private CheckBox auto, review;
    private AlertDialog confirmation;

    private int dp(int units){
        return Math.round(units*getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(16));
        return bg;
    }
    private TextView status, top, bottom;
    private Button mine, theirs;
    private int language = 1, primary;
    private boolean active;

    private TextView panel(LinearLayout parent, int color, int rotation) {
        ScrollView scroll = new ScrollView(this);
        scroll.setRotation(rotation);
        scroll.setBackground(rounded(color));
        TextView text = new TextView(this);
        text.setTextSize(23);
        text.setTextColor(0xffffffff);
        text.setPadding(dp(16),dp(12),dp(16),dp(12));
        scroll.addView(text);
        LinearLayout.LayoutParams box=new LinearLayout.LayoutParams(-1,0,1);
        box.setMargins(dp(8),dp(6),dp(8),dp(6));
        parent.addView(scroll,box);
        return text;
    }

    private Button button(LinearLayout row, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        boolean talk=label.endsWith("nói");
        b.setBackground(rounded(talk?(label.startsWith("Tôi")?0xff60e6c1:0xff95c6ff):0xff233149));
        b.setTextColor(talk?0xff071526:0xffe7efff);
        b.setTextSize(14);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(dp(3),0,dp(3),0);
        LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(0,-2,1);
        size.setMargins(dp(4),dp(2),dp(4),dp(2));
        row.addView(b,size);
        return b;
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        state=(ConversationState)getLastNonConfigurationInstance();
        if(state==null)state=new ConversationState();
        if(saved!=null)language=saved.getInt("guest",1);
        output = new SpeechOutput(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff080f20);
        root.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        top = panel(root,0xff152c4c,180);
        LinearLayout options = new LinearLayout(this);
        root.addView(options);
        guest = new Spinner(this);
        String[] labels = new String[NAMES.length-1];
        for(int i=1;i<NAMES.length;i++) labels[i-1]=FLAGS[i]+" "+NAMES[i];
        guest.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
        guest.setSelection(language-1);
        options.addView(guest,new LinearLayout.LayoutParams(0,-2,1));
        auto = new CheckBox(this);
        auto.setText("Tự nhận diện");
        auto.setEnabled(Build.VERSION.SDK_INT>=34);
        options.addView(auto);
        LinearLayout actions = new LinearLayout(this);
        root.addView(actions);
        mine = button(actions,"Tôi nói",()->start(0));
        theirs = button(actions,"Khách nói",()->start(language));
        button(actions,"Dừng",()->stop("Đã dừng"));
        LinearLayout tools = new LinearLayout(this);
        root.addView(tools);
        review=new CheckBox(this);
        review.setText("Duyệt câu");
        review.setTextSize(13);
        tools.addView(review);
        if(saved!=null){
            review.setChecked(saved.getBoolean("review"));
            auto.setChecked(saved.getBoolean("auto"));
        }
        button(tools,"Gõ câu",this::typeText);
        button(tools,"Sao chép",()-> {
            StringBuilder s = new StringBuilder();
            for(ConversationState.Turn t:state.history())
                s.append(t.original.equals(t.source)?"":"Gốc: "+t.original+"\n").append(t.source).append("\n").append(t.target).append("\n\n");
            if(s.length()>0) getSystemService(ClipboardManager.class)
                    .setPrimaryClip(ClipData.newPlainText("LuxHome",s.toString()));
        });
        button(tools,"Xóa",()->new AlertDialog.Builder(this)
                .setTitle("Xóa toàn bộ hội thoại?")
                .setNegativeButton("Hủy",null)
                .setPositiveButton("Xóa",(dialog,which)-> {
            stop("Đã xóa");
            state.clear();
            render();
        }).show());
        status = new TextView(this);
        status.setMaxLines(2);
        status.setPadding(dp(10),dp(4),dp(10),dp(4));
        status.setTextColor(0xff9de6bb);
        status.setGravity(Gravity.CENTER);
        status.setText("Xin phép khách trước khi thu. Dịch vụ nhận giọng có thể gửi âm thanh qua mạng.");
        root.addView(status);
        bottom = panel(root,0xff103538,0);
        guest.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> p){}
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                if(language!=pos+1) {
                    stop("Đã đổi ngôn ngữ");
                    language=pos+1;render();
                }
            }
        });
        setContentView(root);
        render();
    }

    private void render() {
        SpannableStringBuilder vi=new SpannableStringBuilder(), foreign=new SpannableStringBuilder();
        for(ConversationState.Turn t:state.history()){
            boolean fromVi=t.sourceLanguage.equals("vi");
            if(!t.original.equals(t.source))
                appendLine(fromVi?vi:foreign,"Gốc: "+t.original);
            appendLine(vi,fromVi?t.source:t.target);
            appendLine(foreign,fromVi?t.target:t.source);
        }
        show(bottom,vi.length()==0?"🇻🇳  Tiếng Việt":vi);
        show(top,foreign.length()==0?FLAGS[language]+"  "+NAMES[language]:foreign);
    }

    private void appendLine(SpannableStringBuilder lines,String value){
        if(lines.length()>0){
            int start=android.text.TextUtils.lastIndexOf(lines, '\n')+1;
            lines.setSpan(new RelativeSizeSpan(.72f),start,lines.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            lines.setSpan(new ForegroundColorSpan(0xffa4bbce),start,lines.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            lines.append("\n");
        }
        lines.append(value);
    }

    private void show(TextView view,CharSequence text){
        view.setText(text);
        ScrollView scroll=(ScrollView)view.getParent();
        scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void start(int source){
        stop("");
        primary=source;
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},1);
            return;
        }
        if(!SpeechRecognizer.isRecognitionAvailable(this)){
            stop("Không có dịch vụ giọng nói. Chọn Gõ câu để dịch.");
            return;
        }
        guest.setEnabled(false);
        auto.setEnabled(false);
        active=true;
        input=new SpeechInput(this,new SpeechInput.Callback(){
            public void partial(String text){
                if(state.acceptsMicrophone()) status.setText(text);
            }
            public void result(String text,String tag){
                int src=primary;
                if(auto.isChecked()){
                    String code=Locale.forLanguageTag(tag).getLanguage();
                    if(code.equals(CODES[language])) src=language;
                    else if(code.equals("vi")) src=0;
                }
                if(review.isChecked())confirm(text,src);
                else translate(text,text,src);
            }
            public void error(int code){
                if(code==SpeechRecognizer.ERROR_NO_MATCH || code==SpeechRecognizer.ERROR_SPEECH_TIMEOUT){
                    status.setText("Chưa nghe rõ, vui lòng nói lại");
                    handler.postDelayed(()->listen(),700);
                } else stop("Lỗi mic "+code+". Thử tắt tự nhận diện và chọn người nói.");
            }
        });
        listen();
    }

    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        super.onRequestPermissionsResult(request,permissions,results);
        if(request==1) status.setText(results.length>0 && results[0]==PackageManager.PERMISSION_GRANTED
                ?"Đã cấp quyền mic. Chọn người nói để bắt đầu.":"Cần quyền mic để phiên dịch");
    }

    private void listen(){
        if(!active)return;
        state.start();
        status.setText("Đang nghe • "+NAMES[primary]);
        try {
            input.start(TAGS[primary],TAGS[primary==0?language:0],auto.isChecked());
        } catch(SecurityException e){
            stop("Không truy cập được mic. Kiểm tra quyền hoặc chọn Gõ câu.");
        }
    }

    @Override protected void onSaveInstanceState(Bundle out){
        out.putInt("guest",language);
        out.putBoolean("review",review.isChecked());
        out.putBoolean("auto",auto.isChecked());
        super.onSaveInstanceState(out);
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
                .setPositiveButton(NAMES[0],(d,w)->typed(edit,0))
                .setNegativeButton(NAMES[language],(d,w)->typed(edit,language))
                .setNeutralButton("Hủy",(d,w)->stop("Đã dừng"))
                .setOnCancelListener(d->stop("Đã dừng"))
                .show();
    }

    private void typed(EditText edit,int src){
        String text=edit.getText().toString();
        if(text.trim().isEmpty()){stop("Chưa nhập câu");return;}
        guest.setEnabled(false);
        auto.setEnabled(false);
        translate(text,text,src);
    }

    private void confirm(String original,int src){
        if(original==null || original.trim().isEmpty()){stop("Vui lòng nói lại");return;}
        if(!state.review())return;
        status.setText("Mic đã tạm dừng");
        EditText edit=new EditText(this);
        edit.setText(original);
        edit.setSelection(original.length());
        confirmation=new AlertDialog.Builder(this)
                .setTitle("Kiểm tra câu • "+NAMES[src])
                .setMessage("Đối chiếu tên, số tiền và diện tích. Câu gốc sẽ được giữ lại nếu bạn sửa."
                        +(src==0?ReviewHints.forVietnamese(original):""))
                .setView(edit)
                .setPositiveButton("Dịch",(dialog,which)->translate(original,edit.getText().toString(),src))
                .setNegativeButton("Nói lại",(dialog,which)->listen())
                .setOnCancelListener(dialog->stop("Đã dừng"))
                .show();
    }

    private void translate(String original,String text,int src){
        if(text==null || text.trim().isEmpty()){stop("Vui lòng nói lại");return;}
        long token=state.beginTranslation();
        if(token<0)return;
        int dst=src==0?language:0;
        mine.setEnabled(false);
        theirs.setEnabled(false);
        status.setText("Đang dịch • Lần đầu cần mạng để tải gói ngôn ngữ");
        engine.translate(text,CODES[src],CODES[dst]).addOnCompleteListener(task->{
            if(!task.isSuccessful()){
                if(state.translating(token))stop("Không dịch được. Kiểm tra kết nối mạng.");
                return;
            }
            String result=task.getResult();
            if(!state.translated(token,new ConversationState.Turn(original,text,result,CODES[src],CODES[dst])))return;
            render();
            status.setText("Đang đọc • "+NAMES[dst]);
            if(!output.speak(result,TAGS[dst],1f,()->{
                if(!active){stop("Đã dịch • Mic đã tắt");return;}
                if(state.resume(token)){
                    mine.setEnabled(true);
                    theirs.setEnabled(true);
                    if(auto.isChecked())primary=dst;
                    listen();
                }
            },()->stop("Giọng đọc bị gián đoạn. Chọn người nói để tiếp tục.")))stop("Đã dịch. Kiểm tra giọng đọc "+NAMES[dst]+" trên máy.");
        });
    }

    private void stop(String message){
        active=false;
        if(confirmation!=null){confirmation.dismiss();confirmation=null;}
        state.stop();
        handler.removeCallbacksAndMessages(null);
        if(input!=null){input.close();input=null;}
        output.stop();
        guest.setEnabled(true);
        auto.setEnabled(Build.VERSION.SDK_INT>=34);
        mine.setEnabled(true);
        theirs.setEnabled(true);
        status.setText(message);
    }

    @Override protected void onStop(){
        stop("Đã dừng");
        super.onStop();
    }

    @Override protected void onDestroy(){
        engine.close();
        output.close();
        super.onDestroy();
    }
}
