package woowzbot.action;

import woowzbot.Error;

import java.sql.Connection;
import java.sql.DriverManager;

public class ASQL {
    private Connection DataBase;

    public void __Start(){
        try{
            DataBase = DriverManager.getConnection("jdbc:sqlite:WOOWZBOT_DATABASE.db");
        } catch (Exception e) {
            throw new Error("Произошла ошибка при запуске SQL!", e);
        }
    }

    public void __Stop(){
        try{
            if(DataBase != null){ DataBase.close(); }
        } catch (Exception e) {
            throw new Error("Произошла ошибка при остановке SQL!", e);
        }
    }
}
