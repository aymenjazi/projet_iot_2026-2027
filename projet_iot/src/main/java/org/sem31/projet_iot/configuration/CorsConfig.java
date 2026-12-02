package org.sem31.projet_iot.configuration;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;


@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsConfigurer() {
        CorsConfiguration filtration_cors=new CorsConfiguration();
        List<String> allowed_servers=new ArrayList<String>();
        allowed_servers.add("http://localhost:5500");
        allowed_servers.add("http://127.0.0.1:5500");
        filtration_cors.setAllowedOrigins(allowed_servers);
        List<String> allowed_methods=new ArrayList<>();
        allowed_methods.add("POST");
        allowed_methods.add("GET");
        allowed_methods.add("PUT");
        filtration_cors.setAllowedMethods(allowed_methods);
        List<String> allowed_headers=new ArrayList<>();
        allowed_headers.add("*");
        filtration_cors.setAllowedHeaders(allowed_headers);
        UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", filtration_cors);
        return new CorsFilter(source);
        
    }
}