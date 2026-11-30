package com.caketrack;

import com.caketrack.model.EstadoPedido;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CocinaKdsInventarioTest {

    private static final String CORREO_PASTELERO = "pastelero-kds@caketrack.com";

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

    private Ingrediente harina;
    private Ingrediente chocolate;
    private Producto torta;

    private void prepararRecetaYStock(BigDecimal stockChocolate) {
        Usuario cliente = usuarioRepository.save(new Usuario("Cliente KDS", "cliente-kds@caketrack.com", "no-usado", Rol.CLIENTE));
        harina = ingredienteRepository.save(new Ingrediente("Harina KDS", "kg", new BigDecimal("10.00"), new BigDecimal("1.00")));
        chocolate = ingredienteRepository.save(new Ingrediente("Chocolate KDS", "kg", stockChocolate, new BigDecimal("0.10")));
        torta = new Producto("Torta KDS", TipoProducto.TORTA, new BigDecimal("45000"), null);
        torta.agregarIngrediente(harina, new BigDecimal("1.00"));
        torta.agregarIngrediente(chocolate, new BigDecimal("0.30"));
        torta.marcarDisponible();
        productoRepository.save(torta);

        Pedido pedido = new Pedido(cliente, LocalDateTime.now(), LocalDateTime.now().plusHours(72), false);
        pedido.agregarProducto(torta, 2);
        pedido.registrarPago(pedido.getTotal(), "PAGO-KDS");
        pedido.validarAbono();
        pedidoRepository.saveAndFlush(pedido);
        pedido.asignarCodigo();
    }

    private Pedido pedidoEnCola() {
        return pedidoRepository.findAll().stream()
                .filter(pedido -> pedido.getEstado() == EstadoPedido.EN_COLA)
                .findFirst()
                .orElseThrow();
    }

    private void avanzar(Long pedidoId, String rutaEsperada) throws Exception {
        mockMvc.perform(post("/cocina/kds/{id}/avanzar-estado", pedidoId).with(csrf())
                        .with(user(CORREO_PASTELERO).roles("PASTELERO")))
                .andExpect(redirectedUrl(rutaEsperada));
    }

    private void verificarStock(BigDecimal harinaEsperada, BigDecimal chocolateEsperado) {
        assertEquals(0, harinaEsperada.compareTo(ingredienteRepository.findById(harina.getId()).orElseThrow().getCantidadActual()));
        assertEquals(0, chocolateEsperado.compareTo(ingredienteRepository.findById(chocolate.getId()).orElseThrow().getCantidadActual()));
    }

    @Test
    void iniciarPreparacionDescuentaRecetaPorCantidadPedida() throws Exception {
        prepararRecetaYStock(new BigDecimal("1.00"));
        Pedido pedido = pedidoEnCola();

        avanzar(pedido.getId(), "/cocina/kds");

        verificarStock(new BigDecimal("8.00"), new BigDecimal("0.40"));
        assertEquals(EstadoPedido.EN_PREPARACION, pedidoRepository.findById(pedido.getId()).orElseThrow().getEstado());
    }

    @Test
    void stockInsuficienteBloqueaElInicioSinDescontarNada() throws Exception {
        prepararRecetaYStock(new BigDecimal("0.50"));
        Pedido pedido = pedidoEnCola();

        mockMvc.perform(post("/cocina/kds/{id}/avanzar-estado", pedido.getId()).with(csrf())
                        .with(user(CORREO_PASTELERO).roles("PASTELERO")))
                .andExpect(redirectedUrl("/cocina/kds"))
                .andExpect(flash().attribute("error", "Stock insuficiente: Chocolate KDS (faltan 0.10 kg)"));

        verificarStock(new BigDecimal("10.00"), new BigDecimal("0.50"));
        assertEquals(EstadoPedido.EN_COLA, pedidoRepository.findById(pedido.getId()).orElseThrow().getEstado());
    }

    @Test
    void flujoDeCocinaAvanzaSinVolverADescontarInventario() throws Exception {
        prepararRecetaYStock(new BigDecimal("1.00"));
        Pedido pedido = pedidoEnCola();

        avanzar(pedido.getId(), "/cocina/kds");
        avanzar(pedido.getId(), "/cocina/kds");
        avanzar(pedido.getId(), "/cocina/kds");

        assertEquals(EstadoPedido.LISTO_PARA_ENTREGA, pedidoRepository.findById(pedido.getId()).orElseThrow().getEstado());
        verificarStock(new BigDecimal("8.00"), new BigDecimal("0.40"));
    }
}
