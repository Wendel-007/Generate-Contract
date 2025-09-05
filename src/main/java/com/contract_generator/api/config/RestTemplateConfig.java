package com.contract_generator.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        restTemplate.setInterceptors(Collections.singletonList(loggingInterceptor()));
        
        return restTemplate;
    }

    @Bean
    public ClientHttpRequestInterceptor loggingInterceptor() {
        return (request, body, execution) -> {
            System.out.println("=== REQUEST ===");
            System.out.println("URI: " + request.getURI());
            System.out.println("Method: " + request.getMethod());
            System.out.println("Headers: " + request.getHeaders());
            if (body != null && body.length > 0) {
                System.out.println("Body: " + new String(body));
            }

            try {
                var response = execution.execute(request, body);
                
                System.out.println("=== RESPONSE ===");
                System.out.println("Status: " + response.getStatusCode());
                System.out.println("Headers: " + response.getHeaders());
                
                var responseBody = response.getBody();
                if (responseBody != null) {
                    System.out.println("Body: " + responseBody.toString());
                } else {
                    var responseStream = response.getBody();
                    if (responseStream != null) {
                        System.out.println("Body: [stream content]");
                    }
                }
                
                return response;
            } catch (Exception e) {
                System.out.println("=== ERROR ===");
                System.out.println("Error: " + e.getMessage());
                throw e;
            }
        };
    }
}