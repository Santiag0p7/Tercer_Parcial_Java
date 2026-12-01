# Especificación Funcional CakeTrack — Sprint 1

## Metadatos

| Campo | Valor |
|-------|-------|
| **ID** | SPEC-CAKETRACK-001 |
| **Versión** | 1.0 |
| **Estado** | En revisión - Puerta 1 |
| **Autor** | Jhoan Santiago García Estupiñán |
| **Fecha** | 2026-11-16 |
| **Alcance** | Sprint 1 (HU-01 a HU-07) |

---

## 1. Contexto

CakeTrack es un sistema de gestión para pastelería artesanal que permite administrar usuarios, roles, ingredientes, recetas y catálogo de productos. El objetivo del Sprint 1 es establecer la base funcional del sistema: autenticación, control de acceso, gestión de usuarios, ingredientes y catálogo de productos.

### 1.1 Problema

La pastelería opera sin un sistema centralizado para gestionar:
- Acceso de usuarios con roles diferenciados (CLIENTE, CAJERO, PASTELERO, REPARTIDOR, ADMIN).
- Control de inventario de ingredientes con alertas de stock mínimo.
- Catálogo de productos (tortas y postres) con recetas y disponibilidad.

### 1.2 Objetivo (Product Goal)

Implementar un sistema web monolítico cliente-servidor que permita:
1. Autenticar usuarios con correo y contraseña.
2. Gestionar usuarios y asignar roles.
3. Controlar inventario de ingredientes con alertas visuales.
4. Administrar catálogo de productos con recetas asociadas.
5. Filtrar acceso a funcionalidades según el rol del usuario autenticado.

### 1.3 No-Objetivos del Sprint 1

Quedan **explícitamente excluidos** de esta versión:
- Encargos personalizados de tortas o postres.
- Panel de visualización en cocina (KDS - Kitchen Display System).
- Gestión de domicilios o entregas.
- Integración con pasarelas de pago.
- Notificaciones por correo electrónico o SMS.

---

## 2. Actores / Roles del Sistema

| Rol | Descripción |
|-----|-------------|
| **CLIENTE** | Usuario final que consulta el catálogo público de productos. |
| **CAJERO** | Procesa pedidos y gestiona información básica de clientes. |
| **PASTELERO** | Gestiona ingredientes, recetas y marca productos como disponibles. |
| **REPARTIDOR** | Consulta pedidos asignados para entrega (sin funcionalidad activa en Sprint 1). |
| **ADMIN** | Gestiona usuarios, asigna roles y controla activación/desactivación de cuentas. |

---

## 3. Reglas de Negocio

| ID | Regla |
|----|-------|
| **BR-01** | Toda contraseña debe almacenarse cifrada con BCrypt y tener mínimo 8 caracteres. |
| **BR-02** | Un usuario inactivo (`activo = false`) no puede iniciar sesión aunque sus credenciales sean válidas. |
| **BR-03** | El enlace de recuperación de contraseña es de un solo uso y expira exactamente a los 30 minutos. |
| **BR-04** | Todo ingrediente cuya cantidad actual sea menor o igual a su stock mínimo debe marcarse visualmente en estado de alerta de reposición. |
| **BR-05** | Un producto del catálogo solo puede marcarse como disponible si tiene al menos un ingrediente asociado en su receta. |

---

## 4. Requisitos Funcionales (Sintaxis EARS)

### 4.1 Autenticación y Sesión

| ID | Requisito | Tipo EARS |
|----|-----------|-----------|
| **REQ-CAKE-001** | El sistema debe autenticar al usuario mediante correo electrónico y contraseña. | Ubiquitous |
| **REQ-CAKE-002** | Cuando el usuario envía credenciales válidas, el sistema debe crear una sesión activa y redirigir al usuario según su rol. | Event-driven |
| **REQ-CAKE-003** | El sistema debe cerrar la sesión del usuario cuando este solicita el cierre de sesión. | Ubiquitous |

### 4.2 Recuperación de Contraseña

| ID | Requisito | Tipo EARS |
|----|-----------|-----------|
| **REQ-CAKE-004** | Cuando el usuario solicita recuperación de contraseña, el sistema debe generar un token de un solo uso con vigencia de 30 minutos. | Event-driven |
| **REQ-CAKE-005** | Si el token de recuperación ha expirado o ya fue utilizado, el sistema debe rechazar el cambio de contraseña y mostrar mensaje de error. | State-driven |

### 4.3 Gestión de Usuarios

| ID | Requisito | Tipo EARS |
|----|-----------|-----------|
| **REQ-CAKE-006** | El sistema debe permitir al ADMIN crear usuarios y asignarles uno de los 5 roles definidos (CLIENTE, CAJERO, PASTELERO, REPARTIDOR, ADMIN). | Ubiquitous |
| **REQ-CAKE-007** | El sistema debe permitir al ADMIN activar o desactivar cuentas de usuario. | Ubiquitous |

### 4.4 Control de Acceso por Rol

| ID | Requisito | Tipo EARS |
|----|-----------|-----------|
| **REQ-CAKE-008** | El sistema debe filtrar el menú lateral y superior mostrando únicamente las opciones permitidas para el rol del usuario autenticado. | Ubiquitous |
| **REQ-CAKE-009** | Si un usuario intenta acceder por URL a una ruta no autorizada para su rol, el sistema debe responder con código HTTP 403 (Forbidden). | State-driven |

### 4.5 Gestión de Ingredientes y Catálogo

| ID | Requisito | Tipo EARS |
|----|-----------|-----------|
| **REQ-CAKE-010** | El sistema debe permitir registrar y actualizar ingredientes con nombre, unidad de medida, cantidad actual y stock mínimo. | Ubiquitous |
| **REQ-CAKE-011** | El sistema debe permitir crear productos del catálogo (tortas y postres) asociando ingredientes y cantidades de su receta. | Ubiquitous |
| **REQ-CAKE-012** | El sistema debe permitir consultar el catálogo de productos mostrando nombre, precio y estado de disponibilidad. | Ubiquitous |

---

## 5. Requisitos No Funcionales

| ID | Requisito | Métrica |
|----|-----------|---------|
| **NFR-CAKE-001** | **Seguridad**: Todas las contraseñas deben almacenarse cifradas con BCrypt. Ninguna contraseña en texto plano debe persistir en la base de datos. | Cumplimiento binario |
| **NFR-CAKE-002** | **Rendimiento**: El tiempo de respuesta para operaciones de consulta (catálogo, ingredientes, usuarios) debe ser inferior a 500 milisegundos en condiciones normales de carga (hasta 50 usuarios concurrentes). | p95 < 500 ms |
| **NFR-CAKE-003** | **Protección de Datos**: El sistema debe cumplir con la Ley 1581 de 2012 (Protección de Datos Personales de Colombia). Los datos personales de los usuarios no deben exponerse en URLs, logs ni respuestas visibles a otros usuarios. | Cumplimiento legal |

