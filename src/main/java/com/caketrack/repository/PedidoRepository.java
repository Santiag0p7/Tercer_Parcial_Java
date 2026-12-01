package com.caketrack.repository;

import com.caketrack.model.EstadoPedido;
import com.caketrack.model.Pedido;
import com.caketrack.model.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteOrderByFechaEntregaAsc(Usuario cliente);

    List<Pedido> findByEstadoOrderByFechaCreacionAsc(EstadoPedido estado);

    List<Pedido> findByEstadoInOrderByFechaEntregaAsc(Collection<EstadoPedido> estados);

    List<Pedido> findByEstadoAndEsDomicilioTrueAndRepartidorIsNullOrderByFechaEntregaAsc(EstadoPedido estado);

    List<Pedido> findByRepartidorAndEstadoOrderByFechaDespachoAsc(Usuario repartidor, EstadoPedido estado);

    List<Pedido> findByRepartidorAndEstadoOrderByFechaEntregadoRealDesc(Usuario repartidor, EstadoPedido estado);

    List<Pedido> findByEstadoAndFechaEntregadoRealBetween(EstadoPedido estado, LocalDateTime desde, LocalDateTime hasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> findByIdForUpdate(@Param("id") Long id);
}
