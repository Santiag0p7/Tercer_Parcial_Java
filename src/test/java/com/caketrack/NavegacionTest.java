package com.caketrack;

import com.caketrack.model.Rol;
import com.caketrack.model.Usuario;
import com.caketrack.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Comprueba que cada enlace de la barra de navegación abra su pantalla para el rol
 * que lo ve, y que los enlaces públicos de la landing no exijan sesión.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NavegacionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /** Los controladores resuelven el usuario autenticado contra la base, así que debe existir. */
    private String correoDe(String rol) {
        String correo = "nav-" + rol.toLowerCase() + "@caketrack.com";
        if (usuarioRepository.findByCorreo(correo).isEmpty()) {
            usuarioRepository.save(new Usuario("Nav " + rol, correo, "no-usado", Rol.valueOf(rol)));
        }
        return correo;
    }

    private void pantalla(String ruta, String rol) throws Exception {
        mockMvc.perform(get(ruta).with(user(correoDe(rol)).roles(rol)))
                .andExpect(status().isOk());
    }

    @Test
    void clienteVeTodasSusPestanas() throws Exception {
        pantalla("/inicio", "CLIENTE");
        pantalla("/catalogo", "CLIENTE");
        pantalla("/pedidos/nuevo", "CLIENTE");
        pantalla("/mis-pedidos", "CLIENTE");
    }

    @Test
    void cajeroVeTodasSusPestanas() throws Exception {
        pantalla("/inicio", "CAJERO");
        pantalla("/catalogo", "CAJERO");
        pantalla("/pedidos/nuevo", "CAJERO");
        pantalla("/caja/validacion-abonos", "CAJERO");
    }

    @Test
    void pasteleroVeTodasSusPestanas() throws Exception {
        pantalla("/inicio", "PASTELERO");
        pantalla("/catalogo", "PASTELERO");
        pantalla("/cocina/kds", "PASTELERO");
        pantalla("/admin/ingredientes", "PASTELERO");
        pantalla("/admin/productos", "PASTELERO");
    }

    @Test
    void repartidorVeTodasSusPestanas() throws Exception {
        pantalla("/inicio", "REPARTIDOR");
        pantalla("/catalogo", "REPARTIDOR");
        pantalla("/domicilios/panel", "REPARTIDOR");
    }

    @Test
    void adminVeTodasSusPestanas() throws Exception {
        pantalla("/inicio", "ADMIN");
        pantalla("/catalogo", "ADMIN");
        pantalla("/pedidos/nuevo", "ADMIN");
        pantalla("/caja/validacion-abonos", "ADMIN");
        pantalla("/cocina/kds", "ADMIN");
        pantalla("/domicilios/panel", "ADMIN");
        pantalla("/admin/usuarios", "ADMIN");
        pantalla("/admin/ingredientes", "ADMIN");
        pantalla("/admin/productos", "ADMIN");
    }

    @Test
    void losEnlacesPublicosDeLaLandingNoExigenSesion() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/catalogo")).andExpect(status().isOk());
        mockMvc.perform(get("/recuperar")).andExpect(status().isOk());
    }
}
