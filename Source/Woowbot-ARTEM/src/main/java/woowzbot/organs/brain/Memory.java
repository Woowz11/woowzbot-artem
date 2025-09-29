package woowzbot.organs.brain;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.audit.ActionType;
import net.dv8tion.jda.api.audit.AuditLogEntry;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.guild.GuildUnbanEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleAddEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRoleRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateAvatarEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateTimeOutEvent;
import net.dv8tion.jda.api.events.guild.voice.GuildVoiceUpdateEvent;
import net.dv8tion.jda.api.events.message.MessageDeleteEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.MessageUpdateEvent;
import net.dv8tion.jda.api.utils.FileUpload;
import woowzbot.Error;
import woowzbot.Logger;
import woowzbot.WB;
import woowzbot.action.ASQL;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class Memory {
    public static class Audit{
        private static final long AuditChannelID = 1339933303775563857L;
        private static TextChannel AuditChannel;

        public static void __Start(){
            AuditChannel = WB.Discord.ChannelText(AuditChannelID);
            WB.SQL.Create("audit", Map.of(
                    "o", ASQL.Type.IntegerLong,
                    "a", ASQL.Type.IntegerLong
            ));

            List<Map<String, Object>> Rows = WB.SQL.Read("audit");
            for(var Row : Rows){
                try{
                    long Original = (long) Row.get("o");
                    long Audit    = (long) Row.get("a");

                    Messages.put(Original, Audit);
                } catch (Exception e) {
                    Logger.Error("Произошла ошибка при чтении данные об сообщении в аудите!", e);
                }
            }

            BotStarted();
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
                if(Message.getAuthor().isBot()){ return; }
                if(Message.getChannelIdLong() == AuditChannelID){
                    AuditChannel.sendMessage("# НЕ ПИШИ СЮДА УТЫРОК " + WB.Discord.ToPing(EV.getAuthor().getIdLong()) + " ЕБАННЫЙ!").setMessageReference(Message).queue();
                    return;
                }

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Сообщение - Добавлено 📩");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(Message.getTimeCreated());
                Embed.setThumbnail(Message.getAuthor().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
                Embed.addField("Сообщение", WB.Discord.ToLink(Message.getChannelIdLong(), Message.getIdLong()), true);
                if(Message.getContentRaw().length() < 1024 - 3 * 2){
                    Embed.addField("Содержимое", Message.getContentRaw().isEmpty() ? "**Нет текстового содержимого**" : WB.Discord.ForEmbed(Message.getContentRaw()), false);
                }

                Embed.setFooter("П:" + Message.getAuthor().getIdLong() + "|К:" + Message.getChannelIdLong() + "|С:" + Message.getIdLong());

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

            if(Message.getAuthor().isBot() || Message.getChannelIdLong() == AuditChannelID){ return; }

            EmbedBuilder Embed = new EmbedBuilder();
            Embed.setTitle("Сообщение - Изменено ✉🖊");

            Embed.setColor(WB.Info.ColorNeutral);

            if(Messages.containsKey(Message.getIdLong())){
                long AuditID = Messages.get(Message.getIdLong());

                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(Message.getAuthor().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(Message.getAuthor().getIdLong()), true);
                Embed.addField("До изменения", WB.Discord.ToLink(AuditChannelID, AuditID), true);

                if(Message.getContentRaw().length() < 1024 - 3 * 2){
                    Embed.addField("Содержимое", Message.getContentRaw().isEmpty() ? "**Нет текстового содержимого**" : WB.Discord.ForEmbed(Message.getContentRaw()), false);
                }

                Embed.setFooter("П:" + Message.getAuthor().getIdLong() + "|К:" + EV.getChannel().getIdLong() + "|С:" + Message.getIdLong());

                Messages.remove(Message.getIdLong());
                AuditChannel.sendMessageEmbeds(Embed.build()).queue(M -> Messages.put(Message.getIdLong(), M.getIdLong()));

                if(Message.getContentRaw().length() >= 1024 - 3 * 2){
                    AuditChannel.sendMessage("```" + WB.String.Short(Message.getContentRaw(), WB.Discord.MaxMessageLength - 3 * 2) + "```").queue();
                }
            }else{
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

                        long Author_ = -1;

                        for(MessageEmbed.Field F : Embed_.getFields()){
                            if(F.getName().equals("Пользователь")){
                                Author_ = WB.Discord.FromPing(F.getValue());
                            }
                        }

                        final long Author = Author_;

                        Consumer<User> Getter = A -> {
                            EmbedBuilder Embed = new EmbedBuilder();
                            Embed.setTitle("Сообщение - Удалено ✉🔥");

                            Embed.setColor(WB.Info.ColorBad);

                            Embed.setTimestamp(OffsetDateTime.now());
                            Embed.setThumbnail(A == null ? WB.Discord.DeadAvatar : A.getAvatarUrl());

                            Embed.addField("Пользователь", WB.Discord.ToPing(Author), true);
                            Embed.addField("Аудит", WB.Discord.ToLink(AuditChannelID, AuditID), true);

                            WB.Discord.Server.retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).queue(Logs -> {
                                AuditLogEntry E = Logs.get(0);
                                User WhoDelete = E.getUser();

                                Embed.addField("Удалил", WB.Discord.ToPing(WhoDelete.getIdLong()), true);

                                Embed.setFooter("К:" + ChannelID + "|С:" + MessageID + "|У:" + WhoDelete.getIdLong());

                                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                            }, e -> {
                                Embed.addField("Удалил", "**?**", true);

                                Embed.setFooter("К:" + ChannelID + "|С:" + MessageID);

                                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                            });
                        };

                        if(Author == -1){
                            Getter.accept(null);
                        }else{
                            WB.Discord.User(Author, Getter);
                        }
                    });

                    Messages.remove(MessageID);
                }else{
                    EmbedBuilder Embed = new EmbedBuilder();
                    Embed.setTitle("Сообщение - Удалено ✉🔥");

                    Embed.setColor(WB.Info.ColorBad);

                    Embed.addField("Сообщение", WB.Discord.ToLink(ChannelID, MessageID), true);

                    WB.Discord.Server.retrieveAuditLogs().type(ActionType.MESSAGE_DELETE).limit(1).queue(Logs -> {
                        AuditLogEntry E = Logs.get(0);
                        User WhoDelete = E.getUser();

                        Embed.addField("Удалил", WB.Discord.ToPing(WhoDelete.getIdLong()), true);

                        Embed.setFooter("К:" + ChannelID + "|С:" + MessageID + "|У:" + WhoDelete.getIdLong());

                        AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                    }, e -> {
                        Embed.addField("Удалил", "**?**", true);

                        Embed.setFooter("К:" + ChannelID + "|С:" + MessageID);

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
                Embed.setTitle("Войс - Зашёл ➡🎙");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getEntity().getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getEntity().getUser().getIdLong()), true);
                Embed.addField("Канал", WB.Discord.ToLink(EV.getChannelJoined().getIdLong()), true);

                Embed.setFooter("П:" + EV.getEntity().getUser().getIdLong() + "|К:" + EV.getChannelJoined().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь зашёл в войс в аудите!", e);
            }
        }

        public static void VoiceLeave(GuildVoiceUpdateEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Войс - Вышел ⬅🎙");

                Embed.setColor(WB.Info.ColorBad);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getEntity().getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getEntity().getUser().getIdLong()), true);
                Embed.addField("Канал", WB.Discord.ToLink(EV.getChannelLeft().getIdLong()), true);

                Embed.setFooter("П:" + EV.getEntity().getUser().getIdLong() + "|К:" + EV.getChannelLeft().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь вышел из войса в аудите!", e);
            }
        }

        public static void UserJoin(GuildMemberJoinEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Пользователь - Зашёл ➡🚪");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                Embed.addField("Создал аккаунт", WB.Discord.ToTimestamp(EV.getUser().getTimeCreated()), true);
                Embed.addField("Кол-во", (WB.Discord.TotalUsers() - 1) + " → " + WB.Discord.TotalUsers(), true);

                Embed.setFooter("П:" + EV.getUser().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь зашёл на сервер в аудите!", e);
            }
        }

        public static void UserLeave(GuildMemberRemoveEvent EV){
            try{
                WB.Discord.Server.retrieveAuditLogs().limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    boolean Kicked = E.getType().equals(ActionType.KICK) && E.getTargetIdLong() == EV.getUser().getIdLong();
                    boolean Banned = E.getType().equals(ActionType.BAN ) && E.getTargetIdLong() == EV.getUser().getIdLong();
                    String Reason = E.getReason();

                    EmbedBuilder Embed = new EmbedBuilder();
                    Embed.setTitle("Пользователь - " + (Kicked ? "Кикнут" : (Banned ? "Забанен" : "Вышел")) + " " + (Banned ? "🔒" : "⬅🚪"));

                    Embed.setColor(WB.Info.ColorBad);
                    Embed.setTimestamp(OffsetDateTime.now());
                    Embed.setThumbnail(EV.getUser().getAvatarUrl());

                    Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                    Embed.addField("Создал аккаунт", WB.Discord.ToTimestamp(EV.getUser().getTimeCreated()), true);
                    Embed.addField("Кол-во", (WB.Discord.TotalUsers() + 1) + " → " + WB.Discord.TotalUsers(), true);

                    if(Kicked || Banned){
                        Embed.addField("Исполнитель", WB.Discord.ToPing(E.getUserIdLong()), true);
                        Embed.setFooter("П:" + EV.getUser().getIdLong() + "|И:" + E.getUserIdLong());
                    }else{
                        Embed.setFooter("П:" + EV.getUser().getIdLong());
                    }

                    if(Reason != null){
                        Embed.addField("Причина", "```" + Reason + "```", false);
                    }

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь вышел с сервера в аудите!", e);
            }
        }

        public static void SendException(String Exception){
            if(WB.Discord.Bot == null){ return; }

            AuditChannel.sendMessage("```" + Exception + "```").queue();
        }

        private static long BotStartTime = 0;
        private static Message BotStartMessage;
        public static void BotStarted(){
            try{
                BotStartTime = System.currentTimeMillis();

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Бот - Запустился ❤");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(WB.Discord.Bot.getSelfUser().getAvatarUrl());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue(M -> {
                    BotStartMessage = M;
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что бот запустился в аудите!", e);
            }
        }

        public static void BotStopped(){
            try{
                long WT = System.currentTimeMillis() - BotStartTime;

                long S = (WT / (1000          )) % 60  ;
                long M = (WT / (1000 * 60     )) % 60  ;
                long H = (WT / (1000 * 60 * 60)) % 24  ;
                long D = (WT / (1000 * 60 * 60   * 24));

                String WorkTime = String.format("%d:%02d:%02d:%02d", D, H, M, S);

                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Бот - Остановлен ☠");

                Embed.setColor(WB.Info.ColorBad);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(WB.Discord.Bot.getSelfUser().getAvatarUrl());

                Embed.addField("Время работы", WorkTime, true);

                AuditChannel.sendMessageEmbeds(Embed.build()).setMessageReference(BotStartMessage).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что бот закрылся в аудите!", e);
            }
        }

        public static void UserUpdateNickname(GuildMemberUpdateNicknameEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Никнейм - Изменён 🏷️🖊");

                Embed.setColor(WB.Info.ColorNeutral);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                String NicknameOld = EV.getOldNickname() == null ? WB.Discord.ToPing(EV.getUser().getIdLong()) : "``" + EV.getOldNickname() + "``";
                String NicknameNew = EV.getNewNickname() == null ? WB.Discord.ToPing(EV.getUser().getIdLong()) : "``" + EV.getNewNickname() + "``";
                Embed.addField("Никнейм", NicknameOld + " → " + NicknameNew, true);

                Embed.setFooter("П:" + EV.getUser().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь изменил никнейм в аудите!", e);
            }
        }

        public static void UserUpdateAvatar(GuildMemberUpdateAvatarEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Аватар - Изменён 🖼🖊");

                Embed.setColor(WB.Info.ColorNeutral);
                Embed.setTimestamp(OffsetDateTime.now());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);

                Embed.setThumbnail(EV.getOldAvatarUrl() == null ? EV.getUser().getAvatarUrl() : EV.getOldAvatarUrl());
                Embed.setImage(EV.getNewAvatarUrl() == null ? EV.getUser().getAvatarUrl() : EV.getNewAvatarUrl());

                Embed.setFooter("П:" + EV.getUser().getIdLong());

                AuditChannel.sendMessageEmbeds(Embed.build()).queue();
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь изменил аватарку в аудите!", e);
            }
        }

        public static void UserRoleAdd(GuildMemberRoleAddEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Роль - Добавлена ➕🎖");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                String Footer;

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                List<Role> Roles = EV.getRoles();
                if(Roles.size() == 1){
                    Embed.addField("Роль", WB.Discord.ToRolePing(Roles.get(0).getIdLong()), true);
                    Footer = "П:" + EV.getUser().getIdLong() + "|Р:" + Roles.get(0).getIdLong();
                }else{
                    String Result = "";
                    for(Role R : Roles){
                        if(!Result.isEmpty()){ Result += " "; }
                        Result += WB.Discord.ToRolePing(R.getIdLong());
                    }
                    Embed.addField("Роль", Result, false);
                    Footer = "П:" + EV.getUser().getIdLong();
                }

                WB.Discord.Server.retrieveAuditLogs().type(ActionType.MEMBER_ROLE_UPDATE).limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    User WhoUpdate = E.getUser();

                    Embed.addField("Исполнитель", WB.Discord.ToPing(WhoUpdate.getIdLong()), true);

                    Embed.setFooter(Footer + "|И:" + WhoUpdate.getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }, e -> {
                    Embed.addField("Исполнитель", "**?**", true);

                    Embed.setFooter(Footer);

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователю добавлена роль в аудите!", e);
            }
        }

        public static void UserRoleRemove(GuildMemberRoleRemoveEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Роль - Убрана ➖🎖");

                Embed.setColor(WB.Info.ColorBad);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                String Footer;

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                List<Role> Roles = EV.getRoles();
                if(Roles.size() == 1){
                    Embed.addField("Роль", WB.Discord.ToRolePing(Roles.get(0).getIdLong()), true);
                    Footer = "П:" + EV.getUser().getIdLong() + "|Р:" + Roles.get(0).getIdLong();
                }else{
                    String Result = "";
                    for(Role R : Roles){
                        if(!Result.isEmpty()){ Result += " "; }
                        Result += WB.Discord.ToRolePing(R.getIdLong());
                    }
                    Embed.addField("Роль", Result, false);
                    Footer = "П:" + EV.getUser().getIdLong();
                }

                WB.Discord.Server.retrieveAuditLogs().type(ActionType.MEMBER_ROLE_UPDATE).limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    User WhoUpdate = E.getUser();

                    Embed.addField("Исполнитель", WB.Discord.ToPing(WhoUpdate.getIdLong()), true);

                    Embed.setFooter(Footer + "|И:" + WhoUpdate.getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }, e -> {
                    Embed.addField("Исполнитель", "**?**", true);

                    Embed.setFooter(Footer);

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что у пользователя убрана роль в аудите!", e);
            }
        }

        public static void UserMute(GuildMemberUpdateTimeOutEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Пользователь - Замучен 🔇");

                Embed.setColor(WB.Info.ColorBad);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                Embed.addField("Время", Duration.between(OffsetDateTime.now(), EV.getNewTimeOutEnd().plusSeconds(5)).toMinutes() + " минут", true);
                Embed.addField("Закончится", WB.Discord.ToTimestamp(EV.getNewTimeOutEnd()), true);

                WB.Discord.Server.retrieveAuditLogs().type(ActionType.MEMBER_UPDATE).limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    User WhoMade = E.getUser();

                    Embed.addField("Выполнил", WB.Discord.ToPing(WhoMade.getIdLong()), true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong() + "|В:" + WhoMade.getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }, e -> {
                    Embed.addField("Выполнил", "**?**", true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь был замучен в аудите!", e);
            }
        }

        public static void UserUnmute(GuildMemberUpdateTimeOutEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Пользователь - Размучен 🔊");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                WB.Discord.Server.retrieveAuditLogs().type(ActionType.MEMBER_UPDATE).limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    User WhoMade = E.getUser();

                    Embed.addField("Выполнил", WB.Discord.ToPing(WhoMade.getIdLong()), true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong() + "|В:" + WhoMade.getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }, e -> {
                    Embed.addField("Выполнил", "**?**", true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь был размучен в аудите!", e);
            }
        }

        public static void UserUnban(GuildUnbanEvent EV){
            try{
                EmbedBuilder Embed = new EmbedBuilder();
                Embed.setTitle("Пользователь - Разбанен 🔓");

                Embed.setColor(WB.Info.ColorGood);
                Embed.setTimestamp(OffsetDateTime.now());
                Embed.setThumbnail(EV.getUser().getAvatarUrl());

                Embed.addField("Пользователь", WB.Discord.ToPing(EV.getUser().getIdLong()), true);
                WB.Discord.Server.retrieveAuditLogs().type(ActionType.UNBAN).limit(1).queue(Logs -> {
                    AuditLogEntry E = Logs.get(0);
                    User WhoUpdate = E.getUser();

                    Embed.addField("Исполнил", WB.Discord.ToPing(WhoUpdate.getIdLong()), true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong() + "|И:" + WhoUpdate.getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                }, e -> {
                    Embed.addField("Исполнил", "**?**", true);

                    Embed.setFooter("П:" + EV.getUser().getIdLong());

                    AuditChannel.sendMessageEmbeds(Embed.build()).queue();
                });
            } catch (Exception e) {
                throw new Error("Произошла ошибка при добавлении сообщении о том что пользователь был разбанен в аудите!", e);
            }
        }
    }
}
