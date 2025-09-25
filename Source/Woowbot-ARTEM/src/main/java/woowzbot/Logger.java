package woowzbot;

import woowzbot.action.ALogger;

public class Logger {
    public static void Info(Object Message             ){ WB.Logger.Print(Message, ALogger.PrintType.Info     , 0); }
    public static void Info(Object Message, Throwable e){ WB.Logger.Print(Message, ALogger.PrintType.Info  , e, 0); }

    public static void Warn(Object Message             ){ WB.Logger.Print(Message, ALogger.PrintType.Warn     , 0); }
    public static void Warn(Object Message, Throwable e){ WB.Logger.Print(Message, ALogger.PrintType.Warn  , e, 0); }

    public static void Error(Object Message             ){ WB.Logger.Print(Message, ALogger.PrintType.Error   , 0); }
    public static void Error(Object Message, Throwable e){ WB.Logger.Print(Message, ALogger.PrintType.Error, e, 0); }

    public static void Fatal(Object Message             ){ WB.Logger.Print(Message, ALogger.PrintType.Fatal   , 0); }
    public static void Fatal(Object Message, Throwable e){ WB.Logger.Print(Message, ALogger.PrintType.Fatal, e, 0); }

    public static void Debug(Object Message             ){ WB.Logger.Print(Message, ALogger.PrintType.Debug   , 0); }
    public static void Debug(Object Message, Throwable e){ WB.Logger.Print(Message, ALogger.PrintType.Debug, e, 0); }
}
