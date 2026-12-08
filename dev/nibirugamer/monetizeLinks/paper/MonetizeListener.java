package dev.nibirugamer.monetizeLinks.paper;

import dev.nibirugamer.monetizeLinks.paper.stuff.CommonConfiguration;
import dev.nibirugamer.monetizeLinks.paper.stuff.MntUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class MonetizeListener extends JavaPlugin implements Listener {
    private static final String regex =
            "(?<![@.\\w-])" +
                    "(?:" +
                    "(?:(?:https?|ftp)://|mailto:)[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]" +
                    "|" +
                    "(?:www\\.)?(?:[a-zA-Z0-9-]+\\.)+(?:sk|cz|com|org|net|eu|io|info|biz|me|tv|co)(?:/[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|])?" +
                    ")";
    private static final Pattern urlpattern =
            Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    private final Map<String, String> shortUrlCache = new ConcurrentHashMap<>();
    private static final long SYNC_TIMEOUT_SECONDS = 15;
    private static CommonConfiguration configuration;


    @Override
    public void onEnable() {
        MonetizeListener.configuration = MntUtil.loadCfg(this.getFile());
        MntUtil.dumpData(this.getFile(), MonetizeListener.configuration);
        getServer().getPluginManager().registerEvents(this, this);

        // Plugin startup logic
    }
    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!event.getPlayer().hasPermission("mnl.bypass")) {
            event.renderer((source, sourceDisplayName, message, viewer) -> {

                Component replaced = message.replaceText(
                        TextReplacementConfig.builder()
                                .match(urlpattern)
                                .replacement((matchResult, builder) -> {
                                    String originalUrl = matchResult.group();


                                    String normalized = originalUrl;
                                    if (!normalized.matches("^(?i)(https?://|ftp://|mailto:).*")) {
                                        normalized = "https://" + normalized;
                                    }


                                    String finalUrl = getOrShorten(normalized);


                                    return Component.text(finalUrl)
                                            .color(NamedTextColor.AQUA)
                                            .clickEvent(ClickEvent.openUrl(finalUrl))
                                            .hoverEvent(HoverEvent.showText(
                                                    Component.text(configuration.getString("click_text"))));
                                })
                                .build()
                );

                return Component.text()
                        .append(sourceDisplayName)
                        .append(Component.text(": "))
                        .append(replaced)
                        .build();
            });
        }
    }

    private String getOrShorten(String normalized) {
        String cached = shortUrlCache.get(normalized);
        if (cached != null) return cached;

        try {
            String shortened = CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return shortenUrl(normalized);
                        } catch (Exception e) {
                            getLogger().warning("Shortening failed: " + normalized
                                    + " – " + e.getMessage());
                            return null;
                        }
                    })
                    .get(SYNC_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (shortened != null && !shortened.isEmpty()) {
                shortUrlCache.put(normalized, shortened);
                return shortened;
            }
        } catch (Exception e) {
            getLogger().warning("Timeout/error: " + normalized
                    + " – " + e.getMessage());
        }
        return normalized;
    }



    private String shortenUrl(String originalUrl) throws Exception {
        byte[] encoded = originalUrl.getBytes(StandardCharsets.UTF_8);
        String encodedm = Base64.getEncoder().encodeToString(encoded);


        if(configuration.getString("linkvertise_api_key").isEmpty()){
            String toconvert = "https://nibirugamer.dev/api/lv.php?a="
                    + "46254" + "?s=" + encodedm;
            return shortenWithUlvis(toconvert);

        }

        if(configuration.getString("linkvertise_api_key").equals("00000")){
            String toconvert = "https://nibirugamer.dev/api/lv.php?a="
                    + "46254" + "?s=" + encodedm;
            return shortenWithUlvis(toconvert);
        }
        if(!configuration.getString("linkvertise_api_key").equals("00000")){
            String toconvert = "https://nibirugamer.dev/lv.php?a="
                    + configuration.getString("linkvertise_api_key") + "?s=" + encodedm;
            return shortenWithUlvis(toconvert);
        }


        return null;



    }
    private String shortenWithUlvis(String longUrl) {
        try {
            String apiUrl = "https://ulvis.net/api.php?url=" + longUrl + "&private=1";
            HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                return response.toString().trim();
            } else {
                getLogger().warning("Failed to shorten URL: " + longUrl + " (Response Code: " + responseCode + ")");
            }
        } catch (Exception e) {
            getLogger().severe("Error while shortening URL: " + e.getMessage());
        }

        return null;
    }

    @Override
    public void onDisable() {
        configuration = null;
        // Plugin shutdown logic
    }
}