---

## 6. Historias de Usuario y Criterios de Aceptación

### HU-01: Inicio y Cierre de Sesión

**Como** usuario autenticado, **quiero** iniciar y cerrar sesión en el sistema **para** acceder a las funcionalidades permitidas según mi rol.

#### Criterios de Aceptación

**AC-001.1** — Camino feliz: inicio de sesión exitoso
```gherkin
Given un usuario registrado con correo "usuario@caketrack.com" y contraseña "Password123" en estado activo
When el usuario ingresa el correo y contraseña correctos en el formulario de inicio de sesión
Then el sistema debe autenticar al usuario, crear una sesión activa y redirigir al usuario a la página principal según su rol
```

**AC-001.2** — Caso de error: credenciales incorrectas
```gherkin
Given un usuario que ingresa correo "usuario@caketrack.com" y contraseña "PasswordIncorrecto"
When el usuario envía el formulario de inicio de sesión
Then el sistema debe mostrar el mensaje "Credenciales inválidas" y mantener al usuario en la página de inicio de sesión
```

**AC-001.3** — Caso de error: usuario inactivo
```gherkin
Given un usuario registrado con correo "inactivo@caketrack.com" en estado inactivo (activo = false)
When el usuario ingresa credenciales válidas en el formulario de inicio de sesión
Then el sistema debe mostrar el mensaje "Su cuenta está inactiva. Contacte al administrador" y no debe crear una sesión
```

**AC-001.4** — Camino feliz: cierre de sesión
```gherkin
Given un usuario autenticado con sesión activa
When el usuario hace clic en el botón "Cerrar sesión"
Then el sistema debe destruir la sesión activa y redirigir al usuario a la página de inicio de sesión
```

---

### HU-02: Recuperación de Contraseña

**Como** usuario que olvidó su contraseña, **quiero** solicitar un enlace de recuperación **para** restablecer mi contraseña de forma segura.

#### Criterios de Aceptación

**AC-002.1** — Camino feliz: solicitud de recuperación
```gherkin
Given un usuario registrado con correo "usuario@caketrack.com" en estado activo
When el usuario ingresa su correo en el formulario de recuperación de contraseña
Then el sistema debe generar un token de un solo uso con vigencia de 30 minutos y mostrar el mensaje "Si el correo existe, recibirás instrucciones de recuperación" (respuesta genérica para no filtrar cuentas existentes)
```

**AC-002.2** — Caso de error: correo no registrado
```gherkin
Given un usuario que ingresa correo "noregistrado@caketrack.com" (no existe en el sistema)
When el usuario envía el formulario de recuperación de contraseña
Then el sistema debe mostrar el mensaje "Si el correo existe, recibirás instrucciones de recuperación" (misma respuesta genérica que para correos válidos)
```

**AC-002.3** — Caso de error: token expirado
```gherkin
Given un usuario que recibió un token de recuperación hace 31 minutos
When el usuario hace clic en el enlace de recuperación con el token expirado
Then el sistema debe mostrar el mensaje "El enlace de recuperación ha expirado o ya fue utilizado. Solicite uno nuevo" y no debe permitir el cambio de contraseña
```

**AC-002.4** — Caso de error: token ya utilizado
```gherkin
Given un usuario que ya utilizó su token de recuperación para cambiar la contraseña
When el usuario intenta utilizar nuevamente el mismo enlace de recuperación
Then el sistema debe mostrar el mensaje "El enlace de recuperación ha expirado o ya fue utilizado. Solicite uno nuevo" y no debe permitir el cambio de contraseña
```

---

### HU-03: Gestión de Usuarios

**Como** ADMIN, **quiero** crear usuarios, asignarles roles y activar/desactivar cuentas **para** controlar el acceso al sistema.

#### Criterios de Aceptación

**AC-003.1** — Camino feliz: creación de usuario con rol válido
```gherkin
Given un usuario ADMIN autenticado
When el ADMIN completa el formulario de creación de usuario con nombre "María López", correo "maria@caketrack.com", contraseña "Password123" y rol "CAJERO"
Then el sistema debe crear el usuario con estado activo por defecto, cifrar la contraseña con BCrypt y mostrar el mensaje "Usuario creado exitosamente"
```

**AC-003.2** — Caso de error: contraseña con menos de 8 caracteres
```gherkin
Given un usuario ADMIN autenticado
When el ADMIN intenta crear un usuario con contraseña "Pass1" (5 caracteres)
Then el sistema debe mostrar el mensaje "La contraseña debe tener mínimo 8 caracteres" y no debe crear el usuario
```

**AC-003.3** — Camino feliz: desactivar usuario
```gherkin
Given un usuario ADMIN autenticado y un usuario "CAJERO" con correo "cajero@caketrack.com" en estado activo
When el ADMIN cambia el estado del usuario a inactivo (activo = false)
Then el sistema debe actualizar el estado del usuario a inactivo y mostrar el mensaje "Usuario desactivado exitosamente"
```

**AC-003.4** — Camino feliz: activar usuario
```gherkin
Given un usuario ADMIN autenticado y un usuario "CAJERO" con correo "cajero@caketrack.com" en estado inactivo
When el ADMIN cambia el estado del usuario a activo (activo = true)
Then el sistema debe actualizar el estado del usuario a activo y mostrar el mensaje "Usuario activado exitosamente"
```

---

### HU-04: Control de Acceso por Rol

**Como** usuario autenticado, **quiero** ver únicamente las opciones de menú y acceder a las funcionalidades permitidas para mi rol **para** mantener la seguridad del sistema.

#### Criterios de Aceptación

**AC-004.1** — Camino feliz: menú filtrado para CLIENTE
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario inicia sesión y accede a la página principal
Then el sistema debe mostrar en el menú lateral y superior únicamente las opciones "Inicio" y "Catálogo de productos"
```

**AC-004.2** — Camino feliz: menú filtrado para ADMIN
```gherkin
Given un usuario autenticado con rol "ADMIN"
When el usuario inicia sesión y accede a la página principal
Then el sistema debe mostrar en el menú lateral y superior las opciones "Inicio", "Usuarios", "Ingredientes", "Productos" y "Catálogo"
```

**AC-004.3** — Caso de error: acceso no autorizado por URL
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario intenta acceder manualmente a la URL "/admin/usuarios" (ruta exclusiva para ADMIN)
Then el sistema debe responder con código HTTP 403 (Forbidden) y mostrar el mensaje "No tiene permisos para acceder a esta página"
```

