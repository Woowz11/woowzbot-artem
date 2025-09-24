package woowzbot.organs;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

/**
 * Отвечает за чувства бота<br>
 * <b>Детект сообщений и т.д</b>
 */
public class Senses extends ListenerAdapter {
    /** Сообщение отправлено */
    @Override public void onMessageReceived(MessageReceivedEvent EV){
        Message Message = EV.getMessage();

        Memory.Audit.MessagePrinted(Message);
    }

    @Override public void onMessageUpdate(MessageUpdateEvent EV){

    }

    /** Сообщение было удалено */
    @Override public void onMessageDelete(MessageDeleteEvent EV){
        Memory.Audit.MessageDeleted(EV);
    }
}
