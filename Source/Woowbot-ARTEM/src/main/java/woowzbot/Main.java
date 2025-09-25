package woowzbot;

import woowzbot.organs.Embryo;

public class Main {
    public static void main(String[] Args){
        try{
            Embryo.GiveBirth();
        } catch (Exception e) {
            Logger.Error("Ошибка при запуске!", e);
            Embryo.__LastBreath();
        }
    }
}
