package ma.gymapp.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;

/** Envoie un fichier du dossier resources/web : la feuille de style ou les icônes. */
public class FileHandler implements HttpHandler {
    private final String name;
    private final String type;

    public FileHandler(String name, String type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (InputStream file = FileHandler.class.getResourceAsStream("/web/" + name)) {
            byte[] bytes = file.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }
}
