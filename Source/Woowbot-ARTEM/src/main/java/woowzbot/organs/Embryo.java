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

            Memory.Audit.__Install();
        } catch (Exception e) {
            throw new Error("Произошла ошибка при рождении!", e);
        }
    }
}
