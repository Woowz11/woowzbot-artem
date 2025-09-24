package woowzbot;

public class Error extends RuntimeException {
    public Error(String Message){ super(Message); }
    public Error(String Message, Exception e){ super(Message, e); }
}
