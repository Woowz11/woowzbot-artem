package woowzbot;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Embryo extends ListenerAdapter {
    public static void main(String[] args) throws Exception {
        String token = "MTQyMDQ5NTI0ODgzMTk0Mjg4OA.G2Wi75.mzcC5kZJNZXmwwdY3n2JgPUrqZEVqIA3nX92ZI"; // Храним токен в переменных окружения
        JDA jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(new Embryo())
                .build();
        jda.awaitReady();
        System.out.println("Бот запущен!");
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        Message msg = event.getMessage();

        if (event.getAuthor().isBot()) return;

        System.out.println(msg.getContentRaw());

        if (msg.getContentRaw().equals("!ping")) {
            event.getChannel().sendMessage("Pong!").queue();
        }
    }
}