---

### HU-05: Gestión de Ingredientes

**Como** PASTELERO o ADMIN, **quiero** registrar y actualizar ingredientes con unidad de medida y stock mínimo **para** controlar el inventario de la pastelería.

#### Criterios de Aceptación

**AC-005.1** — Camino feliz: registro de ingrediente
```gherkin
Given un usuario autenticado con rol "PASTELERO"
When el usuario completa el formulario de registro de ingrediente con nombre "Harina de trigo", unidad de medida "kg", cantidad actual "50" y stock mínimo "10"
Then el sistema debe crear el ingrediente en estado normal (cantidad actual > stock mínimo) y mostrar el mensaje "Ingrediente registrado exitosamente"
```

**AC-005.2** — Camino feliz: alerta de stock mínimo
```gherkin
Given un ingrediente "Harina de trigo" con cantidad actual "10" y stock mínimo "10" (cantidad actual <= stock mínimo)
When el usuario con rol "PASTELERO" consulta la lista de ingredientes
Then el sistema debe mostrar el ingrediente con indicador visual de alerta de reposición (color rojo o ícono de advertencia)
```

**AC-005.3** — Camino feliz: actualización de cantidad actual
```gherkin
Given un ingrediente "Harina de trigo" con cantidad actual "5" y stock mínimo "10" (en estado de alerta)
When el usuario con rol "PASTELERO" actualiza la cantidad actual a "20"
Then el sistema debe actualizar la cantidad actual y remover el indicador visual de alerta de reposición
```

---

### HU-06: Gestión de Catálogo de Productos

**Como** PASTELERO o ADMIN, **quiero** crear tortas y postres asociando ingredientes de su receta **para** administrar el catálogo de productos.

#### Criterios de Aceptación

**AC-006.1** — Camino feliz: creación de producto con ingredientes
```gherkin
Given un usuario autenticado con rol "PASTELERO"
When el usuario completa el formulario de creación de producto con nombre "Torta de Chocolate", tipo "TORTA", precio "45000" y asocia los ingredientes "Harina de trigo: 1 kg", "Azúcar: 0.5 kg", "Chocolate: 0.3 kg"
Then el sistema debe crear el producto con estado de disponibilidad "No disponible" (requiere marca manual) y mostrar el mensaje "Producto creado exitosamente"
```

**AC-006.2** — Caso de error: producto sin ingredientes
```gherkin
Given un usuario autenticado con rol "PASTELERO"
When el usuario intenta crear un producto sin asociar ningún ingrediente a la receta
Then el sistema debe mostrar el mensaje "El producto debe tener al menos un ingrediente asociado" y no debe crear el producto
```

**AC-006.3** — Camino feliz: marcar producto como disponible
```gherkin
Given un producto "Torta de Chocolate" con al menos un ingrediente asociado en su receta
When el usuario con rol "PASTELERO" cambia el estado de disponibilidad a "Disponible"
Then el sistema debe actualizar el estado del producto a "Disponible" y mostrarlo como disponible en el catálogo
```

---

### HU-07: Consulta de Catálogo de Productos

**Como** CLIENTE, CAJERO, PASTELERO o ADMIN, **quiero** consultar el catálogo de tortas y postres con precios y estado de disponibilidad **para** conocer los productos ofrecidos por la pastelería.

#### Criterios de Aceptación

