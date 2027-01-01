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

    int identify(String tag,int fallback){
        String code=tag==null?"":Locale.forLanguageTag(tag).getLanguage();
        if(code.equals(CODES[owner]))return owner;
        if(code.equals(CODES[guest]))return guest;
        return fallback;
    }
}
