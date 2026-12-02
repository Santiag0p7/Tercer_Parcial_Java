# CakeTrack

Autor: Jhoan Santiago Garcia Estupiñan

Sistema de gestión para pastelería artesanal.

# 🎂 CakeTrack — Sistema Web de Gestión para Pastelería Artesanal

**CakeTrack** es una aplicación web monolítica cliente-servidor desarrollada bajo **Scrum (3 Sprints)** y **SDD (Spec-Driven Development)** para digitalizar y controlar el ciclo operativo completo de una pastelería artesanal: desde el catálogo en línea y los encargos personalizados con validación financiera del 50 %, hasta la producción en cocina (KDS) con descuento automático de inventario y el despacho de domicilios.

---

## 🏗️ Arquitectura y Stack Tecnológico

| Componente | Tecnología / Decisión Técnica | Justificación |
| :--- | :--- | :--- |
| **Backend** | Java 21 + Spring Boot 3.x (Spring Web, Spring Security) | Ejecución robusta en contenedor Docker con validación de roles y seguridad BCrypt. |
| **Persistencia** | Spring Data JPA + Hibernate + MySQL (Clever Cloud) | Mapeo relacional de entidades, recetas, inventario y trazabilidad de estados de pedido. |
| **Frontend** | Thymeleaf + Bootstrap 5 + CSS propio (`caketrack.css`) | Arquitectura monolítica renderizada en servidor con sidebar colapsable y diseño responsivo. |
| **Patrón Arquitectónico** | Monolito MVC **sin capa `service`** | Reglas de negocio y transacciones resueltas directamente entre `@Controller`, `@Entity` y `JpaRepository`. |
| **Pruebas** | JUnit 5 + Spring Boot Test + `MockMvc` | Verificación automatizada de reglas de negocio y control de acceso `403 Forbidden` antes de desplegar. |
| **Despliegue** | Docker (multi-stage build) + Render | Puerto por defecto `8097` en local (`${PORT:8097}`) y variable dinámica en producción. |
| **Render** | https://tercer-parcial-java.onrender.com |  

---

## 📋 Matriz de Funcionalidades e Historias de Usuario (`HU-01` a `HU-18`)

### Sprint 1 — Seguridad, Usuarios, Inventario y Catálogo

| ID | Historia de Usuario | Rol(es) | Funcionamiento Implementado | Regla Asociada |
| :--- | :--- | :--- | :--- | :--- |
| **HU-01** | Inicio y cierre de sesión | Todos | Autenticación por correo y contraseña cifrada con `BCrypt` (`$2a$10$...`). | `BR-01` |
| **HU-02** | Recuperación de contraseña | Todos | Generación de enlace con token temporal de un solo uso válido por 30 minutos. | `BR-03` |
| **HU-03** | Gestión de usuarios y roles | `ADMIN` | Creación de cuentas, asignación de los 5 perfiles y activación/desactivación. | `BR-02` |
| **HU-04** | Control de acceso y menús | Todos | Protección de rutas en `SecurityConfig` y filtrado dinámico del sidebar (`sec:authorize`). | `BR-01` |
| **HU-05** | Inventario de ingredientes | `ADMIN` | Registro de materias primas con alerta visual automática cuando `stockActual <= stockMinimo`. | `BR-04` |
| **HU-06** | Productos y recetas | `ADMIN` | Creación de tortas/postres vinculando ingredientes exactos; impide publicar sin receta. | `BR-05` |
| **HU-07** | Catálogo de productos | `CLIENTE`, `CAJERO` | Vitrina responsiva con buscador rápido y asignación automática de imágenes por categoría. | `BR-05` |

### Sprint 2 — Pedidos Personalizados, Abono del 50 % y Cocina KDS

| ID | Historia de Usuario | Rol(es) | Funcionamiento Implementado | Regla Asociada |
| :--- | :--- | :--- | :--- | :--- |
| **HU-08** | Pedido de catálogo y personalizado | `CLIENTE`, `CAJERO` | Selección de productos y configurador opcional de torta (sabor, relleno, cobertura, dedicatoria, porciones). | `BR-06` |
| **HU-09** | Cálculo de total y abono mínimo | `CLIENTE`, `CAJERO` | Cálculo automático en tiempo real del total del pedido y del abono mínimo obligatorio del 50 %. | `BR-07` |
| **HU-10** | Validación de abono en caja | `CAJERO`, `ADMIN` | Bloquea el paso a cocina si el monto validado es `< 50 %`; si es `>= 50 %`, cambia el estado a `EN_COLA`. | `BR-07` |
| **HU-11** | Tablero de Cocina KDS | `PASTELERO` | Visualización en tarjetas de pedidos confirmados ordenados por fecha/hora de entrega más próxima. | `BR-08` |
| **HU-12** | Producción y descuento de stock | `PASTELERO` | Al pasar de `EN_COLA` a `EN_PREPARACION`, descuenta automáticamente los insumos de la receta o bloquea si falta stock. | `BR-08`, `BR-09` |
| **HU-13** | Seguimiento de pedidos | `CLIENTE` | Consulta del estado en tiempo real, progreso de pago y detalles de cada pedido realizado. | — |
| **HU-14** | Liquidación en tienda | `CAJERO`, `ADMIN` | Cobro del saldo pendiente (`50 %` restante) antes de marcar pedidos en tienda como `ENTREGADO`. | `BR-10` |

### Sprint 3 — Domicilios, Repartidores y Cierre Operativo

