package edu.escuelaing.arep.app;

/**
 * @author juan.rpenuela
 */

import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.*;
import java.util.HashMap;

public class HttpServer {

    public static String WEB_ROOT;
    public static HashMap<String, Service> services = new HashMap<>();

    public static void startServer(String[] args) throws IOException, URISyntaxException {
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(35000);
        } catch (IOException e) {
            System.err.println("Could not listen on port: 35000.");
            System.exit(1);
        }
        Socket clientSocket = null;
        boolean running = true;
        while (running) {
            try {
                System.out.println("Listo para recibir ...");
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                System.err.println("Accept failed.");
                System.exit(1);
            }

            OutputStream out = clientSocket.getOutputStream();
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            clientSocket.getInputStream()));
            String inputLine;

            boolean isFirstLine = true;
            URI requestURI = null;
            while ((inputLine = in.readLine()) != null) {
                if (isFirstLine) {
                    requestURI = new URI(inputLine.split(" ")[1]);
                    System.out.println("Path: " + requestURI.getPath());
                    isFirstLine = false;
                }
                System.out.println("Received: " + inputLine);
                if (!in.ready()) {
                    break;
                }
            }
            processRequest(requestURI, out);
            in.close();
            clientSocket.close();
        }
        serverSocket.close();
    }

    // methods into a creation of my own framework

    public static void staticfiles(String path) {
        WEB_ROOT = path;
    }

    public static void get(String route, Service service) {
        services.put(route, service);
    }

    public static void processRequest(URI requestUri, OutputStream out) throws IOException {
        String serviceRoute = requestUri.getPath();
        Service service = services.get(serviceRoute);
        
        if (service != null) {
            HttpRequest req = new HttpRequest(requestUri);
            HttpResponse res = new HttpResponse();
            service.executeService(req, res);
            
            if (res.isFileResponse()) {
                HttpResponse.buildFileResponse(res.getFilePath(), out);
            } else {
                String response = res.toHttpString();
                out.write(response.getBytes());
                out.flush();
            }
        } else {
            Path staticFile = Paths.get(WEB_ROOT, serviceRoute);
            if (Files.exists(staticFile)) {
                HttpResponse.buildFileResponse(serviceRoute, out);
            } else {
                HttpResponse res = new HttpResponse();
                res.setStatus(404, "Not Found");
                res.setContentType("text/plain");
                res.setBody("404 Not Found");
                String response = res.toHttpString();
                out.write(response.getBytes());
                out.flush();
            }
        }
    }

}
