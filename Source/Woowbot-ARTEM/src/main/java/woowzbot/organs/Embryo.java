package woowzbot.organs;

import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import net.dv8tion.jda.api.hooks.IEventManager;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import woowzbot.Error;
import woowzbot.Logger;
import woowzbot.WB;
import woowzbot.action.ALogger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Отвечает за рождение бота<br>
 * <b>Запуск бота</b>
 */
public class Embryo {
    public static void GiveBirth(){
        try{
            Logger.Info("Запуск бота...");

            WB.Discord.Bot = JDABuilder.create(WB.Explorer.ReadResource("TOKEN"), GatewayIntent.getIntents(GatewayIntent.ALL_INTENTS))
                    .setChunkingFilter(ChunkingFilter.NONE)
                    .disableCache(CacheFlag.getPrivileged())
                    .setLargeThreshold(250)
                    .setEventManager(new CustomEventManager())
                    .addEventListeners(new Senses())
                    .build();
            WB.Discord.Bot.awaitReady();

            ALogger.__Start();
            WB.Discord.__Start();
            Ears.__Start();

            WB.SQL.__Start();
            Memory.Audit.__Start();

            Runtime.getRuntime().addShutdownHook(new Thread(Embryo::__LastBreath));

            Logger.Info("Бот запущен!");

            WB.Discord.Bot.awaitShutdown();

            __LastBreath();
        } catch (Exception e) {
            throw new Error("Произошла ошибка при рождении!", e);
        }
    }

    /** Останавливает бота */
    public static void Kill(){
        Logger.Info("Попытка остановить бота!");
        if(WB.Discord.Bot != null){
            Memory.Audit.BotStopped();
            WB.Discord.Bot.shutdown();
        }
    }

    /** Крашнуть бота */
    public static void Crash(){
        Logger.Info("Вызван сбой!");
        __Crash = true;
    }
    public static boolean __Crash = false;

    private static boolean Died = false;
    public static void __LastBreath(){
        try{
            if(Died){ return; } Died = true;
            Logger.Info("Остановка бота...");

            try{ Memory.Audit.__Stop(); }catch(Exception e){ Logger.Warn("Произошла ошибка при закрытии аудита!", e); }
            try{ WB.SQL.__Stop(); }catch(Exception e){ Logger.Warn("Произошла ошибка при закрытии SQL!", e); }

            Logger.Info("Бот остановлен!");
        } catch (Exception e) {
            throw new Error("Произошла ошибка при последнем дыхании!", e);
        }
    }

    private static class CustomEventManager implements IEventManager {
        private final CopyOnWriteArrayList<EventListener> Listeners = new CopyOnWriteArrayList<>();

        @Override public void register(Object L) {
            if (!(L instanceof EventListener)) {
                throw new Error("Listener не является EventListener!");
            }
            Listeners.add((EventListener) L);
        }

        @Override public void unregister(Object L) {
            Listeners.remove(L);
        }

        @Override public void handle(GenericEvent EV) {
            for (EventListener L : Listeners) {
                try {
                    L.onEvent(EV);
                } catch (Exception e) {
                    Logger.Error("Ошибка в событии: " + EV.getClass().getSimpleName(), e);
                }
            }
        }

        @Override public List<Object> getRegisteredListeners() {
            return new ArrayList<>(Listeners);
        }
    }
}
