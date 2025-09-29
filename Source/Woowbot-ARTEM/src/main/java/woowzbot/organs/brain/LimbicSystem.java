package woowzbot.organs.brain;

import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import woowzbot.Error;
import woowzbot.WB;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Отвечает за приколы
 */
public class LimbicSystem {
    public static void Tick(){
        try{
            ChangeChannels();
        } catch (Exception e) {
            throw new Error("Произошла ошибка в лимбической системе!", e);
        }
    }

    public static void __Start(){
        for(long ID : List.of(
                1339940716318556190L,
                1339940782152618048L,
                1339935551293358112L,
                1339940754013028455L,
                1339940663512531078L
        )){
            TextChannels.add(WB.Discord.ChannelText(ID));
        }
    }

    /* ======================================================== */

    private static final List<TextChannel> TextChannels = new ArrayList<>();

    private static final List<String> GTCN_First  = List.of(
            "Админ"
    );
    private static final List<String> GTCN_Second = List.of(
            "Вообще нет желания шутить"
    );
    private static String GenerateTextChannelName(){
        return GTCN_First.get((int)(Math.random() * GTCN_First.size())) + GTCN_Second.get((int)(Math.random() * GTCN_Second.size()));
    }

    private static int ChangeChannelsTimer = Integer.MAX_VALUE;
    public static void ChangeChannels(){
        if(ChangeChannelsTimer > 3){
            ChangeChannelsTimer = 0;

            Collections.shuffle(TextChannels);

            for(TextChannel TC : TextChannels){
                TC.getManager().setPosition(0).queue();
                TC.getManager().setName("『💬』" + GenerateTextChannelName()).queue();
            }
        }
        ChangeChannelsTimer++;
    }
}
