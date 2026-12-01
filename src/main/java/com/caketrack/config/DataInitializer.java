package com.caketrack.config;

import com.caketrack.model.Ingrediente;
import com.caketrack.model.Producto;
import com.caketrack.model.Rol;
import com.caketrack.model.TipoProducto;
import com.caketrack.model.Usuario;
import com.caketrack.repository.IngredienteRepository;
import com.caketrack.repository.ProductoRepository;
import com.caketrack.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String PASSWORD_PRUEBA = "Password123!";

    private record IngredienteSemilla(String nombre, String unidad, String cantidad, String minimo) {
    }

    private record RecetaSemilla(String ingrediente, String cantidad) {
    }

    private record ProductoSemilla(String nombre, TipoProducto tipo, String precio, String descripcion,
                                   String imagen, List<RecetaSemilla> receta) {
    }

    /**
     * Unidades en gramos (g), mililitros (ml) o unidades. Tres ingredientes quedan en o bajo el
     * stock mínimo para que se vea la alerta de BR-04: chocolate, fresas y leche condensada.
     */
    private static final List<IngredienteSemilla> INGREDIENTES = List.of(
            new IngredienteSemilla("Harina de trigo repostera", "g", "12000", "3000"),
            new IngredienteSemilla("Azúcar refinada", "g", "10000", "2500"),
            new IngredienteSemilla("Mantequilla sin sal", "g", "6000", "1500"),
            new IngredienteSemilla("Huevos AA", "unidad", "180", "60"),
            new IngredienteSemilla("Cacao alcalino en polvo", "g", "2500", "800"),
            new IngredienteSemilla("Chocolate semiamargo 70 %", "g", "2500", "6000"),
            new IngredienteSemilla("Queso crema", "g", "3000", "800"),
            new IngredienteSemilla("Crema de leche", "ml", "4000", "1000"),
            new IngredienteSemilla("Leche entera", "ml", "6000", "1500"),
            new IngredienteSemilla("Leche condensada", "ml", "500", "500"),
            new IngredienteSemilla("Fresas frescas", "g", "900", "1200"),
            new IngredienteSemilla("Frutos rojos variados", "g", "1500", "400"),
            new IngredienteSemilla("Esencia de vainilla", "ml", "500", "100"),
            new IngredienteSemilla("Colorante rojo natural", "ml", "200", "50"),
            new IngredienteSemilla("Dulce de leche (Arequipe)", "g", "1800", "500"),
            new IngredienteSemilla("Almendras fileteadas", "g", "700", "250"));

    private static final List<ProductoSemilla> PRODUCTOS = List.of(
            new ProductoSemilla("Torta Selva Negra Artesanal", TipoProducto.TORTA, "89000",
                    "Bizcocho de cacao húmedo con crema chantilly y frutos rojos frescos.",
                    "/images/torta-chocolate.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "300"),
                            new RecetaSemilla("Cacao alcalino en polvo", "80"),
                            new RecetaSemilla("Huevos AA", "6"),
                            new RecetaSemilla("Crema de leche", "400"),
                            new RecetaSemilla("Frutos rojos variados", "250"))),
            new ProductoSemilla("Torta Red Velvet Clásica", TipoProducto.TORTA, "92000",
                    "Terciopelo rojo con frosting suave de queso crema y un toque de vainilla.",
                    "/images/red-velvet.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "320"),
                            new RecetaSemilla("Cacao alcalino en polvo", "20"),
                            new RecetaSemilla("Huevos AA", "6"),
                            new RecetaSemilla("Queso crema", "350"),
                            new RecetaSemilla("Colorante rojo natural", "15"))),
            new ProductoSemilla("Cheesecake de Frutos Rojos", TipoProducto.TORTA, "85000",
                    "Base crocante de galleta, crema de queso horneada y reducción de frutos rojos.",
                    "/images/cheesecake.svg",
                    List.of(new RecetaSemilla("Queso crema", "500"),
                            new RecetaSemilla("Huevos AA", "4"),
                            new RecetaSemilla("Azúcar refinada", "200"),
                            new RecetaSemilla("Frutos rojos variados", "200"),
                            new RecetaSemilla("Mantequilla sin sal", "120"))),
            new ProductoSemilla("Torta Tres Leches Tradicional", TipoProducto.TORTA, "78000",
                    "Bizcocho esponjoso bañado en tres leches y coronado con merengue suizo.",
                    "/images/pastel-artesanal-default.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "280"),
                            new RecetaSemilla("Huevos AA", "6"),
                            new RecetaSemilla("Leche entera", "250"),
                            new RecetaSemilla("Leche condensada", "200"),
                            new RecetaSemilla("Crema de leche", "200"))),
            new ProductoSemilla("Torta de Chocolate Intenso & Ganache", TipoProducto.TORTA, "96000",
                    "Doble relleno de ganache de chocolate 70 % sobre bizcocho de cacao.",
                    "/images/torta-chocolate.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "300"),
                            new RecetaSemilla("Cacao alcalino en polvo", "100"),
                            new RecetaSemilla("Chocolate semiamargo 70 %", "250"),
                            new RecetaSemilla("Crema de leche", "300"),
                            new RecetaSemilla("Mantequilla sin sal", "150"))),
            new ProductoSemilla("Torta de Fresas con Crema", TipoProducto.TORTA, "82000",
                    "Bizcocho de vainilla, crema batida artesanal y fresas frescas de temporada.",
                    "/images/torta-fresa.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "300"),
                            new RecetaSemilla("Huevos AA", "6"),
                            new RecetaSemilla("Crema de leche", "400"),
                            new RecetaSemilla("Fresas frescas", "300"),
                            new RecetaSemilla("Esencia de vainilla", "10"))),
            new ProductoSemilla("Torta de Arequipe y Almendras", TipoProducto.TORTA, "88000",
                    "Capas de vainilla, dulce de leche artesanal y almendras tostadas.",
                    "/images/pastel-artesanal-default.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "300"),
                            new RecetaSemilla("Huevos AA", "6"),
                            new RecetaSemilla("Dulce de leche (Arequipe)", "350"),
                            new RecetaSemilla("Almendras fileteadas", "120"),
                            new RecetaSemilla("Mantequilla sin sal", "150"))),
            new ProductoSemilla("Caja de 6 Cupcakes Surtidos", TipoProducto.POSTRE, "45000",
                    "Seis cupcakes decorados a mano: vainilla, chocolate y red velvet.",
                    "/images/cupcakes.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "250"),
                            new RecetaSemilla("Azúcar refinada", "180"),
                            new RecetaSemilla("Mantequilla sin sal", "150"),
                            new RecetaSemilla("Huevos AA", "3"),
                            new RecetaSemilla("Cacao alcalino en polvo", "40"))),
            new ProductoSemilla("Brownie Melcochudo con Nueces (Pack x4)", TipoProducto.POSTRE, "38000",
                    "Cuatro brownies de chocolate semiamargo con cacao puro y textura melcochuda.",
                    "/images/torta-chocolate.svg",
                    List.of(new RecetaSemilla("Chocolate semiamargo 70 %", "200"),
                            new RecetaSemilla("Mantequilla sin sal", "150"),
                            new RecetaSemilla("Azúcar refinada", "150"),
                            new RecetaSemilla("Huevos AA", "3"),
                            new RecetaSemilla("Cacao alcalino en polvo", "30"))),
            new ProductoSemilla("Torta Personalizada Base (15 Porciones)", TipoProducto.TORTA, "110000",
                    "Torta base configurable en sabor y relleno para eventos y celebraciones.",
                    "/images/pastel-artesanal-default.svg",
                    List.of(new RecetaSemilla("Harina de trigo repostera", "400"),
                            new RecetaSemilla("Azúcar refinada", "250"),
                            new RecetaSemilla("Mantequilla sin sal", "200"),
                            new RecetaSemilla("Huevos AA", "8"),
                            new RecetaSemilla("Esencia de vainilla", "15"))));

    private final UsuarioRepository usuarioRepository;
    private final IngredienteRepository ingredienteRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           IngredienteRepository ingredienteRepository,
                           ProductoRepository productoRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            sembrarUsuarios();
        }
        sembrarIngredientes();
        sembrarProductos();
    }

    private void sembrarUsuarios() {
        guardarUsuario("Administrador", "admin@caketrack.com", Rol.ADMIN);
        guardarUsuario("Cajero de prueba", "cajero@caketrack.com", Rol.CAJERO);
        guardarUsuario("Pastelero de prueba", "pastelero@caketrack.com", Rol.PASTELERO);
        guardarUsuario("Repartidor de prueba", "repartidor@caketrack.com", Rol.REPARTIDOR);
        guardarUsuario("Cliente de prueba", "cliente@caketrack.com", Rol.CLIENTE);
    }

    private void guardarUsuario(String nombre, String correo, Rol rol) {
        usuarioRepository.save(new Usuario(nombre, correo, passwordEncoder.encode(PASSWORD_PRUEBA), rol));
    }

    private void sembrarIngredientes() {
        Map<String, Ingrediente> existentes = ingredienteRepository.findAll().stream()
                .collect(Collectors.toMap(ingrediente -> ingrediente.getNombre().toLowerCase(Locale.ROOT),
                        Function.identity(), (primero, segundo) -> primero));
        for (IngredienteSemilla semilla : INGREDIENTES) {
            Ingrediente existente = existentes.get(semilla.nombre().toLowerCase(Locale.ROOT));
            if (existente == null) {
                ingredienteRepository.save(new Ingrediente(semilla.nombre(), semilla.unidad(),
                        new BigDecimal(semilla.cantidad()), new BigDecimal(semilla.minimo())));
            } else {
                normalizarUnidad(existente, semilla.unidad());
            }
        }
    }

    /**
     * Las recetas usan g y ml, pero una base creada con el Sprint 1 puede tener el mismo
     * ingrediente en kg o L. Sin esta conversión, Cocina compararía 3.00 (litros) con 400 (ml)
     * y bloquearía el pedido por stock insuficiente.
     */
    private void normalizarUnidad(Ingrediente ingrediente, String unidadSemilla) {
        String unidadActual = ingrediente.getUnidadMedida();
        if (unidadActual == null || unidadActual.equalsIgnoreCase(unidadSemilla)) {
            return;
        }
        BigDecimal factor = factorConversion(unidadActual, unidadSemilla);
        if (factor == null) {
            return;
        }
        ingrediente.actualizar(ingrediente.getNombre(), unidadSemilla,
                ingrediente.getCantidadActual().multiply(factor),
                ingrediente.getStockMinimo().multiply(factor));
        ingredienteRepository.save(ingrediente);
    }

    private BigDecimal factorConversion(String unidadActual, String unidadSemilla) {
        if (unidadActual.equalsIgnoreCase("kg") && unidadSemilla.equalsIgnoreCase("g")) {
            return new BigDecimal("1000");
        }
        if (unidadActual.equalsIgnoreCase("L") && unidadSemilla.equalsIgnoreCase("ml")) {
            return new BigDecimal("1000");
        }
        return null;
    }

    private void sembrarProductos() {
        Map<String, Ingrediente> ingredientesPorNombre = ingredienteRepository.findAll().stream()
                .collect(Collectors.toMap(ingrediente -> ingrediente.getNombre().toLowerCase(Locale.ROOT),
                        Function.identity(), (primero, segundo) -> primero));
        Set<String> existentes = productoRepository.findAll().stream()
                .map(producto -> producto.getNombre().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        for (ProductoSemilla semilla : PRODUCTOS) {
            if (existentes.contains(semilla.nombre().toLowerCase(Locale.ROOT))) {
                continue;
            }
            Producto producto = new Producto(semilla.nombre(), semilla.tipo(),
                    new BigDecimal(semilla.precio()), semilla.descripcion());
            producto.asignarImagen(semilla.imagen());
            for (RecetaSemilla item : semilla.receta()) {
                Ingrediente ingrediente = ingredientesPorNombre.get(item.ingrediente().toLowerCase(Locale.ROOT));
                if (ingrediente == null) {
                    throw new IllegalStateException("Ingrediente semilla no encontrado: " + item.ingrediente());
                }
                producto.agregarIngrediente(ingrediente, new BigDecimal(item.cantidad()));
            }
            producto.marcarDisponible();
            productoRepository.save(producto);
        }
    }
}
