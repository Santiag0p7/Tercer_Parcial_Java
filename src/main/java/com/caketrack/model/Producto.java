package com.caketrack.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Entity
@Table(name = "productos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoProducto tipo;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private boolean disponible = false;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecetaItem> receta = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Producto(String nombre, TipoProducto tipo, BigDecimal precio, String descripcion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
        this.descripcion = descripcion;
    }

    public void agregarIngrediente(Ingrediente ingrediente, BigDecimal cantidad) {
        Optional<RecetaItem> existente = receta.stream()
                .filter(item -> item.getIngrediente().equals(ingrediente))
                .findFirst();
        if (existente.isPresent()) {
            existente.get().cambiarCantidad(cantidad);
        } else {
            receta.add(new RecetaItem(this, ingrediente, cantidad));
        }
    }

    public void quitarIngrediente(Ingrediente ingrediente) {
        receta.removeIf(item -> item.getIngrediente().equals(ingrediente));
        if (!tieneReceta()) {
            this.disponible = false;
        }
    }

    public boolean tieneReceta() {
        return !receta.isEmpty();
    }

    public void marcarDisponible() {
        if (!tieneReceta()) {
            throw new IllegalStateException("El producto debe tener al menos un ingrediente asociado");
        }
        this.disponible = true;
    }

    public void marcarNoDisponible() {
        this.disponible = false;
    }

    public boolean isDisponibleReal() {
        return disponible && tieneReceta();
    }

    public void asignarImagen(String imagenUrl) {
        this.imagenUrl = (imagenUrl == null || imagenUrl.isBlank()) ? null : imagenUrl.trim();
    }

    /**
     * Imagen del producto. Si no se cargó una explícita, se deduce del nombre.
     * El orden importa: los ingredientes concretos se evalúan antes que la categoría
     * genérica "postre", para que "Postre de fresas" use la imagen de fresas.
     */
    @Transient
    public String getImagenEfectiva() {
        if (imagenUrl != null && !imagenUrl.isBlank()) {
            return imagenUrl;
        }
        String clave = nombre == null ? "" : nombre.toLowerCase(Locale.ROOT);
        if (clave.contains("red velvet") || clave.contains("terciopelo")) {
            return "/images/red-velvet.svg";
        }
        if (clave.contains("cheesecake") || clave.contains("queso")) {
            return "/images/cheesecake.svg";
        }
        if (clave.contains("fresa") || clave.contains("frutos rojos") || clave.contains("frambuesa")) {
            return "/images/torta-fresa.svg";
        }
        if (clave.contains("cupcake") || clave.contains("muffin")) {
            return "/images/cupcakes.svg";
        }
        if (clave.contains("chocolate") || clave.contains("cacao") || clave.contains("brownie")) {
            return "/images/torta-chocolate.svg";
        }
        if (clave.contains("postre")) {
            return "/images/cupcakes.svg";
        }
        return "/images/pastel-artesanal-default.svg";
    }
}
