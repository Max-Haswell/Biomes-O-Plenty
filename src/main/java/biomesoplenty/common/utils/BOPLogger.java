package biomesoplenty.common.utils;

import biomesoplenty.common.configuration.BOPConfigurationMain;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BOPLogger
{
    private static Logger bopLogger = LogManager.getLogger("BiomesOPlenty");

    public static void log(Level level, String format, Object... data)
    {
        bopLogger.log(level, format, data);
    }

    public static void severe(String format, Object... data)
    {
        log(Level.ERROR, format, data);
    }

    public static void warning(String format, Object... data)
    {
        log(Level.WARN, format, data);
    }

    public static void info(String format, Object... data)
    {
        log(Level.INFO, format, data);
    }

    public static void fine(String format, Object... data)
    {
        log(Level.DEBUG, format, data);
    }

    public static void finer(String format, Object... data)
    {
        log(Level.TRACE, format, data);
    }

    /**
     * Verbose output that only appears when "Debug Mode" is enabled in the Biomes O' Plenty config.
     */
    public static void debug(String format, Object... data)
    {
        if (BOPConfigurationMain.debugMode)
        {
            log(Level.INFO, "[Debug] " + format, data);
        }
    }

    public static Logger getLogger()
    {
        return bopLogger;
    }
}
