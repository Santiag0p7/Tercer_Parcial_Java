# CakeTrack

Autor: Jhoan Santiago Garcia Estupiñan

Sistema de gestión para pastelería artesanal.

## Tecnología

# 🎂 CakeTrack — Sistema Web de Gestión para Pastelería Artesanal

**CakeTrack** es una aplicación web monolítica cliente-servidor desarrollada para digitalizar y controlar el ciclo operativo completo de una pastelería artesanal: desde el catálogo en línea y los encargos personalizados con validación financiera del 50 %, hasta la producción en cocina (KDS) con descuento automático de inventario y el despacho de domicilios.

---

## 🚀 Stack Tecnológico y Arquitectura

* **Lenguaje y Framework:** Java 21 + Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Security).
* **Frontend Monolítico:** Thymeleaf + Bootstrap 5 + CSS personalizado (`caketrack.css` basado en sistema de diseño boutique) + JavaScript vanilla.
* **Base de Datos:** MySQL (alojada en **Clever Cloud**).
* **Despliegue y Contenedores:** Docker (multi-stage build) desplegado en **Render**.
* **Metodología de Desarrollo:** Scrum (3 Sprints) + **SDD (Spec-Driven Development)** con pruebas automatizadas (`JUnit 5` + `MockMvc`).
* **Principio Arquitectónico:** Arquitectura monolítica limpia **sin capa `service`**, resolviendo las reglas de dominio, validaciones y transacciones directamente entre controladores (`@Controller`), entidades (`@Entity`) y repositorios (`JpaRepository`).

---

## 👥 Roles y Funcionalidades Principales

El sistema gestiona la seguridad y vistas dinámicas mediante **Spring Security** con contraseñas cifradas en **BCrypt**, diferenciando **5 perfiles operativos**:

1. **Administrador (`ADMIN`)**
   * Gestión integral de usuarios y asignación de roles (`HU-03`).
   * Control de inventario de materias primas con alertas automáticas de stock mínimo (`HU-05`).
   * Creación de tortas y postres con configuración obligatoria de recetas vinculadas a ingredientes (`HU-06`).
   * Panel ejecutivo con métricas consolidadas de ventas, inventario y entregas.

2. **Cliente (`CLIENTE`)**
   * Consulta del catálogo gourmet con asignación inteligente de fotografías por categoría (`HU-07`).
   * Creación de pedidos en vitrina o encargos personalizados (sabor de bizcocho, relleno, cobertura, porciones, dedicatoria y modalidad de entrega en tienda o domicilio) (`HU-08`, `HU-09`).
   * Seguimiento en tiempo real del estado de sus pedidos (`HU-13`).

3. **Cajero (`CAJERO`)**
   * Validación financiera obligatoria: verifica y aprueba el **abono mínimo del 50 %** antes de liberar cualquier pedido hacia cocina (`HU-10`).
   * Liquidación de saldos restantes para entregas en tienda (`HU-14`).

4. **Pastelero (`PASTELERO`)**
   * **Tablero de Cocina KDS (Kitchen Display System):** Visualización de pedidos confirmados ordenados por prioridad y fecha de entrega (`HU-11`).
   * Cambio de estados en producción (`EN_COLA` → `EN_PREPARACION` → `HORNEANDO` → `LISTO_PARA_ENTREGA`) con **descuento automático de ingredientes** en el inventario y bloqueo preventivo si falta materia prima (`HU-12`).

5. **Repartidor (`REPARTIDOR`)**
   * Panel móvil de rutas para tomar pedidos a domicilio listos en cocina (`EN_CAMINO`) (`HU-15`, `HU-16`).
   * Confirmación de entrega física (`ENTREGADO`) y registro de recaudo contraentrega del saldo pendiente (`HU-17`).

---

## 🔄 Flujo Operativo del Pedido (Ciclo de Vida)

```text
[CLIENTE] Crea Pedido ──▶ PENDIENTE_ABONO
                              │
[CAJERO] Valida Abono ≥ 50% ──┼──▶ EN_COLA (Aparece en Cocina KDS)
                              │
[PASTELERO] Inicia Prep. ─────┼──▶ EN_PREPARACION (Descuenta receta del inventario)
                              │
[PASTELERO] Hornea y Termina ─┼──▶ HORNEANDO ──▶ LISTO_PARA_ENTREGA
                              │
[REPARTIDOR] Toma Ruta ───────┼──▶ EN_CAMINO
                              │
[REPARTIDOR / CAJERO] Cobra ──┴──▶ ENTREGADO (Saldo $0)

## Estructura del proyecto

```
caketrackproyecto/
├── specs/          # Especificaciones (SDD)
├── docs/adr/       # Decisiones de arquitectura
├── ia/             # Bitácora de IA
└── src/            # Código fuente
    ├── main/java/com/caketrack/
    │   ├── model/
    │   ├── repository/
    │   ├── controller/
    │   └── config/
    └── main/resources/
        ├── application.properties
        ├── templates/
        └── static/
```

## Requisitos

- Java 21+
- MySQL 8.x
- Maven 3.9+

## Compilación

```bash
mvn test-compile
```
