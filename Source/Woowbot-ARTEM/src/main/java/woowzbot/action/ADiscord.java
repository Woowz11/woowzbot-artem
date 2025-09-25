package woowzbot.action;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import woowzbot.Error;
import woowzbot.WB;

import java.time.OffsetDateTime;
import java.util.function.Consumer;

public class ADiscord {
    /** ID Woowz11 */
    public final long WoowzID = 495215150165524481L;

    /** ID сервера */
    public final long ServerID = 1339539221010055201L;

    /** Максимальная длина сообщения */
    public final int MaxMessageLength = 2000;

    /** Сервер */
    public Guild Server;

    /** Бот */
    public JDA Bot;

    /** Мёртвая аватарка */
    public final String DeadAvatar = "https://woowz11.github.io/woowzsite/source/discord_error.png";

    public void __Start(){
        Server = Bot.getGuildById(ServerID);
    }

    /** Получить текстовой канал */
    public TextChannel ChannelText(long ID){
        try{
            TextChannel C = Bot.getTextChannelById(ID);
            if(C == null){ throw new Error("Не найден канал!"); }
            return C;
        } catch (Exception e) {
            throw new Error("Не получилось получить текстовой канал по ID [" + ID + "]!", e);
        }
    }

    /** Получить сообщение */
    public void Message(long Channel, long ID, Consumer<Message> Getted){
        try{
            ChannelText(Channel).retrieveMessageById(ID).queue(Getted);
        } catch (Exception e) {
            throw new Error("Не получилось получить сообщение по ID [" + Channel + "/" + ID + "]!", e);
        }
    }

    /** Получить пользователя */
    public void User(long ID, Consumer<User> Getter){
        try{
            Bot.retrieveUserById(ID).queue(Getter);
        } catch (Exception e) {
            throw new Error("Не получилось получить пользователя по ID [" + ID + "]!", e);
        }
    }

    /* ======================================================== */

    /** Сколько пользователей на сервере */
    public int TotalUsers(){ return Server.getMemberCount(); }

    /** Делает сообщение для Embed */
    public String ForEmbed(String Message){
        return "```" + WB.String.Short(Message.replace('`','\''), 1024 - 3 * 2) + "```";
    }

    /* ======================================================== */

    /** Превратить в пинг пользователя */
    public String ToPing(long ID){
        return "<@" + ID + ">";
    }

    /** Получить пользователя из пинга */
    public long FromPing(String Ping){
        return Long.parseLong(Ping.replaceAll("[<@!>]", ""));
    }

    /** Превратить в ссылку на канал */
    public String ToLink(long ID){
        return "<#" + ID + ">";
    }

    /** Превратить в ссылку на сообщение */
    public String ToLink(long Channel, long ID){
        return "https://discord.com/channels/" + ServerID + "/" + Channel + "/" + ID;
    }

    /** Превратить в Timestamp */
    public String ToTimestamp(OffsetDateTime Time){
        return "<t:" + Time.toEpochSecond() + ":f>";
    }

    /** Превратить в пинг роли */
    public String ToRolePing(long ID){
        return "<@&" + ID + ">";
    }
}
