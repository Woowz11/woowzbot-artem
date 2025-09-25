package woowzbot;

import woowzbot.action.ADiscord;
import woowzbot.action.AExplorer;
import woowzbot.action.ASQL;
import woowzbot.action.AString;

public class WB {
    public static AString   String   = new AString  ();
    public static AExplorer Explorer = new AExplorer();
    public static ADiscord  Discord  = new ADiscord ();
    public static ASQL      SQL      = new ASQL     ();
}
