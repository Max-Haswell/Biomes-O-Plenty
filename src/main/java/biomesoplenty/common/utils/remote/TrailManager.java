package biomesoplenty.common.utils.remote;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import biomesoplenty.common.utils.BOPLogger;
import net.minecraft.util.ResourceLocation;

/**
 * Cosmetic player trails, downloaded from the Biomes O' Plenty repository.
 *
 * The list used to be fetched from a static initialiser without any timeout, so a slow or filtered
 * network could stall game start and the result was shared between threads through plain
 * {@link java.util.HashMap}s. It is now loaded in the background, with timeouts, into concurrent maps.
 */
public class TrailManager
{
    private static final String REMOTE_TRAILS_FILE = "https://raw.githubusercontent.com/Glitchfiend/BiomesOPlenty/master/trails.txt";

    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int READ_TIMEOUT_MS = 5000;

    public static final Map<UUID, String> trailsMap = new ConcurrentHashMap<UUID, String>();
    public static final Map<String, ResourceLocation> trailTextures = new ConcurrentHashMap<String, ResourceLocation>();

    private static final AtomicBoolean retrievalStarted = new AtomicBoolean(false);

    private TrailManager()
    {
    }

    /**
     * Starts loading the remote trail list on a background daemon thread. Safe to call more than once.
     */
    public static void loadAsync()
    {
        if (!retrievalStarted.compareAndSet(false, true)) return;

        Thread thread = new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                retrieveTrails();
            }
        }, "BiomesOPlenty-Trails");

        thread.setDaemon(true);
        thread.start();
    }

    public static void retrieveTrails()
    {
        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try
        {
            URL url = new URL(REMOTE_TRAILS_FILE);

            connection = (HttpURLConnection)url.openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("User-Agent", "BiomesOPlenty");

            reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));

            String line;

            while ((line = reader.readLine()) != null)
            {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("//")) continue;

                int separator = line.indexOf(':');

                if (separator <= 0 || separator == line.length() - 1)
                {
                    BOPLogger.warning("Skipping malformed trail entry: " + line);
                    continue;
                }

                String uuidText = line.substring(0, separator).trim();
                String trailName = line.substring(separator + 1).trim();

                try
                {
                    trailsMap.put(UUID.fromString(uuidText), trailName);
                }
                catch (IllegalArgumentException e)
                {
                    BOPLogger.warning("Skipping trail entry with invalid UUID: " + uuidText);
                    continue;
                }

                if (!trailTextures.containsKey(trailName)) trailTextures.put(trailName, null);
            }

            BOPLogger.info("Trail info successfully received from remote (" + trailsMap.size() + " entries).");
        }
        catch (Exception e)
        {
            BOPLogger.warning("There was an issue retrieving trail info from remote", e);
        }
        finally
        {
            try
            {
                if (reader != null) reader.close();
            }
            catch (Exception ignored)
            {
            }

            if (connection != null) connection.disconnect();
        }
    }
}
