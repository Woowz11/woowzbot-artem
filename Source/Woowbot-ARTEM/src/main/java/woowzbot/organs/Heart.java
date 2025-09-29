package woowzbot.organs;

import woowzbot.Logger;
import woowzbot.organs.brain.LimbicSystem;

public class Heart {
    public static void Tick(){
        try{
            LimbicSystem.Tick();
        } catch (Exception e) {
            Logger.Error("Произошла ошибка в сердце!", e);
        }
    }
}
