package woowzbot.action;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import woowzbot.Error;
import woowzbot.WB;

public class ADiscord {
    /** ID сервера */
    public final long ServerID = 1339539221010055201L;

    /** Максимальная длина сообщения */
    public final int MaxMessageLength = 2000;

    /** Получить текстовой канал */
    public TextChannel ChannelText(long ID){
        try{
            TextChannel C = WB.Bot.getTextChannelById(ID);
            if(C == null){ throw new Error("Не найден канал!"); }
            return C;
        } catch (Exception e) {
            throw new Error("Не получилось получить текстовой канал по ID [" + ID + "]!", e);
        }
    }

    /** Превратить в пинг пользователя */
    public String ToPing(long ID){
        return "<@" + ID + ">";
    }

    /** Превратить в ссылку на канал */
    public String ToLink(long ID){
        return "<#" + ID + ">";
    }

    /** Превратить в ссылку на сообщение */
    public String ToLink(Message M){
        return "https://discord.com/channels/" + ServerID + "/" + M.getChannelIdLong() + "/" + M.getIdLong();
    }

    /** Делает сообщение для Embed */
    public String ForEmbed(String Message){
        return "```" + WB.String.Short(Message.replace('`','\''), 1024 - 3 * 2) + "```";
    }
}
