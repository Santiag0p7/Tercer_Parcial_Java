package com.caketrack;

import com.caketrack.model.Ingrediente;
import com.caketrack.model.Pedido;
import com.caketrack.model.Producto;
import com.caketrack.model.Rol;
import com.caketrack.model.TipoProducto;
import com.caketrack.model.Usuario;
import com.caketrack.repository.IngredienteRepository;
import com.caketrack.repository.PedidoRepository;
import com.caketrack.repository.ProductoRepository;
import com.caketrack.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Renderiza en GET las pantallas operativas con datos reales. Así un error de plantilla
 * (expresión mal escrita o propiedad inexistente) se detecta antes de desplegar.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PantallasOperativasTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    private Pedido persistirPedidoEnCola() {
        Usuario cliente = usuarioRepository.save(new Usuario("Cliente pantallas", "cliente-pantallas@caketrack.com", "no-usado", Rol.CLIENTE));
        Ingrediente harina = ingredienteRepository.save(new Ingrediente("Harina pantallas", "kg", new BigDecimal("10.00"), new BigDecimal("1.00")));
        Producto torta = new Producto("Torta pantallas", TipoProducto.TORTA, new BigDecimal("45000"), null);
        torta.agregarIngrediente(harina, new BigDecimal("1.00"));
        torta.marcarDisponible();
        productoRepository.save(torta);

        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), LocalDateTime.now().plusHours(12), true);
        pedido.definirPersonalizacion("Vainilla", "Crema", null, "Feliz día", 10, null);
        pedido.agregarProducto(torta, 1);
        pedido.registrarPago(new BigDecimal("30000"), "NEQUI-PANT");
        pedido.validarAbono();
        pedidoRepository.saveAndFlush(pedido);
        pedido.asignarCodigo();
        return pedido;
    }

    @Test
    void cajaRenderizaPedidosConAbonoYProgreso() throws Exception {
        persistirPedidoEnCola();
        mockMvc.perform(get("/caja/validacion-abonos").with(user("cajero-pantallas@caketrack.com").roles("CAJERO")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Abonos y entregas")));
    }

    @Test
    void tableroDeCocinaRenderizaInsumosYUrgencia() throws Exception {
        persistirPedidoEnCola();
        mockMvc.perform(get("/cocina/kds").with(user("pastelero-pantallas@caketrack.com").roles("PASTELERO")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Harina pantallas: 1 kg")))
                .andExpect(content().string(containsString("Iniciar preparación")));
    }

    @Test
    void pantallaDeOrdenarRenderizaCatalogoYPersonalizacion() throws Exception {
        persistirPedidoEnCola();
        mockMvc.perform(get("/pedidos/nuevo").with(user("cliente-pantallas@caketrack.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Torta pantallas")))
                .andExpect(content().string(containsString("Confirmar pedido")));
    }

    @Test
    void catalogoRenderizaBuscadorYBotonOrdenar() throws Exception {
        persistirPedidoEnCola();
        mockMvc.perform(get("/catalogo").with(user("cliente-pantallas@caketrack.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ordenar ahora")));
    }
}
