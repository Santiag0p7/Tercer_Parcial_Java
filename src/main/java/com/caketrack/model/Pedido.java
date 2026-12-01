package com.caketrack.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

@Entity
@Table(name = "pedidos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pedido {

    private static final BigDecimal PORCENTAJE_ABONO_MINIMO = new BigDecimal("0.50");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_pedido", unique = true, length = 20)
    private String codigoPedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_entrega", nullable = false)
    private LocalDateTime fechaEntrega;

    @Column(name = "es_personalizado", nullable = false)
    private boolean esPersonalizado;

    @Column(name = "sabor_bizcocho", length = 100)
    private String saborBizcocho;

    @Column(length = 100)
    private String relleno;

    @Column(length = 100)
    private String cobertura;

    @Column(length = 200)
    private String dedicatoria;

    private Integer porciones;

    @Column(name = "notas_adicionales", columnDefinition = "TEXT")
    private String notasAdicionales;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "monto_abonado", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoAbonado = BigDecimal.ZERO;

    @Column(name = "abono_validado", nullable = false)
    private boolean abonoValidado = false;

    @Column(name = "referencia_pago", length = 100)
    private String referenciaPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoPedido estado = EstadoPedido.PENDIENTE_ABONO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "es_domicilio", nullable = false)
    private boolean esDomicilio = false;

    @Column(name = "direccion_entrega", length = 255)
    private String direccionEntrega;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @ManyToOne
    @JoinColumn(name = "repartidor_id")
    private Usuario repartidor;

    @Column(name = "fecha_despacho")
    private LocalDateTime fechaDespacho;

    @Column(name = "fecha_entregado_real")
    private LocalDateTime fechaEntregadoReal;

    @Column(name = "observacion_entrega", length = 255)
    private String observacionEntrega;

    public Pedido(Usuario cliente, LocalDateTime fechaCreacion, LocalDateTime fechaEntrega, boolean esPersonalizado) {
        this.cliente = cliente;
        this.fechaCreacion = fechaCreacion;
        this.fechaEntrega = fechaEntrega;
        this.esPersonalizado = esPersonalizado;
    }

    public void agregarProducto(Producto producto, int cantidad) {
        detalles.add(new DetallePedido(this, producto, cantidad));
        recalcularTotal();
    }

    public void recalcularTotal() {
        this.total = detalles.stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void fijarTotal(BigDecimal nuevoTotal) {
        if (nuevoTotal == null || nuevoTotal.signum() <= 0) {
            throw new IllegalArgumentException("El total del pedido debe ser mayor que cero");
        }
        if (!esPersonalizado || !detalles.isEmpty()) {
            throw new IllegalStateException("Solo los pedidos personalizados sin productos pueden fijar el total manualmente");
        }
        if (estado != EstadoPedido.PENDIENTE_ABONO) {
            throw new IllegalStateException("El pedido ya no está pendiente de abono");
        }
        this.total = nuevoTotal;
    }

    public void registrarPago(BigDecimal monto, String referencia) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El abono debe ser mayor que cero");
        }
        if (total.signum() <= 0) {
            throw new IllegalStateException("Primero debe fijarse el total del pedido");
        }
        this.montoAbonado = this.montoAbonado.add(monto);
        this.referenciaPago = referencia;
    }

    public void validarAbono() {
        if (estado != EstadoPedido.PENDIENTE_ABONO) {
            throw new IllegalStateException("El pedido no está pendiente de abono");
        }
        if (!cumpleAbonoMinimo()) {
            throw new IllegalStateException("El abono mínimo es el 50 % del total ("
                    + getAbonoMinimoRequerido().stripTrailingZeros().toPlainString() + ")");
        }
        this.abonoValidado = true;
        this.estado = EstadoPedido.EN_COLA;
    }

    public Map<Long, BigDecimal> cantidadesRequeridasPorIngrediente() {
        Map<Long, BigDecimal> requeridas = new TreeMap<>();
        for (DetallePedido detalle : detalles) {
            for (RecetaItem item : detalle.getProducto().getReceta()) {
                BigDecimal necesaria = item.getCantidad().multiply(BigDecimal.valueOf(detalle.getCantidad()));
                requeridas.merge(item.getIngrediente().getId(), necesaria, BigDecimal::add);
            }
        }
        return requeridas;
    }

    public List<String> resumenInsumos() {
        Map<Long, BigDecimal> cantidades = cantidadesRequeridasPorIngrediente();
        Map<Long, String> lineas = new TreeMap<>();
        for (DetallePedido detalle : detalles) {
            for (RecetaItem item : detalle.getProducto().getReceta()) {
                Ingrediente ingrediente = item.getIngrediente();
                lineas.computeIfAbsent(ingrediente.getId(), id -> ingrediente.getNombre() + ": "
                        + cantidades.get(id).stripTrailingZeros().toPlainString() + " " + ingrediente.getUnidadMedida());
            }
        }
        return new ArrayList<>(lineas.values());
    }

    public void iniciarPreparacion() {
        if (estado != EstadoPedido.EN_COLA) {
            throw new IllegalStateException("Solo los pedidos en cola pueden iniciar preparación");
        }
        this.estado = EstadoPedido.EN_PREPARACION;
    }

    public void avanzarProduccion() {
        if (estado == EstadoPedido.EN_PREPARACION) {
            this.estado = EstadoPedido.HORNEANDO;
        } else if (estado == EstadoPedido.HORNEANDO) {
            this.estado = EstadoPedido.LISTO_PARA_ENTREGA;
        } else {
            throw new IllegalStateException("El pedido no puede avanzar desde " + estado);
        }
    }

    public void marcarEntregado() {
        if (esDomicilio) {
            throw new IllegalStateException("Los pedidos a domicilio se entregan desde el panel de domicilios");
        }
        if (estado != EstadoPedido.LISTO_PARA_ENTREGA) {
            throw new IllegalStateException("Solo los pedidos listos pueden entregarse");
        }
        if (!puedeEntregarse()) {
            throw new IllegalStateException("El pedido tiene saldo pendiente de "
                    + getSaldoPendiente().stripTrailingZeros().toPlainString());
        }
        this.fechaEntregadoReal = LocalDateTime.now();
        this.estado = EstadoPedido.ENTREGADO;
    }

    public void definirEntrega(String direccion, String telefono) {
        String dir = direccion == null ? "" : direccion.trim();
        String tel = telefono == null ? "" : telefono.trim();
        if (dir.length() < 10) {
            throw new IllegalArgumentException("La dirección de entrega debe tener al menos 10 caracteres");
        }
        if (!tel.matches("^\\+?[0-9]{7,15}$")) {
            throw new IllegalArgumentException("El teléfono de contacto no es válido");
        }
        this.esDomicilio = true;
        this.direccionEntrega = dir;
        this.telefonoContacto = tel;
    }

    public boolean esDespachable() {
        return esDomicilio && estado == EstadoPedido.LISTO_PARA_ENTREGA && repartidor == null;
    }

    public void tomarParaDespacho(Usuario quien, LocalDateTime ahora) {
        if (repartidor != null && estado == EstadoPedido.EN_CAMINO) {
            throw new IllegalStateException("Este pedido ya fue tomado por otro repartidor");
        }
        if (!esDespachable()) {
            throw new IllegalStateException("Solo los pedidos a domicilio listos pueden despacharse");
        }
        this.repartidor = quien;
        this.fechaDespacho = ahora;
        this.estado = EstadoPedido.EN_CAMINO;
    }

    public void confirmarEntregaDomicilio(Usuario quien, BigDecimal recaudo, String observacion, LocalDateTime ahora) {
        if (estado != EstadoPedido.EN_CAMINO) {
            throw new IllegalStateException("Solo los pedidos en camino pueden confirmarse como entregados");
        }
        if (repartidor == null || !Objects.equals(repartidor.getId(), quien.getId())) {
            throw new IllegalStateException("Este pedido está asignado a otro repartidor");
        }
        BigDecimal saldo = getSaldoPendiente();
        String saldoTexto = saldo.stripTrailingZeros().toPlainString();
        if (saldo.signum() > 0) {
            if (recaudo == null || recaudo.signum() <= 0) {
                throw new IllegalStateException("Debe registrar el recaudo de " + saldoTexto + " antes de confirmar la entrega");
            }
            if (recaudo.compareTo(saldo) != 0) {
                throw new IllegalStateException("El recaudo debe ser igual al saldo pendiente de " + saldoTexto);
            }
            registrarPago(recaudo, "CONTRAENTREGA");
        }
        this.observacionEntrega = observacion == null || observacion.isBlank() ? null : observacion.trim();
        this.fechaEntregadoReal = ahora;
        this.estado = EstadoPedido.ENTREGADO;
    }

    public BigDecimal getSaldoPendiente() {
        return total.subtract(montoAbonado);
    }

    public BigDecimal getAbonoMinimoRequerido() {
        return total.multiply(PORCENTAJE_ABONO_MINIMO).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean cumpleAbonoMinimo() {
        return montoAbonado.compareTo(getAbonoMinimoRequerido()) >= 0;
    }

    public int porcentajePagado() {
        if (total.signum() <= 0) {
            return 0;
        }
        BigDecimal porcentaje = montoAbonado.multiply(BigDecimal.valueOf(100)).divide(total, 0, RoundingMode.HALF_UP);
        return Math.min(100, porcentaje.intValue());
    }

    public boolean puedeEntregarse() {
        return getSaldoPendiente().compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean cumpleAnticipacion(LocalDateTime ahora) {
        return !fechaEntrega.isBefore(ahora.plusHours(24));
    }

    public void definirPersonalizacion(String sabor, String relleno, String cobertura, String dedicatoria,
                                       Integer porciones, String notas) {
        this.saborBizcocho = sabor;
        this.relleno = relleno;
        this.cobertura = cobertura;
        this.dedicatoria = dedicatoria;
        this.porciones = porciones;
        this.notasAdicionales = notas;
    }

    public void asignarCodigo() {
        this.codigoPedido = "CT-" + fechaCreacion.getYear() + "-" + String.format("%04d", id);
    }
}
