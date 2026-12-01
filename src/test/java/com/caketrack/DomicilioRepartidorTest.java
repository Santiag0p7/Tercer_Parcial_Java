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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
class DomicilioRepartidorTest {

    private static final String CORREO_CLIENTE = "cliente-domicilio@caketrack.com";
    private static final String CORREO_REPARTIDOR = "repartidor-domicilio@caketrack.com";
    private static final String CORREO_ADMIN = "admin-domicilio@caketrack.com";
    private static final String CORREO_CAJERO = "cajero-domicilio@caketrack.com";
    private static final String CORREO_PASTELERO = "pastelero-domicilio@caketrack.com";
    private static final String DIRECCION_VALIDA = "Carrera 15 # 80-20 apto 301";
    private static final String TELEFONO_VALIDO = "3001234567";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    private Usuario persistirUsuario(String correo, Rol rol) {
        return usuarioRepository.save(new Usuario("Usuario " + rol, correo, "no-usado", rol));
    }

    private Pedido persistirDomicilioListo(Usuario cliente, String abonado) {
        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), LocalDateTime.now().plusHours(72), true);
        pedido.fijarTotal(new BigDecimal("75000"));
        pedido.definirEntrega(DIRECCION_VALIDA, TELEFONO_VALIDO);
        pedido.registrarPago(new BigDecimal(abonado), "NEQUI-DOM");
        pedido.validarAbono();
        pedido.iniciarPreparacion();
        pedido.avanzarProduccion();
        pedido.avanzarProduccion();
        pedidoRepository.saveAndFlush(pedido);
        pedido.asignarCodigo();
        return pedido;
    }

    private Pedido persistirTiendaListo(Usuario cliente) {
        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), LocalDateTime.now().plusHours(72), true);
        pedido.fijarTotal(new BigDecimal("75000"));
        pedido.registrarPago(new BigDecimal("75000"), "EFECTIVO-TIENDA");
        pedido.validarAbono();
        pedido.iniciarPreparacion();
        pedido.avanzarProduccion();
        pedido.avanzarProduccion();
        pedidoRepository.saveAndFlush(pedido);
        pedido.asignarCodigo();
        return pedido;
    }

    private Pedido pedidoPorId(Long id) {
        return pedidoRepository.findById(id).orElseThrow();
    }

    @Test
    void domicilioSinDireccionOTelefonoValidosNoSeCrea() throws Exception {
        persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        long antes = pedidoRepository.count();

        mockMvc.perform(post("/pedidos/nuevo").with(csrf()).with(user(CORREO_CLIENTE).roles("CLIENTE"))
                        .param("esDomicilio", "true")
                        .param("esPersonalizado", "true")
                        .param("saborBizcocho", "Sabor domicilio sin dirección")
                        .param("relleno", "Crema")
                        .param("porciones", "8")
                        .param("direccionEntrega", "Calle 1")
                        .param("telefonoContacto", TELEFONO_VALIDO)
                        .param("fechaEntrega", LocalDateTime.now().plusHours(72).withSecond(0).withNano(0).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La dirección de entrega debe tener al menos 10 caracteres")));

        mockMvc.perform(post("/pedidos/nuevo").with(csrf()).with(user(CORREO_CLIENTE).roles("CLIENTE"))
                        .param("esDomicilio", "true")
                        .param("esPersonalizado", "true")
                        .param("saborBizcocho", "Sabor domicilio sin teléfono")
                        .param("relleno", "Crema")
                        .param("porciones", "8")
                        .param("direccionEntrega", DIRECCION_VALIDA)
                        .param("telefonoContacto", "123")
                        .param("fechaEntrega", LocalDateTime.now().plusHours(72).withSecond(0).withNano(0).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El teléfono de contacto no es válido")));

        assertEquals(antes, pedidoRepository.count());
    }

    @Test
    void flujoCompletoDeDomicilioTomaYEntregaConCobroContraentrega() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        Usuario repartidor = persistirUsuario(CORREO_REPARTIDOR, Rol.REPARTIDOR);
        Pedido pedido = persistirDomicilioListo(cliente, "37500");
        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedido.getEstado());

        mockMvc.perform(post("/domicilios/{id}/tomar", pedido.getId()).with(csrf())
                        .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")))
                .andExpect(redirectedUrl("/domicilios/panel"));

        Pedido enCamino = pedidoPorId(pedido.getId());
        assertEquals(EstadoPedido.EN_CAMINO, enCamino.getEstado());
        assertEquals(repartidor.getId(), enCamino.getRepartidor().getId());
        assertNotNull(enCamino.getFechaDespacho());

        mockMvc.perform(post("/domicilios/{id}/confirmar-entrega", pedido.getId()).with(csrf())
                        .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR"))
                        .param("recaudo", "37500")
                        .param("observacion", "Dejado en portería"))
                .andExpect(redirectedUrl("/domicilios/panel"));

        Pedido entregado = pedidoPorId(pedido.getId());
        assertEquals(EstadoPedido.ENTREGADO, entregado.getEstado());
        assertEquals(0, new BigDecimal("75000").compareTo(entregado.getMontoAbonado()));
        assertEquals(0, BigDecimal.ZERO.compareTo(entregado.getSaldoPendiente()));
        assertNotNull(entregado.getFechaEntregadoReal());
        assertEquals("Dejado en portería", entregado.getObservacionEntrega());
    }

    @Test
    void entregaConSaldoSinRecaudoSeRechaza() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_REPARTIDOR, Rol.REPARTIDOR);
        Pedido pedido = persistirDomicilioListo(cliente, "37500");
        mockMvc.perform(post("/domicilios/{id}/tomar", pedido.getId()).with(csrf())
                .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")));

        mockMvc.perform(post("/domicilios/{id}/confirmar-entrega", pedido.getId()).with(csrf())
                        .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")))
                .andExpect(redirectedUrl("/domicilios/panel"))
                .andExpect(flash().attribute("error", "Debe registrar el recaudo de 37500 antes de confirmar la entrega"));

        assertEquals(EstadoPedido.EN_CAMINO, pedidoPorId(pedido.getId()).getEstado());
    }

    @Test
    void recaudoDistintoDelSaldoSeRechaza() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_REPARTIDOR, Rol.REPARTIDOR);
        Pedido pedido = persistirDomicilioListo(cliente, "37500");
        mockMvc.perform(post("/domicilios/{id}/tomar", pedido.getId()).with(csrf())
                .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")));

        mockMvc.perform(post("/domicilios/{id}/confirmar-entrega", pedido.getId()).with(csrf())
                        .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR"))
                        .param("recaudo", "30000"))
                .andExpect(redirectedUrl("/domicilios/panel"))
                .andExpect(flash().attribute("error", "El recaudo debe ser igual al saldo pendiente de 37500"));

        assertEquals(EstadoPedido.EN_CAMINO, pedidoPorId(pedido.getId()).getEstado());
    }

    @Test
    void noSePuedeTomarUnPedidoQueNoEsDeDomicilio() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_REPARTIDOR, Rol.REPARTIDOR);
        Pedido pedido = persistirTiendaListo(cliente);

        mockMvc.perform(post("/domicilios/{id}/tomar", pedido.getId()).with(csrf())
                        .with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")))
                .andExpect(redirectedUrl("/domicilios/panel"))
                .andExpect(flash().attribute("error", "Solo los pedidos a domicilio listos pueden despacharse"));

        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedidoPorId(pedido.getId()).getEstado());
    }

    @Test
    void cajeroNoPuedeEntregarUnPedidoADomicilioPorLaRutaDeCaja() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_CAJERO, Rol.CAJERO);
        Pedido pedido = persistirDomicilioListo(cliente, "75000");

        mockMvc.perform(post("/caja/pedidos/{id}/entregar", pedido.getId()).with(csrf())
                        .with(user(CORREO_CAJERO).roles("CAJERO")))
                .andExpect(flash().attribute("error", "Los pedidos a domicilio se entregan desde el panel de domicilios"));

        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedidoPorId(pedido.getId()).getEstado());
    }

    @Test
    void clienteYPasteleroReciben403EnDomicilios() throws Exception {
        persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_PASTELERO, Rol.PASTELERO);

        mockMvc.perform(get("/domicilios/panel").with(user(CORREO_CLIENTE).roles("CLIENTE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/domicilios/panel").with(user(CORREO_PASTELERO).roles("PASTELERO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void repartidorYAdminAccedenAlPanelDeDomicilios() throws Exception {
        persistirUsuario(CORREO_REPARTIDOR, Rol.REPARTIDOR);
        persistirUsuario(CORREO_ADMIN, Rol.ADMIN);

        mockMvc.perform(get("/domicilios/panel").with(user(CORREO_REPARTIDOR).roles("REPARTIDOR")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/domicilios/panel").with(user(CORREO_ADMIN).roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminSoloSupervisaYNoPuedeTomarPedidos() throws Exception {
        Usuario cliente = persistirUsuario(CORREO_CLIENTE, Rol.CLIENTE);
        persistirUsuario(CORREO_ADMIN, Rol.ADMIN);
        Pedido pedido = persistirDomicilioListo(cliente, "37500");

        mockMvc.perform(post("/domicilios/{id}/tomar", pedido.getId()).with(csrf())
                        .with(user(CORREO_ADMIN).roles("ADMIN")))
                .andExpect(status().isForbidden());

        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedidoPorId(pedido.getId()).getEstado());
        assertTrue(pedidoPorId(pedido.getId()).getRepartidor() == null);
    }
}