| ID | Historia de Usuario | Rol(es) | Funcionamiento Implementado | Regla Asociada |
| :--- | :--- | :--- | :--- | :--- |
| **HU-15** | Cola de pedidos para despacho | `REPARTIDOR` | Listado de pedidos a domicilio (`esDomicilio = true`) en estado `LISTO_PARA_ENTREGA`. | `BR-11`, `BR-12` |
| **HU-16** | Toma de ruta de entrega | `REPARTIDOR` | Asignación del pedido al repartidor autenticado y cambio de estado a `EN_CAMINO`. | `BR-11` |
| **HU-17** | Entrega y cobro contraentrega | `REPARTIDOR` | Confirmación de entrega (`ENTREGADO`) con liquidación obligatoria del saldo pendiente contraentrega (`$0`). | `BR-13` |
| **HU-18** | Panel ejecutivo e historial | `ADMIN`, `REPARTIDOR` | Métricas consolidadas de ventas, alertas de inventario, pedidos activos e historial de entregas. | — |

---

## 🛡️ Reglas de Negocio Verificadas (`BR-01` a `BR-13`)

| Código | Regla de Negocio | Validación en el Sistema |
| :--- | :--- | :--- |
| **BR-01 / BR-02** | Autenticación y control por rol | Contraseñas encriptadas con BCrypt; usuarios inactivos no pueden iniciar sesión. |
| **BR-03** | Token de recuperación | Enlace de restablecimiento válido por máximo 30 minutos y de un solo uso. |
| **BR-04** | Alerta de stock mínimo | Resaltado visual en inventario cuando `stockActual <= stockMinimo`. |
| **BR-05** | Receta obligatoria | Ningún producto puede activarse en el catálogo sin al menos un `RecetaItem` asociado. |
| **BR-06** | Anticipación de pedidos | Los encargos personalizados exigen fecha y hora de entrega con mínimo 24 horas de anticipación. |
| **BR-07** | Abono mínimo del 50 % | Ningún pedido pasa a cocina (`EN_COLA`) sin validación de abono `>= 50 %` del total. |
| **BR-08 / BR-09** | Descuento atómico KDS | Al iniciar preparación se descuentan los ingredientes de la receta; si falta uno, se revierte la operación. |
| **BR-10 / BR-13** | Cierre financiero en entrega | No se permite marcar un pedido como `ENTREGADO` si mantiene saldo pendiente sin liquidar. |
| **BR-11 / BR-12** | Validación de domicilio | Los envíos a domicilio requieren dirección y teléfono obligatorios y solo se despachan desde `LISTO_PARA_ENTREGA`. |

---

## 🔄 Flujo Operativo del Pedido (Máquina de Estados)

| Paso | Actor / Rol | Acción Ejecutada | Estado Resultante | Validación Clave |
| :--- | :--- | :--- | :--- | :--- |
| **1** | `CLIENTE` | Registra pedido en catálogo o personalizado | `PENDIENTE_ABONO` | Anticipación ≥ 24 h (`BR-06`) y datos de envío (`BR-12`). |
| **2** | `CAJERO` | Verifica comprobante y aprueba abono inicial | `EN_COLA` | Monto validado ≥ 50 % del total (`BR-07`). |
| **3** | `PASTELERO` | Inicia preparación en tablero KDS | `EN_PREPARACION` | Descuenta receta del inventario o bloquea si falta stock (`BR-08`, `BR-09`). |
| **4** | `PASTELERO` | Hornea y finaliza decoración | `HORNEANDO` → `LISTO_PARA_ENTREGA` | Actualización de avance en tiempo real. |
| **5** | `REPARTIDOR` | Toma pedido en panel de rutas (si es domicilio) | `EN_CAMINO` | Solo pedidos `esDomicilio = true` listos en cocina (`BR-11`). |
| **6** | `REPARTIDOR` / `CAJERO` | Entrega al cliente y liquida saldo restante | `ENTREGADO` | Saldo pendiente debe quedar en `$0` (`BR-10`, `BR-13`). |

---

## 🧪 Matriz de Pruebas Automatizadas (`./mvnw test`)

El proyecto cuenta con **7 suites de pruebas de integración y seguridad** ejecutadas con `JUnit 5` y `MockMvc`:

| Suite de Prueba | Tareas SDD | Escenarios Verificados |
| :--- | :--- | :--- |
| **`AuthSecurityTest`** | `T002`, `T004` | Login con BCrypt, rechazo de credenciales inválidas, expiración de token (30 min) y bloqueo `403 Forbidden` por rol. |
| **`AdminUsuarioTest`** | `T005` | Creación de usuarios por `ADMIN`, verificación de hash `$2a$` en BD y bloqueo de login a usuarios desactivados. |
| **`InventarioRecetaTest`** | `T007` | Detección de stock bajo (`BR-04`) y bloqueo de activación de productos sin receta (`BR-05`). |
| **`CatalogoTest`** | `T009` | Visualización del catálogo para `CLIENTE`/`CAJERO` y ocultamiento de productos inactivos. |
| **`PedidoAbonoTest`** | `T012` | Creación de torta personalizada (`BR-06`), rechazo de paso a cocina con abono `< 50 %` (`BR-07`) y aprobación con `>= 50 %`. |
| **`CocinaKdsInventarioTest`** | `T014` | Descuento exacto de ingredientes al iniciar preparación (`BR-08`) y reversión cuando hay stock insuficiente (`BR-09`). |
| **`DomicilioRepartidorTest`** | `T018` | Validación de dirección/teléfono (`BR-12`), flujo `EN_CAMINO` → `ENTREGADO` con cobro contraentrega (`BR-13`) y seguridad `403`. |

---

## ⚙️ Ejecución Local y Credenciales de Prueba

### Comandos de Ejecución

```bash
# 1. Ejecutar todas las pruebas automatizadas
./mvnw test

# 2. Iniciar la aplicación en el puerto 8097
./mvnw spring-boot:run


## Requisitos

- Java 21+
- MySQL 8.x
- Maven 3.9+

## Compilación

```bash
mvn test-compile
```
