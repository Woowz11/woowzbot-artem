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
            WB.Bot = JDABuilder.createDefault(WB.Explorer.ReadResource("TOKEN"))
                    .enableIntents(GatewayIntent.getIntents(GatewayIntent.ALL_INTENTS))
                    .addEventListeners(new Senses())
                    .build();

            WB.Bot.awaitReady();

            WB.SQL.__Start();
            Memory.Audit.__Start();

            Runtime.getRuntime().addShutdownHook(new Thread(Embryo::LastBreath));

            WB.Bot.awaitShutdown();

            LastBreath();
        } catch (Exception e) {
            throw new Error("Произошла ошибка при рождении!", e);
        }
    }

    private static boolean Died = false;
    private static void LastBreath(){
        try{
            if(Died){ return; } Died = true;

            WB.SQL.__Stop();

            System.out.println("БОТ УМЕР(((((");
        } catch (Exception e) {
            throw new Error("Произошла ошибка при последнем дыхании!", e);
        }
    }
}
