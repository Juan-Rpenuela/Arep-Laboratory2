package edu.escuelaing.arep.app;

import java.io.IOException;
import java.net.URISyntaxException;
import static edu.escuelaing.arep.app.HttpServer.staticfiles;
import static edu.escuelaing.arep.app.HttpServer.startServer;
import static edu.escuelaing.arep.app.HttpServer.get;

public class WebApplication {
    public static void main(String[] args) throws IOException, URISyntaxException  {
        staticfiles("./resources");
        get("/app/hello", (req, res) -> {
            res.setBody("Hola " + req.getValue("name"));
        });
        get("/index.html",(req,res) -> {
            res.setFile("index.html");
        });

        get("/pi", (req, res) -> {
            res.setBody(String.valueOf(Math.PI));
        });
        startServer(args);
    }
    
}
