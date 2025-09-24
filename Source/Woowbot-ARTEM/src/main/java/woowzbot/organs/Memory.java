package woowzbot.organs;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.utils.FileUpload;
import woowzbot.Error;
import woowzbot.WB;

import java.awt.*;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Memory {
    public static class Audit{
        private static final long AuditChannelID = 1339933303775563857L;
        private static TextChannel AuditChannel;

        public static void __Start(){
            AuditChannel = WB.Discord.ChannelText(AuditChannelID);
            WB.SQL.Create("audit", Map.of(
                    "o", "TEXT",
                    "a", "TEXT"
            ));

            List<Map<String, Object>> Rows = WB.SQL.Read("audit");
            for(var Row : Rows){
                try{
                    long Original = Long.parseLong(Row.get("o").toString());
                    long Audit    = Long.parseLong(Row.get("a").toString());

                    Messages.put(Original, Audit);
                } catch (Exception e) {
                    System.out.println("Произошла ошибка при чтении данные об сообщении в аудите!");
                }
            }
        }

        public static void __Stop(){
            for(var M : Messages.entrySet()){
                WB.SQL.Write("audit", Map.of(
                        "o", String.valueOf(M.getKey()),
                        "a", String.valueOf(M.getValue())
                ));
            }
            Messages.clear();
        }

        private static final Map<Long, Long> Messages = new HashMap<>();

        private static void MessagePrintedCache(Message Original, Message Audit){
            Messages.put(Original.getIdLong(), Audit.getIdLong());
        }

        public static void MessagePrinted(MessageReceivedEvent EV){
            Message Message = EV.getMessage();

            try{
                if(Message.getChannelIdLong() == AuditChannelID || Message.getAuthor().isBot()){ return; }

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setColor(Color.GREEN);
                Embed.setTimestamp(Message.getTimeCreated());
                Embed.setThumbnail(WB.Discord.ToAvatar(Message.getAuthor().getIdLong()));

                Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
                Embed.addField("Сообщение", WB.Discord.ToLink(Message.getChannelIdLong(), Message.getIdLong()), true);
                if(Message.getContentRaw().length() < 1024 - 3 * 2){
                    Embed.addField("Содержимое", Message.getContentRaw().isEmpty() ? "**Нет текстового содержимого**" : WB.Discord.ForEmbed(Message.getContentRaw()), false);
                }

                Embed.setFooter("А:" + Message.getAuthor().getIdLong() + "|К:" + Message.getChannelIdLong() + "|С:" + Message.getIdLong());

                if(!Message.getStickers().isEmpty()){
                    AuditChannel.sendMessageEmbeds(Embed.build()).setStickers(Message.getStickers()).queue(M -> {
                        MessagePrintedCache(Message, M);
                    });
                }else{
                    AuditChannel.sendMessageEmbeds(Embed.build()).queue(M -> {
                        MessagePrintedCache(Message, M);
                    });
                }

                if(Message.getContentRaw().length() >= 1024 - 3 * 2){
                    AuditChannel.sendMessage("```" + WB.String.Short(Message.getContentRaw(), WB.Discord.MaxMessageLength - 3 * 2) + "```").queue();
                }

                if(!Message.getAttachments().isEmpty()){
                    var Files = Message.getAttachments().stream()
                            .map(att -> {
                                String FileName = att.isSpoiler() ? "SPOILER_" + att.getFileName() : att.getFileName();
                                return FileUpload.fromData(att.getProxy().download().join(), FileName);
                            })
                            .toList();

                    AuditChannel.sendFiles(Files).queue();
                }
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщения [" + Message.getIdLong() + "] в аудит!", e);
            }
        }

        public static void MessageChanged(MessageUpdateEvent EV){
            Message Message = EV.getMessage();
            if(Messages.containsKey(Message.getIdLong())){
                long AuditID = Messages.get(Message.getIdLong());

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setColor(Color.YELLOW);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(WB.Discord.ToAvatar(Message.getAuthor().getIdLong()));

                Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
                Embed.addField("До изменения", WB.Discord.ToLink(AuditChannelID, AuditID), true);

                if(Message.getContentRaw().length() < 1024 - 3 * 2){
                    Embed.addField("Содержимое", Message.getContentRaw().isEmpty() ? "**Нет текстового содержимого**" : WB.Discord.ForEmbed(Message.getContentRaw()), false);
                }

                Embed.setFooter("А:" + Message.getAuthor().getIdLong() + "|К:" + EV.getChannel().getIdLong() + "|С:" + Message.getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue(M -> {
                    Messages.put(Message.getIdLong(), M.getIdLong());
                });

                if(Message.getContentRaw().length() >= 1024 - 3 * 2){
                    AuditChannel.sendMessage("```" + WB.String.Short(Message.getContentRaw(), WB.Discord.MaxMessageLength - 3 * 2) + "```").queue();
                }
            }else{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setColor(Color.YELLOW);

                Embed.addField("Сообщение", WB.Discord.ToLink(EV.getChannel().getIdLong(), Message.getIdLong()), true);
                Embed.setFooter("К:" + EV.getChannel().getIdLong() + "|С:" + Message.getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            }
            try{

            } catch (Exception e) {
                throw new Error("Произошла ошибка при изменении сообщения [" + Message.getIdLong() + "] в аудите!", e);
            }
        }

        public static void MessageDeleted(MessageDeleteEvent EV){
            long MessageID = EV.getMessageIdLong();

            try{
                if(Messages.containsKey(MessageID)){
                    long AuditID = Messages.get(MessageID);
                    WB.Discord.Message(AuditChannelID, AuditID, AuditMessage -> {
                        MessageEmbed Embed_ = AuditMessage.getEmbeds().get(0);

                        long Author = -1;

                        for(MessageEmbed.Field F : Embed_.getFields()){
                            if(F.getName().equals("Пользователь")){
                                Author = WB.Discord.FromPing(F.getValue());
                            }
                        }

                        EmbedBuilder Embed = new EmbedBuilder();
                        Embed.setColor(Color.RED);
                        Embed.setTimestamp(OffsetDateTime.now());
                        Embed.setThumbnail(WB.Discord.ToAvatar(Author));

                        Embed.addField("Пользователь", WB.Discord.ToPing(Author), true);
                        Embed.addField("Аудит", WB.Discord.ToLink(AuditChannelID, AuditID), true);

                        Embed.setFooter("А:" + Author + "|К:" + EV.getChannel().getIdLong() + "|С:" + MessageID);

                        AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                    });

                    Messages.remove(MessageID);
                }else{
                    EmbedBuilder Embed = new EmbedBuilder();
                    Embed.setColor(Color.RED);

                    Embed.addField("Сообщение", WB.Discord.ToLink(EV.getChannel().getIdLong(), MessageID), true);
                    Embed.setFooter("К:" + EV.getChannel().getIdLong() + "|С:" + MessageID);

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }
            } catch (Exception e) {
                throw new Error("Произошла ошибка при удалении сообщения [" + MessageID + "] в аудите!", e);
            }
        }
    }
}
