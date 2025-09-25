package woowzbot.organs;

import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import woowzbot.Error;
import woowzbot.WB;

/**
 * Отвечает за рождение бота<br>
 * <b>Запуск бота</b>
 */
public class Embryo {
    public static void GiveBirth(){
        try{
            WB.Discord.Bot = JDABuilder.createDefault(WB.Explorer.ReadResource("TOKEN"))
                    .enableIntents(GatewayIntent.getIntents(GatewayIntent.ALL_INTENTS))
                    .addEventListeners(new Senses())
                    .build();
            WB.Discord.Bot.awaitReady();

            WB.Discord.__Start();
            Ears.__Start();

            WB.SQL.__Start();
            Memory.Audit.__Start();

            Runtime.getRuntime().addShutdownHook(new Thread(Embryo::__LastBreath));

            WB.Discord.Bot.awaitShutdown();

            __LastBreath();
        } catch (Exception e) {
            throw new Error("Произошла ошибка при рождении!", e);
        }
    }

    /** Останавливает бота */
    public static void Kill(){
        if(WB.Discord.Bot != null){ WB.Discord.Bot.shutdown(); }
    }

    private static boolean Died = false;
    public static void __LastBreath(){
        try{
            if(Died){ return; } Died = true;

            try{ Memory.Audit.__Stop(); }catch(Exception e){ System.out.println("Произошла ошибка при закрытии аудита!"); }
            WB.SQL.__Stop();

            System.out.println("БОТ УМЕР(((((");
        } catch (Exception e) {
            throw new Error("Произошла ошибка при последнем дыхании!", e);
        }
    }
}