**AC-007.1** — Camino feliz: consulta de catálogo
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario accede a la página de catálogo de productos
Then el sistema debe mostrar la lista de productos (tortas y postres) con nombre, tipo, precio y estado de disponibilidad ("Disponible" o "No disponible")
```

**AC-007.2** — Camino feliz: filtro por tipo de producto
```gherkin
Given un usuario autenticado con rol "CLIENTE" en la página de catálogo de productos
When el usuario selecciona el filtro "Tipo: TORTA"
Then el sistema debe mostrar únicamente los productos de tipo "TORTA" con su nombre, precio y estado de disponibilidad
```

**AC-007.3** — Caso de error: catálogo vacío
```gherkin
Given un usuario autenticado con rol "CLIENTE" y ningún producto registrado en el catálogo
When el usuario accede a la página de catálogo de productos
Then el sistema debe mostrar el mensaje "No hay productos disponibles en este momento"
```

---

## 7. Resumen de Cobertura

| Historia de Usuario | Criterios de Aceptación |
|---------------------|-------------------------|
| HU-01: Inicio y Cierre de Sesión | AC-001.1, AC-001.2, AC-001.3, AC-001.4 |
| HU-02: Recuperación de Contraseña | AC-002.1, AC-002.2, AC-002.3, AC-002.4 |
| HU-03: Gestión de Usuarios | AC-003.1, AC-003.2, AC-003.3, AC-003.4 |
| HU-04: Control de Acceso por Rol | AC-004.1, AC-004.2, AC-004.3 |
| HU-05: Gestión de Ingredientes | AC-005.1, AC-005.2, AC-005.3 |
| HU-06: Gestión de Catálogo | AC-006.1, AC-006.2, AC-006.3 |
| HU-07: Consulta de Catálogo | AC-007.1, AC-007.2, AC-007.3 |
| **Total** | **24 criterios de aceptación** |

---

## 8. Trazabilidad de Reglas de Negocio

| Regla de Negocio | Requisitos Asociados | Criterios de Aceptación |
|------------------|---------------------|-------------------------|
| BR-01: Contraseñas BCrypt mínimo 8 caracteres | REQ-CAKE-006, NFR-CAKE-001 | AC-003.1, AC-003.2 |
| BR-02: Usuario inactivo no puede iniciar sesión | REQ-CAKE-002 | AC-001.3 |
| BR-03: Token recuperación un solo uso, 30 minutos | REQ-CAKE-004, REQ-CAKE-005 | AC-002.1, AC-002.3, AC-002.4 |
| BR-04: Alerta visual stock mínimo | REQ-CAKE-010 | AC-005.2, AC-005.3 |
| BR-05: Producto disponible requiere ingredientes | REQ-CAKE-011 | AC-006.1, AC-006.2, AC-006.3 |

---

## 9. Glosario

| Término | Definición |
|---------|------------|
| **BCrypt** | Algoritmo de cifrado de contraseñas basado en Blowfish. |
| **Token** | Cadena de caracteres única generada para validación temporal. |
| **Stock mínimo** | Cantidad mínima de un ingrediente antes de activar alerta de reposición. |
| **Receta** | Conjunto de ingredientes y cantidades necesarias para producir un producto. |
| **Sesión activa** | Estado de autenticación del usuario mientras mantiene conexión con el sistema. |

---

## 10. Sprint 2 — v2.0: Pedidos Personalizados, Abono del 50 % y Cocina KDS

| Campo | Valor |
|-------|-------|
| **ID** | SPEC-CAKETRACK-001-S2 |
| **Versión** | 2.0 |
| **Estado** | Borrador - pendiente de aprobación (Puerta 1) |
| **Alcance** | Sprint 2 (HU-08 a HU-14) |
| **Relación** | Extiende la sección 1 a 9 (Sprint 1). Lo documentado en Sprint 1 no se modifica. |

### 10.1 Contexto del Sprint 2

Con el catálogo y la gestión de inventario operativos (Sprint 1), la pastelería necesita recibir encargos personalizados de tortas y postres, cobrar un abono mínimo antes de iniciar la producción, controlar el inventario al empezar la preparación y hacer seguimiento del pedido hasta la entrega en tienda.

### 10.2 Exclusiones y cambios respecto al Sprint 1

- Las exclusiones de la sección 1.3 (encargos personalizados y KDS) quedan **incluidas** en esta versión.
- Se mantiene excluido: gestión de domicilios o entregas (rol REPARTIDOR sin funcionalidad activa), pasarelas de pago y notificaciones por correo o SMS.
- **Extensión de menú**: `REQ-CAKE-008` y AC-004.1 se amplían en Sprint 2. El rol CLIENTE ve además la opción "Mis pedidos" (ver AC-013.1). El texto original de AC-004.1 no se modifica.
- **Supuesto de pago**: el abono se registra manualmente (referencia de pago capturada por el CAJERO). No hay integración con pasarelas.
- **Cancelación fuera de alcance**: ninguna historia de usuario de este sprint pide cancelar pedidos. El estado `CANCELADO` existe en el modelo, pero sin acción de interfaz ni prueba. La devolución de inventario se definirá en una historia futura.

### 10.3 Actores Sprint 2

| Rol | Responsabilidad en Sprint 2 |
|-----|----------------------------|
| **CLIENTE** | Crea pedidos de catálogo o personalizados y consulta el estado de sus pedidos. |
| **CAJERO** | Crea pedidos en mostrador, fija el total de los pedidos personalizados, registra y valida el abono (mínimo 50 %) y liquida el saldo en tienda. |
| **PASTELERO** | Consulta el tablero KDS, cambia estados de producción y dispara el descuento de inventario. |
| **ADMIN** | Acceso a caja y cocina para supervisión (según la matriz de `/specs/plan.md`). |

### 10.4 Reglas de Negocio Sprint 2

| ID | Regla |
|----|-------|
| **BR-06** | Todo pedido personalizado debe especificar sabor, relleno, porciones, dedicatoria (opcional) y fecha/hora de entrega con al menos 24 horas de anticipación respecto a la fecha de creación. |
| **BR-07** | Ningún pedido puede pasar a estado `EN_COLA` (cocina) si el monto abonado y validado por el CAJERO es inferior al 50 % del valor total del pedido. |
| **BR-08** | Cuando el PASTELERO cambia un pedido de `EN_COLA` a `EN_PREPARACION`, el sistema debe descontar de `stockActual` de cada `Ingrediente` la cantidad definida en `RecetaItem` multiplicada por la cantidad pedida. |
| **BR-09** | Si algún ingrediente de la receta no tiene `stockActual` suficiente para cubrir el pedido, el sistema debe impedir el inicio de preparación y mostrar qué ingrediente(s) hacen falta. |
| **BR-10** | Un pedido no puede marcarse como `ENTREGADO` en tienda si tiene saldo pendiente (`total - montoAbonado > 0`). |

### 10.5 Requisitos Funcionales Sprint 2 (Sintaxis EARS)

Los IDs `REQ-CAKE-011` y `REQ-CAKE-012` pertenecen al Sprint 1, por lo que el Sprint 2 empieza en `REQ-CAKE-013`.

#### 10.5.1 Pedidos (HU-08, HU-09)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-013** | Cuando el CLIENTE envía un pedido personalizado, el sistema debe registrarlo con sabor, relleno, porciones, dedicatoria opcional y fecha/hora de entrega con al menos 24 horas de anticipación. | Event-driven | BR-06 |
| **REQ-CAKE-014** | Cuando el CLIENTE selecciona productos disponibles del catálogo con sus cantidades, el sistema debe crear el pedido con un detalle por producto que registre precio unitario y subtotal. | Event-driven | — |
| **REQ-CAKE-015** | El sistema debe calcular automáticamente el total del pedido como la suma de los subtotales de sus detalles y registrar el monto abonado y la referencia de pago. | Ubiquitous | — |

#### 10.5.2 Abono y Validación (HU-10)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-016** | Mientras el monto abonado validado por el CAJERO sea inferior al 50 % del total, el sistema debe mantener el pedido en estado `PENDIENTE_ABONO` y no permitir su paso a `EN_COLA`. | State-driven | BR-07 |

#### 10.5.3 Cocina KDS e Inventario (HU-11, HU-12)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-017** | El sistema debe mostrar al PASTELERO un tablero KDS con los pedidos en `EN_COLA`, `EN_PREPARACION`, `HORNEANDO` y `LISTO_PARA_ENTREGA`, ordenados por fecha de entrega ascendente (los más urgentes primero). | Ubiquitous | — |
| **REQ-CAKE-018** | Cuando el PASTELERO cambia un pedido de `EN_COLA` a `EN_PREPARACION`, el sistema debe descontar de cada ingrediente de la receta la cantidad requerida multiplicada por la cantidad pedida. | Event-driven | BR-08 |
| **REQ-CAKE-019** | Si el stock de algún ingrediente es insuficiente para un pedido, el sistema debe impedir el cambio a `EN_PREPARACION`, no descontar inventario y mostrar la lista de ingredientes faltantes con la cantidad que falta. | State-driven | BR-09 |

#### 10.5.4 Seguimiento y Liquidación (HU-13, HU-14)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-020** | El sistema debe mostrar al CLIENTE, en "Mis pedidos", el estado actual, la fecha de entrega y el saldo pendiente de cada uno de sus pedidos, y solo los pedidos propios. | Ubiquitous | NFR-CAKE-003 |
| **REQ-CAKE-021** | Cuando el CAJERO registra el pago del saldo restante de un pedido, el sistema debe actualizar el monto abonado y, si el saldo queda en cero, permitir marcar el pedido como `ENTREGADO`; si el saldo es mayor a cero, debe rechazar ese cambio de estado. | Event-driven | BR-10 |

### 10.6 Historias de Usuario y Criterios de Aceptación Sprint 2

Formato Given/When/Then. Los criterios de error se identifican con sufijo de error.

#### HU-08: Pedido de Catálogo o Personalizado

**Como** CLIENTE, **quiero** pedir productos del catálogo o encargar una torta personalizada **para** recibir el producto en la fecha que necesito.

**AC-008.1** — Camino feliz: pedido personalizado válido
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario envía un pedido personalizado con sabor "Vainilla", relleno "Crema de maracuyá", 12 porciones, dedicatoria "Feliz cumpleaños Ana" y fecha de entrega con 48 horas de anticipación
Then el sistema debe crear el pedido en estado "PENDIENTE_ABONO" con código "CT-2026-XXXX" y mostrar el mensaje "Pedido registrado exitosamente"
```

