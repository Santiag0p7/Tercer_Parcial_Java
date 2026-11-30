package com.caketrack.controller;

import com.caketrack.model.EstadoPedido;
import com.caketrack.model.Ingrediente;
import com.caketrack.model.Pedido;
import com.caketrack.repository.IngredienteRepository;
import com.caketrack.repository.PedidoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CocinaKdsController {

    private static final String VISTA_KDS = "cocina/kds";
    private static final String REDIRECT_KDS = "redirect:/cocina/kds";
    private static final List<EstadoPedido> ESTADOS_ACTIVOS = List.of(
            EstadoPedido.EN_COLA,
            EstadoPedido.EN_PREPARACION,
            EstadoPedido.HORNEANDO,
            EstadoPedido.LISTO_PARA_ENTREGA);

    private final PedidoRepository pedidoRepository;
    private final IngredienteRepository ingredienteRepository;

    public CocinaKdsController(PedidoRepository pedidoRepository, IngredienteRepository ingredienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    @GetMapping("/cocina/kds")
    public String tablero(Model model) {
        model.addAttribute("pedidos", pedidoRepository.findByEstadoInOrderByFechaEntregaAsc(ESTADOS_ACTIVOS));
        return VISTA_KDS;
    }

    @PostMapping("/cocina/kds/{id}/avanzar-estado")
    @Transactional
    public String avanzarEstado(@PathVariable Long id, RedirectAttributes redirect) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        try {
            if (pedido.getEstado() == EstadoPedido.EN_COLA) {
                descontarInsumos(pedido);
                pedido.iniciarPreparacion();
                redirect.addFlashAttribute("mensaje", "Preparación iniciada para " + pedido.getCodigoPedido()
                        + ". Inventario descontado");
            } else {
                pedido.avanzarProduccion();
                redirect.addFlashAttribute("mensaje", "Pedido " + pedido.getCodigoPedido()
                        + " actualizado a " + pedido.getEstado());
            }
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return REDIRECT_KDS;
    }

    private void descontarInsumos(Pedido pedido) {
        Map<Long, BigDecimal> requeridas = pedido.cantidadesRequeridasPorIngrediente();
        Map<Long, Ingrediente> bloqueados = new LinkedHashMap<>();
        List<String> faltantes = new ArrayList<>();

        for (Map.Entry<Long, BigDecimal> requerida : requeridas.entrySet()) {
            Ingrediente ingrediente = ingredienteRepository.findByIdForUpdate(requerida.getKey())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingrediente no encontrado"));
            bloqueados.put(requerida.getKey(), ingrediente);
            if (!ingrediente.tieneStockPara(requerida.getValue())) {
                faltantes.add(ingrediente.getNombre() + " (faltan "
                        + ingrediente.faltantePara(requerida.getValue()) + " " + ingrediente.getUnidadMedida() + ")");
            }
        }

        if (!faltantes.isEmpty()) {
            throw new IllegalStateException("Stock insuficiente: " + String.join("; ", faltantes));
        }

        for (Map.Entry<Long, BigDecimal> requerida : requeridas.entrySet()) {
            bloqueados.get(requerida.getKey()).descontar(requerida.getValue());
        }
    }
}
