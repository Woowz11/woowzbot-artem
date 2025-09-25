package woowzbot.organs;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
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
                    "o", "INTEGER",
                    "a", "INTEGER"
            ));

            List<Map<String, Object>> Rows = WB.SQL.Read("audit");
            for(var Row : Rows){
                try{
                    long Original = (long) Row.get("o");
                    long Audit    = (long) Row.get("a");

                    Messages.put(Original, Audit);
                } catch (Exception e) {
                    System.out.println("Произошла ошибка при чтении данные об сообщении в аудите!");
                }
            }
        }

        public static void __Stop(){
            for(var M : Messages.entrySet()){
                WB.SQL.Write("audit", Map.of(
                        "o", M.getKey  (),
                        "a", M.getValue()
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
                Embed.setTitle("Сообщение - Добавлено");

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
                        .map(A -> FileUpload.fromData(A.getProxy().download().join(), "SPOILER_" + A.getFileName().replaceFirst("^SPOILER_", "")))
                        .toList();

                    AuditChannel.sendFiles(Files).queue();
                }
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщения [" + Message.getIdLong() + "] в аудит!", e);
            }
        }

        public static void MessageChanged(MessageUpdateEvent EV){
            Message Message = EV.getMessage();

            if(Message.getChannelIdLong() == AuditChannelID || Message.getAuthor().isBot()){ return; }

            if(Messages.containsKey(Message.getIdLong())){
                long AuditID = Messages.get(Message.getIdLong());

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Сообщение - Изменено");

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
                Embed.setTitle("Сообщение - Изменено");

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
            long ChannelID = EV.getChannel().getIdLong();

            try{
                if(ChannelID == AuditChannelID){
                    EV.getChannel().sendMessage("ТЫ **СУКА ЕБАННАЯ**!!! ТЫ НАХУЯ УДАЛЯЕШЬ СООБЩЕНИЯ из АУДИТА???\n# Я ТЕБЯ НАЙДУ ТВАРЬ ЕБАННАЯ 👊👊👊👊👊\nСнизу лог *дауна* ☺").queue();
                }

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
                        Embed.setTitle("Сообщение - Удалено");

                        Embed.setColor(Color.RED);
                        Embed.setTimestamp(OffsetDateTime.now());
                        Embed.setThumbnail(WB.Discord.ToAvatar(Author));

                        Embed.addField("Пользователь", WB.Discord.ToPing(Author), true);
                        Embed.addField("Аудит", WB.Discord.ToLink(AuditChannelID, AuditID), true);

                        Embed.setFooter("А:" + Author + "|К:" + ChannelID + "|С:" + MessageID);

                        WB.Discord.Server.retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).queue(Logs -> {
                            AuditLogEntry E = Logs.get(0);
                            User WhoDelete = E.getUser();

                            Embed.addField("Удалил", WB.Discord.ToPing(WhoDelete.getIdLong()), true);

                            AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                        }, e -> {
                            Embed.addField("Удалил", "**?**", true);
                            AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                        });
                    });

                    Messages.remove(MessageID);
                }else{
                    EmbedBuilder Embed = new EmbedBuilder();
                    Embed.setTitle("Сообщение - Удалено");

                    Embed.setColor(Color.RED);

                    Embed.addField("Сообщение", WB.Discord.ToLink(ChannelID, MessageID), true);
                    Embed.setFooter("К:" + ChannelID + "|С:" + MessageID);

                    WB.Discord.Server.retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).queue(Logs -> {
                        AuditLogEntry E = Logs.get(0);
                        User WhoDelete = E.getUser();

                        Embed.addField("Удалил", WB.Discord.ToPing(WhoDelete.getIdLong()), true);

                        AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                    }, e -> {
                        Embed.addField("Удалил", "**?**", true);
                        AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                    });
                }
            } catch (Exception e) {
                throw new Error("Произошла ошибка при удалении сообщения [" + MessageID + "] в аудите!", e);
            }
        }

        public static void VoiceJoin(GuildVoiceUpdateEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Войс - Зашёл");

                Embed.setColor(Color.GREEN);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(WB.Discord.ToAvatar(EV.getMember().getIdLong()));

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getMember().getIdLong()), true);
                Embed.addField("Канал", WB.Discord.ToLink(EV.getChannelJoined().getIdLong()), true);

                Embed.setFooter("А:" + EV.getMember().getIdLong() + "|К:" + EV.getChannelJoined().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь зашёл в войс в аудите!", e);
            }
        }

        public static void VoiceLeave(GuildVoiceUpdateEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Войс - Вышел");

                Embed.setColor(Color.RED);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(WB.Discord.ToAvatar(EV.getMember().getIdLong()));

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getMember().getIdLong()), true);
                Embed.addField("Канал", WB.Discord.ToLink(EV.getChannelLeft().getIdLong()), true);

                Embed.setFooter("А:" + EV.getMember().getIdLong() + "|К:" + EV.getChannelLeft().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь вышел из войса в аудите!", e);
            }
        }
    }
}
