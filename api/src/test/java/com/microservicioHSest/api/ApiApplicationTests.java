/* Prueba de integración mínima que confirma que el contexto Spring puede iniciarse. */
package com.microservicioHSest.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Verifica la configuración e inicialización del contexto completo de Spring Boot. */
@SpringBootTest
class ApiApplicationTests {

	/** Spring ejecuta el test solo después de cargar correctamente todos los beans. */
	@Test
	void contextLoads() {
	}

}
