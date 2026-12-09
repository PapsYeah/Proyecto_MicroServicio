package com.microservicioHSest.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de Spring Boot. La anotación activa la configuración automática,
 * el escaneo de componentes y la configuración de la aplicación.
 */
@SpringBootApplication
public class ApiApplication {

	/**
	 * Arranca el contexto de Spring y el servidor web integrado.
	 *
	 * @param args argumentos recibidos al iniciar el proceso Java
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApiApplication.class, args);
	}
}
