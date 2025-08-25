package edu.escuelaing.arep.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Unit test for WebApplication Framework.
 */
public class WebApplicationTest {

    @BeforeEach
    void setUp() {
        // Clear any existing services before each test
        HttpServer.services.clear();
        HttpServer.staticfiles("./resources");
    }

    @Test
    void testHttpRequestQueryParameterExtraction() throws URISyntaxException {
        URI testUri = new URI("/test?name=John");
        HttpRequest request = new HttpRequest(testUri);
        
        assertEquals("John", request.getValue("name"));
    }

    @Test
    void testHttpResponseBasicFunctionality() {
        HttpResponse response = new HttpResponse();
        
        response.setStatus(200, "OK");
        response.setContentType("text/plain");
        response.setBody("Test message");
        
        String httpString = response.toHttpString();
        
        assertTrue(httpString.contains("HTTP/1.1 200 OK"));
        assertTrue(httpString.contains("Content-Type: text/plain"));
        assertTrue(httpString.contains("Test message"));
    }

    @Test
    void testHttpResponseFileResponse() {
        HttpResponse response = new HttpResponse();
        
        response.setFile("test.html");
        assertTrue(response.isFileResponse());
        assertEquals("test.html", response.getFilePath());
        
        HttpResponse normalResponse = new HttpResponse();
        normalResponse.setBody("Normal response");
        assertFalse(normalResponse.isFileResponse());
    }

    @Test
    void testServiceRegistration() {
        HttpServer.get("/test/endpoint", (req, res) -> {
            res.setBody("Test response");
        });
        
        assertTrue(HttpServer.services.containsKey("/test/endpoint"));
        assertNotNull(HttpServer.services.get("/test/endpoint"));
        assertEquals(1, HttpServer.services.size());
    }

    @Test
    void testStaticFilesConfiguration() {
        String testPath = "./test-resources";
        HttpServer.staticfiles(testPath);
        
        assertEquals(testPath, HttpServer.WEB_ROOT);
    }

    @Test
    void testServiceExecutionWithQueryParameters() {
        HttpServer.get("/greet", (req, res) -> {
            String name = req.getValue("name");
            res.setBody("Hello " + name + "!");
        });
        
        Service service = HttpServer.services.get("/greet");
        assertNotNull(service);
        
        try {
            URI testUri = new URI("/greet?name=Pedro");
            HttpRequest request = new HttpRequest(testUri);
            HttpResponse response = new HttpResponse();
            
            service.executeService(request, response);
            
            assertEquals("Hello Pedro!", response.getBody());
        } catch (URISyntaxException e) {
            fail("URI creation failed: " + e.getMessage());
        }
    }

    @Test
    void testServiceWithFileResponse() {
        HttpServer.get("/download", (req, res) -> {
            res.setFile("document.pdf");
        });
        
        Service service = HttpServer.services.get("/download");
        assertNotNull(service);
        
        try {
            URI testUri = new URI("/download");
            HttpRequest request = new HttpRequest(testUri);
            HttpResponse response = new HttpResponse();
            
            service.executeService(request, response);
            
            assertTrue(response.isFileResponse());
            assertEquals("document.pdf", response.getFilePath());
        } catch (URISyntaxException e) {
            fail("URI creation failed: " + e.getMessage());
        }
    }

    @Test
    void testHttpResponseContentTypes() {
        HttpResponse response = new HttpResponse();
        
        response.setContentType("application/json");
        assertEquals("application/json", response.getContentType());
        
        response.setContentType("text/html");
        assertEquals("text/html", response.getContentType());
    }

    @Test
    void testFrameworkCompleteWorkflow() {
        HttpServer.services.clear();
        HttpServer.staticfiles("./resources");

        HttpServer.get("/app/hello", (req, res) -> {
            res.setBody("Hello " + req.getValue("name"));
        });
        
        HttpServer.get("/pi", (req, res) -> {
            res.setBody(String.valueOf(Math.PI));
        });

        assertEquals(2, HttpServer.services.size());
        assertTrue(HttpServer.services.containsKey("/app/hello"));
        assertTrue(HttpServer.services.containsKey("/pi"));
        
        Service piService = HttpServer.services.get("/pi");
        try {
            URI piUri = new URI("/pi");
            HttpRequest piReq = new HttpRequest(piUri);
            HttpResponse piRes = new HttpResponse();
            piService.executeService(piReq, piRes);
            assertEquals(String.valueOf(Math.PI), piRes.getBody());
        } catch (URISyntaxException e) {
            fail("URI creation failed: " + e.getMessage());
        }
    }
}

