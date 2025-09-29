package woowzbot.action;

import woowzbot.Logger;
import woowzbot.WB;
import woowzbot.organs.brain.Memory;

import java.awt.*;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ALogger { public ALogger(){ __Start(); }

    public static void __Start(){
        try{
            System.setOut(new STOut(false));
            System.setErr(new STOut(true ));

            Thread.setDefaultUncaughtExceptionHandler((T, e) -> {
                try{
                    Logger.Error("Не зарегистрированная ошибка в потоке [" + T.getName() + "]!", e);
                } catch (Exception ex) {
                    e.printStackTrace();
                    System.err.println("Ниже ошибка, почему не получилось отправить не зарегистрированную ошибку...");
                    ex.printStackTrace();
                }
            });
        } catch (Exception e) {
            throw new Error("Произошла ошибка при создании логирования!", e);
        }
    }

    private static final String DefaultANSI = "\u001B[0m";
    
    /** Типы сообщений */
    public enum PrintType{
        Info ("I", java.awt.Color.WHITE       , "\u001B[0m"   , true ),
        Warn ("W", java.awt.Color.YELLOW      , "\u001B[33m"  , true ),
        Error("E", java.awt.Color.RED         , "\u001B[31m"  , true ),
        Fatal("F", java.awt.Color.RED.darker(), "\u001B[31;1m", true ),
        Debug("D", java.awt.Color.CYAN        , "\u001B[36m"  , false);
    
        public final String  Tag             ;
        public final java.awt.Color Color    ;
        public final String  ANSIColor       ;
        public final boolean SaveToLog       ;
    
        PrintType(String Tag, Color Color, String ANSIColor, boolean SaveToLog){ this.Tag = Tag; this.Color = Color; this.ANSIColor = ANSIColor; this.SaveToLog = SaveToLog; }
    }
    
    /** Тип потока */
    public enum ThreadType{
        Unknown("?", java.awt.Color.GRAY           , "\u001B[90m"),
        Client ("C", java.awt.Color.BLUE.brighter(), "\u001B[36m"),
        Server ("S", java.awt.Color.ORANGE         , "\u001B[33m");
    
        public final String Tag      ;
        public final Color  Color    ;
        public final String ANSIColor;
    
        ThreadType(String Tag, Color Color, String ANSIColor){ this.Tag = Tag; this.Color = Color; this.ANSIColor = ANSIColor; }
    }
    
    private static final DateTimeFormatter TimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss:SSS");
    private static final Pattern           P          = Pattern.compile       ("<\\[(.*?)]>");
    private static       int               LastSize   = 0                                          ;
    private String Decorate(String Message, PrintType PT, int Skip, boolean ANSIColors){
        StackTraceElement[] Stack = Thread.currentThread().getStackTrace();
        StackTraceElement S = Stack.length > Skip ? Stack[Skip] : null;
    
        String ANSI_Default = ANSIColors ? DefaultANSI  : "";
        String ANSI_Color   = ANSIColors ? PT.ANSIColor : "";
    
        String M = "null";
        if(S != null && !S.isNativeMethod() && S.getFileName() != null && !S.getFileName().isEmpty()){ M = S.getFileName() + ":" + S.getLineNumber(); }
    
        String PrefixS = ":" + ANSI_Color + "[" + LocalDateTime.now().format(TimeFormat) + "][";
        String PrefixE = "]: ";
    
        String Result = "";
    
        boolean First = true;
        String M_ = M;
        for (String Line : Message.split("\n")){
            Matcher M__ = P.matcher(Line);
            if(M__.find()){
                M_ = M__.group(1);
                Line = M__.replaceFirst("");
            }
    
            Result += ANSI_Default;
            if(First){
                Result += PT.Tag;
                First = false;
            }else{
                Result += "\n~";
            }
    
            if(LastSize < M_.length()){ LastSize = M_.length(); }
    
            Result += PrefixS + WB.String.Pad(".(" + M_ + ")", LastSize + 3, '·', AString.PadDirection.Center) + PrefixE + Line + ANSI_Default;
        }
    
        return Result;
    }
    
    PrintStream Console = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
    public void Print(Object Message, PrintType PT, int Skip){
        Console.println(Decorate(WB.String.String(Message), PT, 4 + Skip, true));
    
        if(PT.SaveToLog){
    
        }
    }
    
    public void Print(Object Message, PrintType PT, Throwable E, int Skip){
        String Exception = ExceptionInfo(E);
        Print(Message + "\n" + Exception, PT, Skip + 1);
        Memory.Audit.SendException(Exception);
    }
    
    public String ThrowableInfo(Throwable T){
        String Message = T.getLocalizedMessage();
        if(Message == null || Message.equals("null")){ Message = T.getMessage()          ; }
        if(Message == null || Message.equals("null")){ Message = T.getClass  ().getName(); }
    
        String Stack = "NULL";
        StackTraceElement[] S = T.getStackTrace();
        if(S.length > 0){
            StackTraceElement Top = S[0];
            if(Top != null){
                Stack = Top.getFileName() + ":" + Top.getLineNumber();
            }
        }
    
        return "<[" + Stack + "]>" + Message;
    }
    
    public String ExceptionInfo(Throwable E){
        List<Throwable> Ts = new ArrayList<>();
        Throwable T = E;
        while(T != null){
            Ts.add(T);
            T = T.getCause();
        }
        Collections.reverse(Ts);
    
        String Message = ":" + WB.String.Pad(": Ошибок x" + (Ts.size()) + ":", 8 + 13 + 8, '=', AString.PadDirection.Center) + ":";
    
        for(Throwable T_ : Ts){ Message += "\n" + ThrowableInfo(T_); }
    
        return Message;
    }
    
    public static class STOut extends PrintStream {
        private final boolean ThatError;
        public STOut(boolean ThatError){ super(new OutputStream(){ @Override public void write(int b){}}, true, StandardCharsets.UTF_8); this.ThatError = ThatError; }
    
        @Override public void println(String Message){ WB.Logger.Print(Message, ThatError ? PrintType.Error : PrintType.Info, 0); }
        @Override public void println(Object Message){ println(String.valueOf(Message)); }
        @Override public void print  (String Message){ println(Message); }
    }
}
