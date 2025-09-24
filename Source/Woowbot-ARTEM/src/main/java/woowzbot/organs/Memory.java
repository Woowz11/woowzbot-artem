package woowzbot.organs;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.utils.FileUpload;
import woowzbot.Error;
import woowzbot.WB;

import java.awt.*;

public class Memory {
    public static class Audit{
        private static final long AuditChannelID = 1339933303775563857L;
        private static TextChannel AuditChannel;

        public static void __Start(){
            AuditChannel = WB.Discord.ChannelText(AuditChannelID);
        }

        public static void MessagePrinted(Message Message){
            try{
                if(Message.getChannelIdLong() == AuditChannelID || Message.getAuthor().isBot()){ return; }

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setColor(Color.GREEN);
                Embed.setTimestamp(Message.getTimeCreated());

                Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
                Embed.addField("Сообщение", WB.Discord.ToLink(Message), true);
                if(Message.getContentRaw().length() < 1024 - 3 * 2){
                    Embed.addField("Содержимое", Message.getContentRaw().isEmpty() ? "**Нет текстового содержимого**" : WB.Discord.ForEmbed(Message.getContentRaw()), false);
                }

                Embed.setFooter("А:" + Message.getAuthor().getIdLong() + "|С:" + Message.getIdLong() + "|К:" + Message.getChannelIdLong());

                if(!Message.getStickers().isEmpty()){
                    AuditChannel.sendMessageEmbeds(Embed.build()).setStickers(Message.getStickers()).queue();
                }else{
                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }

                if(Message.getContentRaw().length() >= 1024 - 3 * 2){
                    AuditChannel.sendMessage("```" + WB.String.Short(Message.getContentRaw(), WB.Discord.MaxMessageLength - 3 * 2) + "```").queue();
                }

                if(!Message.getAttachments().isEmpty()){
                    var Files = Message.getAttachments().stream()
                            .map(att -> {
                                String fileName = att.isSpoiler() ? "SPOILER_" + att.getFileName() : att.getFileName();
                                return FileUpload.fromData(att.getProxy().download().join(), fileName);
                            })
                            .toList();

                    AuditChannel.sendFiles(Files).queue();
                }
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщения в аудит!", e);
            }
        }

        public static void MessageDeleted(MessageDeleteEvent EV){
            try{

            } catch (Exception e) {
                throw new Error("Произошла ошибка при удалении сообщения в аудите!", e);
            }
        }
    }
}
