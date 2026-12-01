package com.caketrack.controller;

import com.caketrack.model.EstadoPedido;
import com.caketrack.model.Pedido;
import com.caketrack.model.Usuario;
import com.caketrack.repository.PedidoRepository;
import com.caketrack.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;

@Controller
public class DomicilioController {

    private static final String VISTA_PANEL = "domicilios/panel";
    private static final String REDIRECT_PANEL = "redirect:/domicilios/panel";

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public DomicilioController(PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/domicilios/panel")
    public String panel(Principal principal, Model model) {
        Usuario usuario = usuarioActual(principal);
        model.addAttribute("cola", pedidoRepository.findByEstadoAndEsDomicilioTrueAndRepartidorIsNullOrderByFechaEntregaAsc(
                EstadoPedido.LISTO_PARA_ENTREGA));
        model.addAttribute("enRuta", pedidoRepository.findByRepartidorAndEstadoOrderByFechaDespachoAsc(
                usuario, EstadoPedido.EN_CAMINO));
        model.addAttribute("historial", pedidoRepository.findByRepartidorAndEstadoOrderByFechaEntregadoRealDesc(
                usuario, EstadoPedido.ENTREGADO).stream().limit(10).toList());
        return VISTA_PANEL;
    }

    @PostMapping("/domicilios/{id}/tomar")
    @Transactional
    public String tomar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        Usuario repartidor = usuarioActual(principal);
        Pedido pedido = buscarPedidoParaActualizar(id);
        try {
            pedido.tomarParaDespacho(repartidor, LocalDateTime.now());
            redirect.addFlashAttribute("mensaje", "Pedido " + pedido.getCodigoPedido() + " en camino");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_PANEL;
    }

    @PostMapping("/domicilios/{id}/confirmar-entrega")
    @Transactional
    public String confirmarEntrega(@PathVariable Long id,
                                   @RequestParam(name = "recaudo", required = false) BigDecimal recaudo,
                                   @RequestParam(name = "observacion", required = false) String observacion,
                                   Principal principal,
                                   RedirectAttributes redirect) {
        Usuario repartidor = usuarioActual(principal);
        Pedido pedido = buscarPedidoParaActualizar(id);
        try {
            pedido.confirmarEntregaDomicilio(repartidor, recaudo, observacion, LocalDateTime.now());
            redirect.addFlashAttribute("mensaje", "Entrega del pedido " + pedido.getCodigoPedido() + " confirmada");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_PANEL;
    }

    private Pedido buscarPedidoParaActualizar(Long id) {
        return pedidoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private Usuario usuarioActual(Principal principal) {
        return usuarioRepository.findByCorreo(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuario no autorizado"));
    }
}
