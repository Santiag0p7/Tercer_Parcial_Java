package com.caketrack;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regresión de un fallo que solo aparece con el buffer real de Tomcat: la landing supera
 * los 8 KB antes del formulario y, al crear la sesión para el token CSRF, la respuesta ya
 * estaba comprometida. La página se cortaba y no se podía iniciar sesión.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LandingRenderTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void landingSeRenderizaCompletaEnUnServidorReal() {
        ResponseEntity<String> respuesta = restTemplate.getForEntity("/", String.class);
        String html = respuesta.getBody();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(html != null && html.contains("name=\"username\""),
                "La landing debe incluir el campo de correo del formulario de ingreso");
        assertTrue(html != null && html.contains("name=\"password\""),
                "La landing debe incluir el campo de contraseña");
        assertTrue(html != null && html.trim().endsWith("</html>"),
                "La respuesta no debe cortarse a mitad de la plantilla");
    }
}
