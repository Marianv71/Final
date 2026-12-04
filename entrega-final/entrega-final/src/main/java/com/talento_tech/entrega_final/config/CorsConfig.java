package com.talento_tech.entrega_final.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration 
public class CorsConfig implements WebMvcConfigurer { //WebMvcConfigurer es una interfaz que nos permite personalizar la configuración de Spring MVC, incluyendo CORS

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5500", "http://127.0.0.1:5500") // Permite solicitudes desde el frontend de Visual
                .allowedMethods("GET", "POST", "PUT", "DELETE") // Métodos HTTP permitidos => Por Default deja sólo GET, HEAD y POST  
                .allowedHeaders("*"); // Permite todos los encabezados
    }

    
}
