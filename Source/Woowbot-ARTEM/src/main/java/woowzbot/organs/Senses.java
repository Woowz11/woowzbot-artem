package woowzbot.organs;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class Senses extends ListenerAdapter {
    @Override public void onMessageReceived(MessageReceivedEvent EV) {
        Message Message = EV.getMessage();

        if (EV.getAuthor().isBot()) return;

        System.out.println(Message.getContentRaw());

        if (Message.getContentRaw().equals("!ping")) {
            EV.getChannel().sendMessage("Pong!").queue();
        }
    }

}