**AC-008.2** — Caso de error: fecha de entrega con menos de 24 horas
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario envía un pedido personalizado con fecha de entrega con 10 horas de anticipación
Then el sistema debe mostrar el mensaje "La entrega debe programarse con al menos 24 horas de anticipación" y no debe crear el pedido
```

**AC-008.3** — Camino feliz: pedido de catálogo con cantidades
```gherkin
Given un usuario autenticado con rol "CLIENTE" y el producto "Torta de Chocolate" marcado como "Disponible" a precio 45000
When el usuario solicita 2 unidades de ese producto
Then el sistema debe crear el pedido con un detalle de cantidad 2, precio unitario 45000 y subtotal 90000
```

**AC-008.4** — Camino feliz: total fijado por el CAJERO en pedido personalizado
```gherkin
Given un pedido personalizado sin productos de catálogo en estado "PENDIENTE_ABONO" y un usuario autenticado con rol "CAJERO"
When el CAJERO registra el total del pedido en 150000
Then el sistema debe guardar total 150000 y permitir continuar con el registro del abono
```

**AC-008.5** — Caso de error: total no válido
```gherkin
Given un pedido personalizado sin productos de catálogo en estado "PENDIENTE_ABONO" y un usuario autenticado con rol "CAJERO"
When el CAJERO registra el total del pedido en 0
Then el sistema debe mostrar el mensaje "El total del pedido debe ser mayor que cero" y no debe modificar el pedido
```

#### HU-09: Cálculo Automático y Registro de Abono

**Como** CAJERO, **quiero** que el total se calcule solo y registrar el abono recibido **para** controlar lo que ha pagado el cliente.

**AC-009.1** — Camino feliz: cálculo de total
```gherkin
Given un pedido con detalles "Torta de Chocolate" (cantidad 1, subtotal 45000) y "Postre de Fresa" (cantidad 2, subtotal 30000)
When el sistema guarda el pedido
Then el total del pedido debe ser 75000
```

**AC-009.2** — Camino feliz: registro de abono con referencia
```gherkin
Given un pedido con total 75000 en estado "PENDIENTE_ABONO" y un usuario autenticado con rol "CAJERO"
When el CAJERO registra un abono de 40000 con referencia de pago "NEQUI-8821"
Then el sistema debe guardar montoAbonado 40000 y referenciaPago "NEQUI-8821" con el pedido en estado "PENDIENTE_ABONO" hasta su validación
```

#### HU-10: Validación de Abono Mínimo por CAJERO

**Como** CAJERO, **quiero** validar que el abono sea al menos el 50 % **para** que cocina solo reciba pedidos con compromiso de pago.

**AC-010.1** — Camino feliz: abono validado igual o superior al 50 %
```gherkin
Given un pedido con total 75000 y montoAbonado 37500 registrado por el CAJERO
When el CAJERO valida el abono
Then el sistema debe marcar abonoValidado como verdadero y cambiar el pedido a estado "EN_COLA"
```

**AC-010.2** — Caso de error: abono inferior al 50 %
```gherkin
Given un pedido con total 75000 y montoAbonado 30000 registrado por el CAJERO
When el CAJERO intenta validar el abono
Then el sistema debe mostrar el mensaje "El abono mínimo es el 50 % del total (37500)" y el pedido debe permanecer en estado "PENDIENTE_ABONO"
```

**AC-010.3** — Caso límite: abono exactamente igual al 50 %
```gherkin
Given un pedido con total 75000 y montoAbonado 37500
When el CAJERO valida el abono
Then el sistema debe aceptar la validación y cambiar el pedido a estado "EN_COLA"
```

#### HU-11: Panel KDS del PASTELERO

**Como** PASTELERO, **quiero** ver los pedidos en cola ordenados por urgencia **para** producir primero lo que vence antes.

**AC-011.1** — Camino feliz: orden por fecha de entrega
```gherkin
Given tres pedidos en estado "EN_COLA" con fechas de entrega 2026-11-30, 2026-11-27 y 2026-12-05
When el PASTELERO abre el tablero de cocina
Then el sistema debe listar los pedidos en el orden 2026-11-27, 2026-11-30, 2026-12-05
```

#### HU-12: Cambio de Estado en Cocina y Descuento de Inventario

**Como** PASTELERO, **quiero** cambiar el estado del pedido y que el inventario se descuente solo **para** mantener el stock real.

**AC-012.1** — Camino feliz: descuento exacto al iniciar preparación
```gherkin
Given un pedido en "EN_COLA" con 2 unidades de "Torta de Chocolate", cuya receta requiere "Harina de trigo" 1 kg por unidad, y un ingrediente "Harina de trigo" con cantidadActual 10 kg
When el PASTELERO cambia el pedido a "EN_PREPARACION"
Then el sistema debe actualizar cantidadActual de "Harina de trigo" a 8 kg y el pedido debe quedar en "EN_PREPARACION"
```

**AC-012.2** — Caso de error: stock insuficiente
```gherkin
Given un pedido en "EN_COLA" con 2 unidades de "Torta de Chocolate", cuya receta requiere "Chocolate" 0.3 kg por unidad, y un ingrediente "Chocolate" con cantidadActual 0.5 kg
When el PASTELERO intenta cambiar el pedido a "EN_PREPARACION"
Then el sistema debe mostrar el mensaje "Stock insuficiente: Chocolate (faltan 0.1 kg)", no debe descontar ningún ingrediente y el pedido debe permanecer en "EN_COLA"
```

#### HU-13: Seguimiento de Estado para el CLIENTE

**Como** CLIENTE, **quiero** ver el estado de mis pedidos **para** saber cuándo estará listo.

**AC-013.1** — Camino feliz: consulta de mis pedidos
```gherkin
Given un CLIENTE autenticado con un pedido en "HORNEANDO" y otro pedido de otro cliente
When el CLIENTE abre "Mis pedidos"
Then el sistema debe mostrar solo su pedido con estado "HORNEANDO", fecha de entrega y saldo pendiente
```

#### HU-14: Liquidación de Saldo en Caja

**Como** CAJERO, **quiero** liquidar el saldo restante y entregar el pedido **para** cerrar la venta en tienda.

**AC-014.1** — Camino feliz: liquidación y entrega
```gherkin
Given un pedido en "LISTO_PARA_ENTREGA" con total 75000 y montoAbonado 37500
When el CAJERO registra un pago de 37500 y marca el pedido como "ENTREGADO"
Then el sistema debe actualizar montoAbonado a 75000, registrar el pedido como "ENTREGADO" y mostrar el mensaje "Pedido entregado exitosamente"
```

**AC-014.2** — Caso de error: entrega con saldo pendiente
```gherkin
Given un pedido en "LISTO_PARA_ENTREGA" con total 75000 y montoAbonado 37500
When el CAJERO intenta marcar el pedido como "ENTREGADO" sin registrar el saldo restante
Then el sistema debe mostrar el mensaje "El pedido tiene saldo pendiente de 37500" y el pedido debe permanecer en "LISTO_PARA_ENTREGA"
```

### 10.7 Resumen de Cobertura Sprint 2

| Historia de Usuario | Criterios de Aceptación | Requisitos | Reglas |
|---------------------|-------------------------|------------|--------|
| HU-08: Pedido catálogo/personalizado | AC-008.1, AC-008.2, AC-008.3, AC-008.4, AC-008.5 | REQ-CAKE-013, REQ-CAKE-014 | BR-06 |
| HU-09: Cálculo y registro de abono | AC-009.1, AC-009.2 | REQ-CAKE-015 | — |
| HU-10: Validación de abono por CAJERO | AC-010.1, AC-010.2, AC-010.3 | REQ-CAKE-016 | BR-07 |
| HU-11: Panel KDS del PASTELERO | AC-011.1 | REQ-CAKE-017 | — |
| HU-12: Cambio de estado y descuento | AC-012.1, AC-012.2 | REQ-CAKE-018, REQ-CAKE-019 | BR-08, BR-09 |
| HU-13: Seguimiento para CLIENTE | AC-013.1 | REQ-CAKE-020 | — |
| HU-14: Liquidación de saldo en caja | AC-014.1, AC-014.2 | REQ-CAKE-021 | BR-10 |
| **Total Sprint 2** | **16 criterios de aceptación** | **9 requisitos** | **5 reglas** |

### 10.8 Trazabilidad de Reglas de Negocio Sprint 2

| Regla de Negocio | Requisitos Asociados | Criterios de Aceptación |
|------------------|---------------------|-------------------------|
| BR-06: Personalizado con 24 h de anticipación | REQ-CAKE-013 | AC-008.1, AC-008.2 |
| BR-07: Abono validado >= 50 % para EN_COLA | REQ-CAKE-016 | AC-010.1, AC-010.2, AC-010.3 |
| BR-08: Descuento de inventario al iniciar preparación | REQ-CAKE-018 | AC-012.1 |
| BR-09: Bloqueo por stock insuficiente | REQ-CAKE-019 | AC-012.2 |
| BR-10: Sin ENTREGADO con saldo pendiente | REQ-CAKE-021 | AC-014.1, AC-014.2 |

### 10.9 Supuestos y Decisiones

- **Supuesto**: el precio unitario se copia del producto al crear el pedido. Cambios posteriores de precio no alteran pedidos existentes.
- **Supuesto**: la regla de 24 horas (BR-06) aplica solo a pedidos personalizados. Los pedidos de catálogo no la requieren.
- **Supuesto**: el saldo se calcula como `total - montoAbonado`. El abono mínimo (50 %) se evalúa sobre el monto validado por el CAJERO.
- **Decisión tomada**: el CAJERO puede crear pedidos en mostrador además del CLIENTE.
- **Decisión tomada**: el total de un pedido personalizado sin productos lo fija el CAJERO. Debe ser mayor que cero (AC-008.4, AC-008.5).
- **Decisión tomada**: el código de pedido es `CT-AAAA-NNNN`, donde `NNNN` es el `id` del pedido con cuatro dígitos (por ejemplo, `CT-2026-0042`). No reinicia cada año y se asigna tras insertar el registro.
- **Decisión tomada**: la cancelación queda fuera del Sprint 2 (ver 10.2).

---

## 11. Sprint 3 — v3.0: Domicilios, Repartidores y Cierre Operativo

| Campo | Valor |
|-------|-------|
| **ID** | SPEC-CAKETRACK-001-S3 |
| **Versión** | 3.0 |
| **Estado** | Borrador - pendiente de aprobación (Puerta 1) |
| **Alcance** | Sprint 3 (HU-15 a HU-18) |
| **Relación** | Extiende las secciones 1 a 10. Lo documentado en los Sprints 1 y 2 no se modifica. |

### 11.1 Contexto del Sprint 3

Los pedidos ya se pueden preparar y entregar en tienda (Sprint 2), pero la pastelería no tiene forma de despachar a domicilio ni de cobrar el saldo pendiente cuando el cliente paga al recibir. Este sprint agrega el despacho a domicilio, el cobro contraentrega y las métricas consolidadas del negocio.

### 11.2 Exclusiones y cambios respecto a sprints anteriores

- La gestión de domicilios y repartidores, excluida en la sección 1.3 (Sprint 1), queda **incluida** en esta versión.
- Se mantienen excluidos: pasarela de pago en línea, ruteo o GPS, asignación automática de repartidor, y notificaciones por correo o SMS al cliente.
- **Flujo en tienda sin cambios**: los pedidos con `esDomicilio = false` siguen el flujo de Sprint 2 (`LISTO_PARA_ENTREGA` → `ENTREGADO` por el CAJERO, BR-10).
- **Extensión de menú**: `REQ-CAKE-008` se amplía para que REPARTIDOR vea la opción "Domicilios". AC-004.1 no se modifica.
- **Asignación manual**: el repartidor toma el pedido de la cola; no hay asignación automática.

### 11.3 Actores Sprint 3

| Rol | Responsabilidad en Sprint 3 |
|-----|----------------------------|
| **REPARTIDOR** | Consulta la cola de domicilios listos, toma pedidos, inicia la ruta, cobra el saldo contraentrega y confirma la entrega. Consulta su historial. |
| **CAJERO** | Mantiene la entrega en tienda. No puede entregar pedidos a domicilio. |
| **ADMIN** | Supervisa el panel de domicilios en modo lectura y consulta las métricas consolidadas. No toma pedidos ni confirma entregas. |
| **CLIENTE** | Indica modalidad (domicilio o recoger en tienda), dirección y teléfono al crear el pedido. |

### 11.4 Reglas de Negocio Sprint 3

| ID | Regla |
|----|-------|
| **BR-11** | Solo los pedidos con `esDomicilio = true` y en estado `LISTO_PARA_ENTREGA` pueden ser tomados por un REPARTIDOR para pasar a `EN_CAMINO`. Un pedido solo puede tener un repartidor asignado. |
| **BR-12** | Todo pedido a domicilio debe registrar obligatoriamente una `direccionEntrega` y un `telefonoContacto` válidos al momento de crearse. Se considera dirección válida la de al menos 10 caracteres, y teléfono válido el de 7 a 15 dígitos, con prefijo `+` opcional. |
| **BR-13** | Al confirmar la entrega a domicilio (`ENTREGADO`), si existía saldo pendiente (`total - montoAbonado > 0`), el REPARTIDOR debe registrar el recaudo contraentrega por un monto igual al saldo, para dejarlo en `$0`, antes de cerrar el pedido. No se admiten recaudos parciales. |

BR-13 es la forma en que se cumple BR-10 cuando el pedido es a domicilio: el saldo debe estar en cero antes de pasar a `ENTREGADO`.

### 11.5 Requisitos Funcionales Sprint 3 (Sintaxis EARS)

Los IDs `REQ-CAKE-019` a `REQ-CAKE-021` pertenecen al Sprint 2, por lo que el Sprint 3 empieza en `REQ-CAKE-022`.

#### 11.5.1 Cola de despacho (HU-15)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-022** | El sistema debe mostrar al REPARTIDOR la cola de pedidos a domicilio en estado `LISTO_PARA_ENTREGA` y sin repartidor asignado, ordenados por fecha de entrega ascendente. | Ubiquitous | BR-11 |

#### 11.5.2 Toma de pedido e inicio de ruta (HU-16)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-023** | Cuando el REPARTIDOR toma un pedido de la cola, el sistema debe asignarlo a ese repartidor, registrar la fecha de despacho y cambiar el estado a `EN_CAMINO`. | Event-driven | BR-11 |

#### 11.5.3 Creación con datos de entrega (extiende HU-08)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-024** | Mientras la modalidad del pedido sea entrega a domicilio, el sistema debe exigir una dirección de entrega y un teléfono de contacto válidos antes de crear el pedido. | State-driven | BR-12 |

#### 11.5.4 Confirmación de entrega y cobro contraentrega (HU-17)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-025** | Cuando el REPARTIDOR confirma la entrega de un pedido a domicilio, el sistema debe registrar la fecha real de entrega y cambiar el estado a `ENTREGADO`, solo si el saldo pendiente es cero o si se registró el recaudo contraentrega igual al saldo. | Event-driven | BR-13, BR-10 |

#### 11.5.5 Historial y métricas (HU-18)

| ID | Requisito | Tipo EARS | Regla |
|----|-----------|-----------|-------|
| **REQ-CAKE-026** | El sistema debe mostrar al ADMIN las métricas consolidadas del día (pedidos entregados, domicilios completados, recaudo contraentrega y tiempo promedio de despacho a entrega), y al REPARTIDOR el historial de sus propias entregas. | Ubiquitous | — |

### 11.6 Historias de Usuario y Criterios de Aceptación Sprint 3

Formato Given/When/Then. Los criterios de error se identifican con sufijo de error.

#### Extensión de HU-08: validación de datos de domicilio

**AC-008.6** — Caso de error: dirección vacía en pedido a domicilio
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario envía un pedido con modalidad "Entrega a domicilio", dirección "Calle 1" y teléfono "3001234567"
Then el sistema debe mostrar el mensaje "La dirección de entrega debe tener al menos 10 caracteres" y no debe crear el pedido
```

