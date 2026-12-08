package dev.nibirugamer.monetizeLinks.paper.stuff;

import com.google.gson.Gson;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.Style;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MntUtil {







    public static CommonConfiguration loadCfg(final File pl) {
        final CommonConfiguration c = new CommonConfiguration();
        c.addDefault("linkvertise_api_key", "00000");
        c.addDefault("click_text", "Click here to open.");


        final File dataDir = new File(pl.getParent() + "/LinkvertiseChatApi");
        final File cfg = new File(dataDir, "config.yml");
        try {
            dataDir.mkdirs();
            if (!cfg.exists()) {
                cfg.createNewFile();
                c.dumpYaml(cfg);
            }
            else {
                c.loadYaml(cfg);
                c.mergeDefaults();
                c.dumpYaml(cfg);
            }
        }
        catch (IOException ignored) {}
        return c;
    }
    public static void dumpData(final File pl, final CommonConfiguration c) {
        final File dataDir = new File(pl.getParent() + "/LinkvertiseChatApi");
        try {
            new File(dataDir, "config.yml").createNewFile();
            c.dumpYaml(new File(dataDir, "config.yml"));
        }
        catch (IOException ignored) {}
    }








}
