package woowzbot.organs;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import woowzbot.Error;
import woowzbot.WB;

public class Embryo {
    public static void GiveBirth(){
        try{
            JDA JDA = JDABuilder.createDefault(WB.Explorer.ReadResource("TOKEN"))
                    .enableIntents(GatewayIntent.getIntents(GatewayIntent.ALL_INTENTS))
                    .addEventListeners(new Senses())
                    .build();

            JDA.awaitReady();
        } catch (Exception e) {
            throw new Error("Произошла ошибка при рождении!", e);
        }
    }
}
