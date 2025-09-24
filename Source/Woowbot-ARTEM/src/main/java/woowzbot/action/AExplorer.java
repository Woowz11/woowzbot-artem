package woowzbot.action;

import woowzbot.Error;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class AExplorer {
    /** Прочитать файл из ресурсов */
    public String ReadResource(String Path) {
        ClassLoader CL = AExplorer.class.getClassLoader();
        try (InputStream IS = CL.getResourceAsStream(Path)) {
            if(IS == null){ throw new Error("Файл не найден!"); }

            try (BufferedReader Reader = new BufferedReader(new InputStreamReader(IS, StandardCharsets.UTF_8))) {
                return Reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            throw new Error("Произошла ошибка при чтении файла из ресурсов [" + Path + "]!", e);
        }
    }
}
