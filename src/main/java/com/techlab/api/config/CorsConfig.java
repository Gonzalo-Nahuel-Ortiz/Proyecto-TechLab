package com.techlab.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración de CORS (Cross-Origin Resource Sharing).
 *
 * El navegador solo deja que una página llame a una API de otro "origen" (protocolo + host + puerto)
 * si la API lo autoriza con headers Access-Control-*. El frontend corre con Live Server en el
 * puerto 5500 y la API en otro puerto (8080), así que son orígenes distintos y hace falta CORS.
 *
 * Se permiten solo los orígenes de la lista (no "*"), para que otras páginas no puedan
 * consumir la API desde el navegador de un usuario.
 */
@Configuration // Clase de configuración: Spring la lee al arrancar
public class CorsConfig implements WebMvcConfigurer {

	// Se lee de application.properties. Spring separa los valores por coma y arma el arreglo.
	@Value("${app.cors.origenes-permitidos}")
	private String[] origenesPermitidos;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**") // Solo los endpoints de la API
				.allowedOrigins(origenesPermitidos)
				.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
				.allowedHeaders("*") // Cualquier header en la petición (por ejemplo, Content-Type)
				// Por defecto el front no puede leer el header Location: se expone para que sepa
				// la URL del producto o pedido creado
				.exposedHeaders("Location")
				// El navegador guarda la respuesta del preflight (OPTIONS) durante 1 hora
				.maxAge(3600);
	}
}
