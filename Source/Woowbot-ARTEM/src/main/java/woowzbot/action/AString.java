package woowzbot.action;

import woowzbot.Error;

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

    public enum PadDirection{ Left, Center, Right; }

    public String Pad(Object O, int TargetLength, char C, PadDirection Direction){
        try {
            String S = String(O);
            if (TargetLength <= 0) { throw new Error("Указанная длина не может быть <= 0!"); }

            int Needed = TargetLength - S.length();
            if (Needed <= 0) { return S; }

            switch (Direction){
                case Left  -> {
                    return String.valueOf(C).repeat(Needed) + S;
                }
                case Right -> {
                    return  S + String.valueOf(C).repeat(Needed);
                }
                default -> {
                    int Left  = Needed / 2   ;
                    int Right = Needed - Left;
                    return String.valueOf(C).repeat(Left) + S + String.valueOf(C).repeat(Right);
                }
            }
        } catch (Exception e) {
            throw new Error("Произошла ошибка с Pad! Pad(\"" + String(O) + "\", " + TargetLength + ", '" + C + "', " + Direction + ");", e);
        }
    }
    public String Pad(Object O, int TargetLength, char C){ return Pad(O, TargetLength, C, PadDirection.Right); }

    public String String(Object O){
        return O == null ? "null" : O.toString();
    }
}
