package woowzbot.organs;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import woowzbot.WB;

import java.awt.*;

public class Memory {
    public static class Audit{
        private static final long AuditChannelID = 1339933303775563857L;
        private static TextChannel AuditChannel;

        public static void __Install(){
            AuditChannel = WB.Discord.ChannelText(AuditChannelID);
        }

        public static void MessagePrinted(Message Message){
            if(Message.getChannelIdLong() == AuditChannelID || Message.getAuthor().isBot()){ return; }

            EmbedBuilder Embed = new EmbedBuilder();
            Embed.setColor(Color.GREEN);
            Embed.setTimestamp(Message.getTimeCreated());

            Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
            Embed.addField("Сообщение", WB.Discord.ToLink(Message), true);
            Embed.addField("Содержимое", WB.Discord.ForEmbed(Message.getContentRaw()), false);

            Embed.setFooter("А:" + Message.getAuthor().getIdLong() + "|С:" + Message.getIdLong() + "|К:" + Message.getChannelIdLong());

            AuditChannel.sendMessageEmbeds(Embed.build()).queue();
        }
    }
}
