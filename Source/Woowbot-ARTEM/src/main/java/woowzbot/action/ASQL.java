package woowzbot.action;

import woowzbot.Error;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ASQL {
    public enum Type{
        IntegerLong("INTEGER"),
        String     ("TEXT"   );

        public final String SQL;

        Type(String SQL){ this.SQL = SQL; }
    }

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

    /** Создать таблицу */
    public void Create(String Name, Map<String, Type> Columns){
        try{
            if(Columns == null || Columns.isEmpty()){ throw new Error("Не указаны колонки!"); }
            StringBuilder SQL = new StringBuilder("CREATE TABLE IF NOT EXISTS `" + Name + "` (");
            boolean First = true;
            for(var C : Columns.entrySet()){
                if(!First){ SQL.append(", "); }
                SQL.append(C.getKey()).append(" ").append(C.getValue().SQL);
                First = false;
            }
            SQL.append(");");

            try(var S = DataBase.createStatement()){
                S.execute(SQL.toString());
            }
        } catch (Exception e) {
            throw new Error("Произошла ошибка при создании SQL таблицы [" + Name + "]!", e);
        }
    }

    /** Записать */
    public void Write(String Name, Map<String, Object> Data){
        try{
            if(Data == null || Data.isEmpty()){ throw new Error("Нету данных!"); }

            StringBuilder Columns = new StringBuilder();
            StringBuilder Values  = new StringBuilder();
            List<Object> Params = new ArrayList<>();

            boolean First = true;
            for(var D : Data.entrySet()){
                if(!First){ Columns.append(", "); Values.append(", "); }
                Columns.append(D.getKey());
                Values.append("?");
                Params.add(D.getValue());
                First = false;
            }

            String SQL = "INSERT INTO `" + Name + "` (" + Columns + ") VALUES (" + Values + ");";

            try(PreparedStatement PS = DataBase.prepareStatement(SQL)){
                for(int i = 0; i < Params.size(); i++){
                    PS.setObject(i + 1, Params.get(i));
                }
                PS.executeUpdate();
            }
        } catch (Exception e) {
            throw new Error("Произошла ошибка при записи SQL данных в таблицу [" + Name + "]!", e);
        }
    }

    /** Прочитать все данные */
    public List<Map<String, Object>> Read(String Name){
        try{
            List<Map<String, Object>> Result = new ArrayList<>();
            String SQL = "SELECT * FROM `" + Name + "`;";

            try(Statement S = DataBase.createStatement(); ResultSet RS = S.executeQuery(SQL)){
                ResultSetMetaData Meta = RS.getMetaData();
                int CC = Meta.getColumnCount();

                while(RS.next()){
                    Map<String, Object> Row = new HashMap<>();
                    for(int i = 1; i <= CC; i++){
                        Row.put(Meta.getColumnName(i), RS.getObject(i));
                    }
                    Result.add(Row);
                }
            }

            return Result;
        } catch (Exception e) {
            throw new Error("Произошла ошибка при чтении SQL данных из таблицы [" + Name + "]!", e);
        }
    }
}
