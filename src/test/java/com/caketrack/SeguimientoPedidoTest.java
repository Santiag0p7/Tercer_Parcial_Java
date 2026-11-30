package com.caketrack;

import com.caketrack.model.EstadoPedido;
import com.caketrack.model.Pedido;
import com.caketrack.model.Rol;
import com.caketrack.model.Usuario;
import com.caketrack.repository.PedidoRepository;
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
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguimientoPedidoTest {

    private static final String CORREO_CLIENTE_A = "cliente-seguimiento-a@caketrack.com";
    private static final String CORREO_CLIENTE_B = "cliente-seguimiento-b@caketrack.com";
    private static final String CORREO_CAJERO = "cajero-seguimiento@caketrack.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    private Usuario persistirCliente(String correo) {
        return usuarioRepository.save(new Usuario("Cliente seguimiento", correo, "no-usado", Rol.CLIENTE));
    }

    private Pedido persistirPedidoEnHorneado(Usuario cliente, String saldoPagado) {
        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), LocalDateTime.now().plusHours(72), true);
        pedido.fijarTotal(new BigDecimal("75000"));
        pedido.registrarPago(new BigDecimal(saldoPagado), "NEQUI-SEG");
        pedido.validarAbono();
        pedido.iniciarPreparacion();
        pedido.avanzarProduccion();
        pedidoRepository.saveAndFlush(pedido);
        pedido.asignarCodigo();
        return pedido;
    }

    private Pedido persistirPedidoListo(Usuario cliente, String abonado) {
        Pedido pedido = persistirPedidoEnHorneado(cliente, abonado);
        pedido.avanzarProduccion();
        return pedido;
    }

    @Test
    void clienteVeSoloSusPedidosConEstadoYSaldo() throws Exception {
        Usuario clienteA = persistirCliente(CORREO_CLIENTE_A);
        Usuario clienteB = persistirCliente(CORREO_CLIENTE_B);
        Pedido propio = persistirPedidoEnHorneado(clienteA, "37500");
        Pedido ajeno = persistirPedidoEnHorneado(clienteB, "37500");

        mockMvc.perform(get("/mis-pedidos").with(user(CORREO_CLIENTE_A).roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(propio.getCodigoPedido())))
                .andExpect(content().string(containsString("HORNEANDO")))
                .andExpect(content().string(containsString("37.500")))
                .andExpect(content().string(not(containsString(ajeno.getCodigoPedido()))));
    }

    @Test
    void cajeroLiquidaElSaldoYEntregaElPedido() throws Exception {
        Pedido pedido = persistirPedidoListo(persistirCliente("cliente-liquida@caketrack.com"), "37500");

        mockMvc.perform(post("/caja/pedidos/{id}/liquidar", pedido.getId()).with(csrf())
                        .with(user(CORREO_CAJERO).roles("CAJERO"))
                        .param("monto", "37500")
                        .param("referenciaPago", "NEQUI-LIQ"))
                .andExpect(redirectedUrl("/caja/validacion-abonos"));

        mockMvc.perform(post("/caja/pedidos/{id}/entregar", pedido.getId()).with(csrf())
                        .with(user(CORREO_CAJERO).roles("CAJERO")))
                .andExpect(redirectedUrl("/caja/validacion-abonos"))
                .andExpect(flash().attribute("mensaje", "Pedido entregado exitosamente"));

        Pedido actualizado = pedidoRepository.findById(pedido.getId()).orElseThrow();
        assertEquals(EstadoPedido.ENTREGADO, actualizado.getEstado());
        assertEquals(0, new BigDecimal("75000").compareTo(actualizado.getMontoAbonado()));
    }

    @Test
    void entregarConSaldoPendienteSeRechaza() throws Exception {
        Pedido pedido = persistirPedidoListo(persistirCliente("cliente-saldo@caketrack.com"), "37500");

        mockMvc.perform(post("/caja/pedidos/{id}/entregar", pedido.getId()).with(csrf())
                        .with(user(CORREO_CAJERO).roles("CAJERO")))
                .andExpect(redirectedUrl("/caja/validacion-abonos"))
                .andExpect(flash().attribute("error", "El pedido tiene saldo pendiente de 37500"));

        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedidoRepository.findById(pedido.getId()).orElseThrow().getEstado());
    }
}
