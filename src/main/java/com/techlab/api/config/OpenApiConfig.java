package com.techlab.api.config;

import com.techlab.api.dto.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación OpenAPI (Swagger).
 * springdoc arma el resto (endpoints, parámetros, modelos) leyendo los controllers.
 * La documentación se ve en /swagger-ui.html y el JSON en /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

	// Datos generales que se muestran arriba de todo en Swagger UI
	@Bean
	public OpenAPI techlabOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("TechLab API")
						.description("API REST del ecommerce TechLab: productos, categorías, carrito y pedidos.")
						.version("1.0.0"));
	}

	// Todas las respuestas de error (400, 404, 409) devuelven el mismo JSON: ErrorResponse.
	// Esto se lo asigna a cada respuesta 4xx de la documentación, así no hay que repetirlo
	// en cada @ApiResponse de los controllers.
	@Bean
	public OpenApiCustomizer respuestasDeErrorConErrorResponse() {
		return openApi -> {
			// Agrega el modelo ErrorResponse a la lista de esquemas de la documentación
			ModelConverters.getInstance().readAll(ErrorResponse.class)
					.forEach((nombre, esquema) -> openApi.getComponents().addSchemas(nombre, esquema));

			Content contenidoError = new Content().addMediaType("application/json",
					new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")));

			openApi.getPaths().values().forEach(ruta -> ruta.readOperations().forEach(operacion ->
					operacion.getResponses().forEach((codigo, respuesta) -> {
						if (codigo.startsWith("4")) {
							respuesta.setContent(contenidoError);
						}
					})));
		};
	}
}