**AC-008.7** — Caso de error: teléfono no válido en pedido a domicilio
```gherkin
Given un usuario autenticado con rol "CLIENTE"
When el usuario envía un pedido con modalidad "Entrega a domicilio", dirección "Carrera 15 # 80-20" y teléfono "123"
Then el sistema debe mostrar el mensaje "El teléfono de contacto no es válido" y no debe crear el pedido
```

#### HU-15: Cola de pedidos listos para despacho

**Como** REPARTIDOR, **quiero** ver los pedidos a domicilio listos para salir **para** tomar el que debo entregar primero.

**AC-015.1** — Camino feliz: cola ordenada por urgencia
```gherkin
Given dos pedidos a domicilio en "LISTO_PARA_ENTREGA" sin repartidor, con fechas de entrega 16:00 y 12:00, y un pedido "Recoger en tienda" en "LISTO_PARA_ENTREGA"
When el REPARTIDOR abre el panel de domicilios
Then el sistema debe listar solo los dos pedidos a domicilio, con el de las 12:00 primero
```

**AC-015.2** — Caso de error: pedido ya tomado por otro repartidor
```gherkin
Given un pedido a domicilio en "EN_CAMINO" asignado a otro REPARTIDOR
When el REPARTIDOR abre el panel de domicilios
Then el sistema no debe listar ese pedido en la cola
```

