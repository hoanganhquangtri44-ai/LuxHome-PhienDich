package com.luxhome.phiendich;

import java.util.Locale;
import static com.luxhome.phiendich.LanguageCatalog.CODES;

final class LanguagePair {
    static final int[] SUPPORTED={0,1,2,3,4};
    int guest=1, owner=2;

    boolean supports(int id){
        for(int item:SUPPORTED)if(item==id)return true;
        return false;
    }

    void select(boolean upper,int id){
        if(!supports(id))return;
        if(upper){
            if(owner==id)owner=guest;
            guest=id;
        }else{
            if(guest==id)guest=owner;
            owner=id;
        }
    }

    int other(int id){
        if(id==owner)return guest;
        if(id==guest)return owner;
        throw new IllegalArgumentException("Language outside pair");
    }

    void restore(int savedGuest,int savedOwner,boolean reverse){
        if(!supports(savedGuest)||!supports(savedOwner)||savedGuest==savedOwner)return;
        guest=reverse?savedOwner:savedGuest;
        owner=reverse?savedGuest:savedOwner;
    }

    int preferred(){return includes(0)?0:owner;}

    int spoken(String text,String tag,int fallback){
        if(text==null)return identify(tag,fallback);
        String normalized=java.text.Normalizer.normalize(text,java.text.Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT);
        int vi=0,ru=0,zh=0,ko=0,latin=0;
        for(int i=0;i<normalized.length();i++){
            char c=normalized.charAt(i);
            if(c>='а'&&c<='я'||c=='ё')ru++;
            if(c>=0x4e00&&c<=0x9fff)zh++;
            if(c>=0xac00&&c<=0xd7a3)ko++;
            if(c>='a'&&c<='z')latin++;
            if(c>=0x1ea0&&c<=0x1ef9||"ăđơưâêô".indexOf(c)>=0)vi++;
        }
        // A clear script mismatch can occur when the recognizer keeps an earlier tag.
        if(vi>0 && ru+zh+ko==0 && includes(0))return 0;
        if(ru>=2 && ru>latin && includes(1))return 1;
        if(zh>=2 && zh>latin && includes(3))return 3;
        if(ko>=2 && ko>latin && includes(4))return 4;
        if(latin>=3 && ru+zh+ko==0 && includes(0)!=includes(2))return includes(0)?0:2;
        return identify(tag,fallback);
    }

    private boolean includes(int id){return guest==id||owner==id;}

    int identify(String tag,int fallback){
        String code=tag==null?"":Locale.forLanguageTag(tag).getLanguage();
        if(code.equals(CODES[owner]))return owner;
        if(code.equals(CODES[guest]))return guest;
        return fallback;
    }
}
