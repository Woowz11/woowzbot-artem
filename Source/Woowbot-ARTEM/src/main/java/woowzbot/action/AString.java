package woowzbot.action;

public class AString {
    /** Сократить строку */
    public String Short(String S, int MaxLength, String End){
        if(S.length() <= MaxLength){ return S; }

        int CutLength = MaxLength - End.length();
        if(CutLength < 0){ CutLength = 0; }

        return S.substring(0, CutLength) + End;
    }
    /** Сократить строку */ public String Short(String S, int MaxLength){ return Short(S, MaxLength, "..."); }
    /** Сократить строку */ public String Short(String S){ return Short(S, 1024); }
}