#### HU-16: Toma de pedido e inicio de ruta

**Como** REPARTIDOR, **quiero** tomar un pedido de la cola **para** iniciar la ruta de entrega.

**AC-016.1** — Camino feliz: toma de pedido
```gherkin
Given un pedido a domicilio en "LISTO_PARA_ENTREGA" sin repartidor asignado
When el REPARTIDOR "repartidor@caketrack.com" pulsa "Tomar pedido"
Then el sistema debe asignarle el pedido, registrar la fecha de despacho y cambiar el estado a "EN_CAMINO"
```

**AC-016.2** — Caso de error: pedido que no es a domicilio
```gherkin
Given un pedido "Recoger en tienda" en "LISTO_PARA_ENTREGA"
When el REPARTIDOR intenta tomarlo
Then el sistema debe mostrar el mensaje "Solo los pedidos a domicilio listos pueden despacharse" y el pedido debe permanecer en "LISTO_PARA_ENTREGA"
```

**AC-016.3** — Caso de error: pedido ya tomado
```gherkin
Given un pedido a domicilio en "EN_CAMINO" asignado a otro REPARTIDOR
When el REPARTIDOR intenta tomarlo
Then el sistema debe mostrar el mensaje "Este pedido ya fue tomado por otro repartidor" y no debe reasignarlo
```

