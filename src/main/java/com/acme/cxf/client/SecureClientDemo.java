package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.security.UTPasswordCallback;
import jakarta.xml.ws.Service;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;

import javax.xml.namespace.QName;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Verifie l'endpoint securise : refus sans token, succes avec UsernameToken. */
public class SecureClientDemo {
    public static void main(String[] args) throws Exception {
        URL wsdl = new URL("http://localhost:8080/services/hello-secure?wsdl");
        QName qname = new QName("http://api.cxf.acme.com/", "HelloService");

        // 1) Sans token : une SOAP Fault est attendue
        HelloService anonymous = Service.create(wsdl, qname).getPort(HelloService.class);
        try {
            anonymous.sayHello("SansToken");
            System.out.println("ERREUR : appel accepte sans token");
        } catch (jakarta.xml.ws.soap.SOAPFaultException e) {
            System.out.println("Sans token -> SOAP Fault : " + e.getMessage());
        }

        // 2) Avec UsernameToken
        HelloService port = Service.create(wsdl, qname).getPort(HelloService.class);
        Map<String, Object> outProps = new HashMap<>();
        outProps.put("action", "UsernameToken");
        outProps.put("user", "student");
        outProps.put("passwordType", "PasswordText");
        outProps.put("passwordCallbackRef", new UTPasswordCallback(Map.of("student", "secret123")));

        Client client = ClientProxy.getClient(port);
        client.getOutInterceptors().add(new WSS4JOutInterceptor(outProps));

        System.out.println("Avec token -> " + port.sayHello("ClientSecurise"));
        System.out.println("Avec token -> " + port.findPersonById("P-777").getName());
    }
}
