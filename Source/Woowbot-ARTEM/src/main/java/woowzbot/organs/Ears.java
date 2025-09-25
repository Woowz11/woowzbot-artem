package woowzbot.organs;

import woowzbot.WB;

import java.util.Scanner;

/**
 * Слушает<br>
 * <b>Консоль</b>
 */
public class Ears {
    public static void __Start() {
        Thread CT = new Thread(() -> {
            Scanner Scanner = new Scanner(System.in);
            while(true){
                System.out.print("> ");
                String Input = Scanner.nextLine();

                if (Input.equalsIgnoreCase("stop")) {
                    Embryo.Kill();
                    break;
                } else if (Input.equalsIgnoreCase("crash")) {
                        Embryo.Crash();
                } else if (Input.startsWith("say ")) {
                    WB.Discord.ChannelText(1339940754013028455L).sendMessage(Input.substring(4)).queue();
                } else {
                    System.out.println("Неизвестная команда: " + Input);
                }
            }
        });

        CT.setDaemon(true);
        CT.start();
    }
}