#### HU-17: Confirmación de entrega y cobro contraentrega

**Como** REPARTIDOR, **quiero** confirmar la entrega y cobrar el saldo si corresponde **para** cerrar el pedido sin pendientes.

**AC-017.1** — Camino feliz: entrega sin saldo pendiente
```gherkin
Given un pedido a domicilio en "EN_CAMINO" con total 75000 y montoAbonado 75000, asignado al REPARTIDOR
When el REPARTIDOR confirma la entrega
Then el sistema debe cambiar el pedido a "ENTREGADO" y registrar la fecha real de entrega
```

**AC-017.2** — Camino feliz: entrega con cobro contraentrega
```gherkin
Given un pedido a domicilio en "EN_CAMINO" con total 75000 y montoAbonado 37500, asignado al REPARTIDOR
When el REPARTIDOR registra un recaudo de 37500 y confirma la entrega
Then el sistema debe dejar el saldo en 0, cambiar el pedido a "ENTREGADO" y registrar la fecha real de entrega
```

**AC-017.3** — Caso de error: entrega con saldo y sin recaudo
```gherkin
Given un pedido a domicilio en "EN_CAMINO" con total 75000 y montoAbonado 37500, asignado al REPARTIDOR
When el REPARTIDOR confirma la entrega sin registrar recaudo
Then el sistema debe mostrar el mensaje "Debe registrar el recaudo de 37500 antes de confirmar la entrega" y el pedido debe permanecer en "EN_CAMINO"
```

**AC-017.4** — Caso de error: recaudo distinto del saldo
```gherkin
Given un pedido a domicilio en "EN_CAMINO" con total 75000 y montoAbonado 37500, asignado al REPARTIDOR
When el REPARTIDOR registra un recaudo de 30000 y confirma la entrega
Then el sistema debe mostrar el mensaje "El recaudo debe ser igual al saldo pendiente de 37500" y el pedido debe permanecer en "EN_CAMINO"
```

#### HU-18: Historial de entregas y métricas consolidadas

**Como** ADMIN, **quiero** ver las métricas del día **para** conocer el desempeño de la pastelería. **Como** REPARTIDOR, **quiero** ver mi historial **para** revisar mis entregas.

**AC-018.1** — Camino feliz: métricas del día para ADMIN
```gherkin
Given un ADMIN autenticado y, en el día actual, tres pedidos entregados, dos de ellos a domicilio, con recaudo contraentrega total de 37500
When el ADMIN abre el panel de inicio
Then el sistema debe mostrar 3 pedidos entregados, 2 domicilios completados y un recaudo contraentrega de 37500
```

**AC-018.2** — Camino feliz: historial propio del REPARTIDOR
```gherkin
Given un REPARTIDOR con dos entregas confirmadas y una entrega de otro repartidor
When el REPARTIDOR abre su historial de entregas
Then el sistema debe mostrar solo sus dos entregas, con fecha de entrega y recaudo
```

### 11.7 Resumen de Cobertura Sprint 3

| Historia de Usuario | Criterios de Aceptación | Requisitos | Reglas |
|---------------------|-------------------------|------------|--------|
| Extensión HU-08: datos de domicilio | AC-008.6, AC-008.7 | REQ-CAKE-024 | BR-12 |
| HU-15: Cola de despacho | AC-015.1, AC-015.2 | REQ-CAKE-022 | BR-11 |
| HU-16: Toma de pedido e inicio de ruta | AC-016.1, AC-016.2, AC-016.3 | REQ-CAKE-023 | BR-11 |
| HU-17: Confirmación y cobro contraentrega | AC-017.1, AC-017.2, AC-017.3, AC-017.4 | REQ-CAKE-025 | BR-13, BR-10 |
| HU-18: Historial y métricas | AC-018.1, AC-018.2 | REQ-CAKE-026 | — |
| **Total Sprint 3** | **13 criterios de aceptación** | **5 requisitos** | **3 reglas** |

### 11.8 Trazabilidad de Reglas de Negocio Sprint 3

| Regla de Negocio | Requisitos Asociados | Criterios de Aceptación |
|------------------|---------------------|-------------------------|
| BR-11: Solo domicilios listos pasan a EN_CAMINO, un repartidor por pedido | REQ-CAKE-022, REQ-CAKE-023 | AC-015.1, AC-015.2, AC-016.1, AC-016.2, AC-016.3 |
| BR-12: Dirección y teléfono obligatorios en domicilio | REQ-CAKE-024 | AC-008.6, AC-008.7 |
| BR-13: Recaudo contraentrega igual al saldo antes de ENTREGADO | REQ-CAKE-025 | AC-017.2, AC-017.3, AC-017.4 |

### 11.9 Supuestos y Decisiones

- **Supuesto**: el recaudo contraentrega debe ser exactamente el saldo pendiente. Los pagos parciales al momento de la entrega no se admiten en esta versión.
- **Supuesto**: BR-10 sigue vigente para pedidos en tienda. Para pedidos a domicilio, el CAJERO no puede marcarlos como `ENTREGADO`; ese cierre lo hace el REPARTIDOR (BR-13).
- **Supuesto**: las métricas "del día" se calculan con la fecha local de la pastelería (zona horaria America/Bogota).
- **Supuesto**: el tiempo promedio de despacho a entrega se calcula solo sobre pedidos con fecha de despacho y fecha real de entrega registradas.
- **Supuesto**: un REPARTIDOR puede tener varios pedidos en `EN_CAMINO` al mismo tiempo.
- **Limitación conocida (AC-018.1)**: el recaudo contraentrega exacto no se guarda por separado. El campo `montoAbonado` acumula todos los pagos y el recaudo queda registrado solo como referencia `CONTRAENTREGA`. Por eso el panel del ADMIN muestra ventas del día, domicilios completados y tiempo promedio, pero no un total de recaudo contraentrega. Para mostrarlo habría que agregar un campo `montoContraentrega`, que queda fuera de este sprint.
- **Decisión tomada**: el ADMIN solo supervisa el panel de domicilios. No puede tomar pedidos ni confirmar entregas. Motivo: BR-13 hace que el repartidor reciba dinero en la entrega, y esa función debe estar separada de la supervisión. La tabla de actores (11.3) ya definía al ADMIN como supervisor; esta decisión lo deja explícito en las acciones permitidas.

---

**Fin del documento — SPEC-CAKETRACK-001 v1.0 (Sprint 1) / SPEC-CAKETRACK-001-S2 v2.0 (Sprint 2) / SPEC-CAKETRACK-001-S3 v3.0 (Sprint 3)**
