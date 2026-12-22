package ma.gymapp;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.Reader;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.Executors;
import ma.gymapp.dao.JpaUtil;
import ma.gymapp.web.FileHandler;
import ma.gymapp.web.WebHandler;

/** Point de départ : lit la configuration puis démarre le serveur web. */
public class Main {
    public static void main(String[] args) throws Exception {
        Properties config = readConfig();
        int port = Integer.parseInt(config.getProperty("server.port"));

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        JpaUtil jpa = new JpaUtil(config);

        server.createContext("/", new WebHandler(jpa, config));
        server.createContext("/style.css", new FileHandler("style.css", "text/css"));
        server.createContext("/icons.svg", new FileHandler("icons.svg", "image/svg+xml"));
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("GymApp démarrée : http://localhost:" + port);
    }

    private static Properties readConfig() throws IOException {
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of("config/application.properties"))) {
            config.load(reader);
        }
        // La clé Gemini est secrète : elle est dans un fichier séparé.
        try (Reader reader = Files.newBufferedReader(Path.of(".env"))) {
            config.load(reader);
        }
        return config;
    }
}
