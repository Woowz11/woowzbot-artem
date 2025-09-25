package woowzbot;

import woowzbot.organs.Embryo;

public class Main {
    public static void main(String[] Args){
        try{
            Embryo.GiveBirth();
        } catch (Exception e) {
            System.out.println("ОШИБКА ПРИ ЗАПУСКЕ!");
            Embryo.__LastBreath();
            e.printStackTrace();
        }
    }
}
