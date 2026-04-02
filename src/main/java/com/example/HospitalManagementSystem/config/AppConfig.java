package com.example.HospitalManagementSystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {        // instantiates the object of RestTemplate class and use to inject it in Webhook Service class
        return new RestTemplate();
    }
}

/*
The application crashed right at the finish line because of a very simple missing puzzle piece, highlighted right at the bottom:

Parameter 1 of constructor in ... WebhookServiceImpl required a bean of type 'org.springframework.web.client.RestTemplate' that could not be found.

Why is this happening?
In WebhookServiceImpl, we used RestTemplate to send HTTP requests to other servers. While Spring Boot provides
tools to build a RestTemplate, it doesn't actually create the final RestTemplate object (a "Bean") for you by default.
You have to explicitly tell Spring to create one so it can inject it into your service.

The Fix: Create the Bean
We just need to define this Bean in a configuration file.

Create a new file called AppConfig.java inside your config package.

Once you save that and click Run again, Spring Boot will see the @Bean annotation, create the RestTemplate,
hand it to your WebhookServiceImpl, and your server will successfully start on port 8080.
 */

/*
RestTemplate Kya Hota Hai?
 - RestTemplate is Spring's built-in tool for making HTTP requests (like POST, GET) to external URLs.

Jaise hum browser mein URL daalte hain ya Postman se API hit karte hain,
waise hi Java code ke andar se HTTP calls (GET, POST, PUT, DELETE) karne ke liye RestTemplate ka use hota hai.
Humne iska use Webhooks bhejne ke liye kiya hai, jo ekdum perfect use-case hai.

Enterprise Level Tip (Future Proofing)
 - Kyunki RestTemplate Synchronous (Blocking) hai (ek request complete hone tak doosri ruki rehti hai),
 - jabki WebClient Asynchronous (Non-Blocking) hai.

 - Jab aapko ek sath hazaron webhooks bhejne hon, toh WebClient server par load nahi aane deta.
 */