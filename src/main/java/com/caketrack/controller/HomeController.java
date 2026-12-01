package com.caketrack.controller;

import com.caketrack.model.EstadoPedido;
import com.caketrack.model.Ingrediente;
import com.caketrack.model.Pedido;
import com.caketrack.model.Producto;
import com.caketrack.repository.IngredienteRepository;
import com.caketrack.repository.PedidoRepository;
import com.caketrack.repository.ProductoRepository;
import com.caketrack.repository.UsuarioRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

@Controller
public class HomeController {

    private final ProductoRepository productoRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public HomeController(ProductoRepository productoRepository,
                          IngredienteRepository ingredienteRepository,
                          UsuarioRepository usuarioRepository,
                          PedidoRepository pedidoRepository) {
        this.productoRepository = productoRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/")
    public String landing(Authentication authentication, Model model) {
        if (estaAutenticado(authentication)) {
            return "redirect:/inicio";
        }
        cargarLanding(model);
        return "landing";
    }

    @GetMapping("/login")
    public String login(Authentication authentication, Model model) {
        if (estaAutenticado(authentication)) {
            return "redirect:/inicio";
        }
        cargarLanding(model);
        return "landing";
    }

    @GetMapping("/inicio")
    public String inicio(Principal principal, Model model) {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        LocalDateTime desde = hoy.atStartOfDay();
        LocalDateTime hasta = hoy.plusDays(1).atStartOfDay();
        List<Pedido> entregadosHoy = pedidoRepository.findByEstadoAndFechaEntregadoRealBetween(
                EstadoPedido.ENTREGADO, desde, hasta);
        List<Pedido> domiciliosHoy = entregadosHoy.stream().filter(Pedido::isEsDomicilio).toList();
        OptionalDouble tiempoPromedio = domiciliosHoy.stream()
                .filter(pedido -> pedido.getFechaDespacho() != null)
                .mapToLong(pedido -> Duration.between(pedido.getFechaDespacho(), pedido.getFechaEntregadoReal()).toMinutes())
                .average();
        model.addAttribute("entregadosHoy", entregadosHoy.size());
        model.addAttribute("domiciliosCompletadosHoy", domiciliosHoy.size());
        model.addAttribute("ventasHoy", entregadosHoy.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("tiempoPromedioHoras", tiempoPromedio.isPresent() ? tiempoPromedio.getAsDouble() / 60 : null);
        model.addAttribute("domiciliosPendientes", pedidoRepository.findByEstadoAndEsDomicilioTrueAndRepartidorIsNullOrderByFechaEntregaAsc(
                EstadoPedido.LISTO_PARA_ENTREGA).size());
        model.addAttribute("domiciliosEnCamino", pedidoRepository.findByEstadoOrderByFechaCreacionAsc(EstadoPedido.EN_CAMINO).size());
        usuarioRepository.findByCorreo(principal.getName()).ifPresent(usuario -> model.addAttribute("misEnCamino",
                pedidoRepository.findByRepartidorAndEstadoOrderByFechaDespachoAsc(usuario, EstadoPedido.EN_CAMINO).size()));
        model.addAttribute("pedidosPendientesAbono", pedidoRepository.findByEstadoOrderByFechaCreacionAsc(EstadoPedido.PENDIENTE_ABONO).size());
        model.addAttribute("pedidosEnCocina", pedidoRepository.findByEstadoInOrderByFechaEntregaAsc(
                List.of(EstadoPedido.EN_COLA, EstadoPedido.EN_PREPARACION, EstadoPedido.HORNEANDO)).size());
        model.addAttribute("totalUsuarios", usuarioRepository.count());
        model.addAttribute("ingredientesEnAlerta", ingredienteRepository.findAll().stream()
                .filter(Ingrediente::isBajoStockMinimo)
                .count());
        model.addAttribute("productosDisponibles", productoRepository.findByDisponibleTrue().stream()
                .filter(Producto::isDisponibleReal)
                .count());
        return "inicio";
    }

    private void cargarLanding(Model model) {
        List<Producto> productos = productoRepository.findByDisponibleTrue().stream()
                .filter(Producto::isDisponibleReal)
                .sorted(Comparator.comparing(Producto::getNombre))
                .limit(6)
                .toList();
        model.addAttribute("productos", productos);
    }

    private boolean estaAutenticado(Authentication authentication) {
        return authentication != null && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
