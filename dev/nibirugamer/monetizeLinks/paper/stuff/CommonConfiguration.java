package dev.nibirugamer.monetizeLinks.paper.stuff;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class CommonConfiguration {

    private Map<Object, Object> configuration;
    private final Map<Object, Object> defaults;

    public CommonConfiguration() {
        this.configuration = new HashMap<>();
        this.defaults = new HashMap<>();
    }
    public void addDefault(final Object name, final Object val) {
        this.defaults.put(name, val);
    }
    public void loadYaml(final File f) throws IOException {
        final LoaderOptions loaderOptions = new LoaderOptions();
        final Yaml yaml = new Yaml(new SafeConstructor(loaderOptions));
        Object tmp;
        try (final FileInputStream fis = new FileInputStream(f)) {
            tmp =yaml.load(fis);
        }
        if (tmp instanceof Map) {
            this.configuration = (Map<Object, Object>)tmp;
        }
    }
    public Object get(final Object node, final Object valIfNotFound) {
        if (this.configuration.containsKey(node)) {
            return this.configuration.get(node);
        }
        if (this.defaults.containsKey(node)) {
            return this.defaults.get(node);
        }
        return valIfNotFound;
    }

    public void set(final Object node, final Object val) {
        this.configuration.put(node, val);
    }

    public String getString(final Object node) {
        return this.getString(node, "");
    }

    public String getString(final Object node, final String valIfNotFound) {
        return String.valueOf(this.get(node, valIfNotFound));
    }
    private Map<Object, Object> mergeDefaultsAndConfig() {
        final Map<Object, Object> s = new HashMap<Object, Object>();
        s.putAll(this.defaults);
        s.putAll(this.configuration);
        return s;
    }
    public void mergeDefaults() {
        this.configuration = this.mergeDefaultsAndConfig();
    }

    public void dumpYaml(final File f) throws IOException {
        try (final BufferedWriter s = new BufferedWriter(new FileWriter(f))) {
            final DumperOptions options = new DumperOptions();
            options.setIndent(4);
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            try {
                new Yaml(options).dump(this.mergeDefaultsAndConfig(), (Writer)s);
            }
            finally {
                s.flush();
                s.close();
            }
        }
    }

}
