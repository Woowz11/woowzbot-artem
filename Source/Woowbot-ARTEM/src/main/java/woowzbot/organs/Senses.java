package woowzbot.organs;

import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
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
        Memory.Audit.MessagePrinted(EV);
    }

    /** Сообщение изменено */
    @Override public void onMessageUpdate(MessageUpdateEvent EV){
        Memory.Audit.MessageChanged(EV);
    }

    /** Сообщение было удалено */
    @Override public void onMessageDelete(MessageDeleteEvent EV){
        Memory.Audit.MessageDeleted(EV);
    }

    /** Изменено содержимое войса */
    @Override public void onGuildVoiceUpdate(GuildVoiceUpdateEvent EV){
        if(EV.getChannelJoined() != null){
            Memory.Audit.VoiceJoin(EV);
        }

        if(EV.getChannelLeft() != null){
            Memory.Audit.VoiceLeave(EV);
        }
    }
}
