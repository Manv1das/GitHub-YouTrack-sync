package org.example;

import org.yaml.snakeyaml.Yaml;
import java.io.InputStream;
import java.util.Map;

public class Config {
    public String githubToken;
    public String githubOwner;
    public String githubRepo;
    public String ytBaseUrl;
    public String ytToken;
    public String ytProjectId;

    @SuppressWarnings("unchecked")
    public static Config load() throws Exception {
        Yaml yaml = new Yaml();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.yaml")) {
            if (in == null) throw new IllegalStateException("config.yaml not found");
            Map<String, Object> data = yaml.load(in);
            Config cfg = new Config();

            Map<String, Object> gh = (Map<String, Object>) data.get("github");
            Map<String, Object> yt = (Map<String, Object>) data.get("youtrack");

            cfg.githubToken = (String) gh.get("token");
            cfg.githubOwner = (String) gh.get("owner");
            cfg.githubRepo = (String) gh.get("repo");
            cfg.ytBaseUrl = (String) yt.get("baseUrl");
            cfg.ytToken = (String) yt.get("token");
            cfg.ytProjectId = (String) yt.get("projectId");

            return cfg;
        }
    }
}
