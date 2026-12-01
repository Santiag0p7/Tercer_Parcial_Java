package com.caketrack;

import com.caketrack.model.Ingrediente;
import com.caketrack.model.Producto;
import com.caketrack.model.TipoProducto;
import com.caketrack.repository.IngredienteRepository;
import com.caketrack.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ImagenesProductoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    private Producto crear(String nombre) {
        Ingrediente ingrediente = ingredienteRepository.save(
                new Ingrediente("Insumo imagen " + nombre, "g", new BigDecimal("1000"), new BigDecimal("100")));
        Producto producto = new Producto(nombre, TipoProducto.TORTA, new BigDecimal("50000"), "Prueba");
        producto.agregarIngrediente(ingrediente, new BigDecimal("100"));
        producto.marcarDisponible();
        return productoRepository.save(producto);
    }

    @Test
    void laImagenSeDeduceDelNombreCuandoNoHayUrl() {
        assertEquals("/images/torta-chocolate.svg", new Producto("Torta de Chocolate", TipoProducto.TORTA,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/torta-chocolate.svg", new Producto("Brownie artesanal", TipoProducto.POSTRE,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/torta-fresa.svg", new Producto("Torta de Fresas con Crema", TipoProducto.TORTA,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/red-velvet.svg", new Producto("Torta Red Velvet", TipoProducto.TORTA,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/cheesecake.svg", new Producto("Cheesecake de Frutos Rojos", TipoProducto.TORTA,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/cupcakes.svg", new Producto("Caja de Cupcakes", TipoProducto.POSTRE,
                BigDecimal.ONE, null).getImagenEfectiva());
        assertEquals("/images/pastel-artesanal-default.svg", new Producto("Torta Tres Leches", TipoProducto.TORTA,
                BigDecimal.ONE, null).getImagenEfectiva());
    }

    @Test
    void laUrlExplicitaTienePrioridadSobreLasPalabrasClave() {
        Producto producto = new Producto("Torta de Chocolate", TipoProducto.TORTA, BigDecimal.ONE, null);
        producto.asignarImagen("/images/red-velvet.svg");
        assertEquals("/images/red-velvet.svg", producto.getImagenEfectiva());
    }

    @Test
    void elCatalogoYElFormularioMuestranLaImagenDelProducto() throws Exception {
        crear("Torta de Chocolate de Prueba");

        mockMvc.perform(get("/catalogo").with(user("cliente-imagen@caketrack.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/torta-chocolate.svg")));

        mockMvc.perform(get("/pedidos/nuevo").with(user("cliente-imagen@caketrack.com").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/torta-chocolate.svg")));
    }

    @Test
    void losArchivosSvgExistenEnElClasspath() {
        for (String imagen : new String[]{"torta-chocolate.svg", "torta-fresa.svg",
                "red-velvet.svg", "cheesecake.svg", "cupcakes.svg",
                "pastel-artesanal-default.svg", "adorno-inicio.svg", "adorno-acceso.svg"}) {
            assertEquals(true, getClass().getResource("/static/images/" + imagen) != null,
                    "Falta el archivo /static/images/" + imagen);
        }
    }
}
