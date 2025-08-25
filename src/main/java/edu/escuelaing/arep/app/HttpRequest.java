package edu.escuelaing.arep.app;

import java.net.URI;

public class HttpRequest {
    URI requri;
    
    public HttpRequest(URI requri){
    this.requri = requri;
    }
    
    public String getValue(String paraName){
    String val = requri.getQuery().split("=")[1];
    return val;
    }

    
}