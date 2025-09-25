package woowzbot.organs;

import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import woowzbot.Error;
import woowzbot.WB;

/**
 * Отвечает за чувства бота<br>
 * <b>Детект сообщений и т.д</b>
 */
public class Senses extends ListenerAdapter {
    private boolean NotMyServer(long ServerID){ if(Embryo.__Crash){ throw new Error("Специальный сбой!"); } return ServerID != WB.Discord.ServerID; }

    /** Сообщение отправлено */
    @Override public void onMessageReceived(MessageReceivedEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        Memory.Audit.MessagePrinted(EV);
    }

    /** Сообщение изменено */
    @Override public void onMessageUpdate(MessageUpdateEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        Memory.Audit.MessageChanged(EV);
    }

    /** Сообщение было удалено */
    @Override public void onMessageDelete(MessageDeleteEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        Memory.Audit.MessageDeleted(EV);
    }

    /** Изменено содержимое войса */
    @Override public void onGuildVoiceUpdate(GuildVoiceUpdateEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        if(EV.getChannelLeft() != null){
            Memory.Audit.VoiceLeave(EV);
        }

        if(EV.getChannelJoined() != null){
            Memory.Audit.VoiceJoin(EV);
        }
    }

    /** Пользователь зашёл на сервер */
    @Override public void onGuildMemberJoin(GuildMemberJoinEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        Memory.Audit.UserJoin(EV);
    }

    /** Пользователь вышел с сервера */
    @Override public void onGuildMemberRemove(GuildMemberRemoveEvent EV){
        if(NotMyServer(EV.getGuild().getIdLong())){ return; }

        Memory.Audit.UserLeave(EV);
    }
}
