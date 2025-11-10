import java.io.*;
import java.util.*;

public class ServerConfig {
    private String host = "localhost";
    private int port = 1234;

    public String getHost() { return host; }
    public int getPort() { return port; }

    // server_info.dat format:
    // HOST=localhost
    // PORT=1234
    public static ServerConfig load(String path) {
        ServerConfig cfg = new ServerConfig();
        File f = new File(path);
        if (!f.exists()) {
            System.out.println("[Client] Config file not found. Using defaults: " + cfg.host + ":" + cfg.port);
            return cfg;
        }
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
            String h = p.getProperty("HOST");
            String po = p.getProperty("PORT");
            if (h != null && !h.isBlank()) cfg.host = h.trim();
            if (po != null && !po.isBlank()) cfg.port = Integer.parseInt(po.trim());
            System.out.println("[Client] Loaded config: " + cfg.host + ":" + cfg.port);
        } catch (Exception e) {
            System.out.println("[Client] Failed to read config. Using defaults: " + cfg.host + ":" + cfg.port);
        }
        return cfg;
    }
}
