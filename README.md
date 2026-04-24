# API REST - Sistema de Gestión para Centro de Lavado de Vehículos

API REST para la gestión de un centro de lavado de vehículos, desarrollada con Java 21, Spring Boot 3 y Maven.

## Cómo ejecutar el proyecto

**Requisitos previos:** Java 21, Maven 3.9+

```bash
# Clonar el repositorio y entrar a la carpeta
cd LavadoVehiculos

# Ejecutar en modo desarrollo con H2 (perfil por defecto)
mvn spring-boot:run

# Ejecutar con PostgreSQL (perfil de producción)
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Compilar sin ejecutar pruebas
mvn clean package -DskipTests

# Ejecutar todas las pruebas
mvn test
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Consola H2 (desarrollo): http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:carwashdb` | Usuario: `sa` | Contraseña: *(vacía)*

### Configuración PostgreSQL (perfil prod)

Se deben definir las siguientes variables de entorno antes de ejecutar:

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_HOST` | localhost | Host de la base de datos |
| `DB_PORT` | 5432 | Puerto de la base de datos |
| `DB_NAME` | carwashdb | Nombre de la base de datos |
| `DB_USER` | carwash | Usuario |
| `DB_PASSWORD` | carwash | Contraseña |

---

## Endpoints de la API

### Clientes `/api/v1/clients`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Crear cliente |
| GET | `/` | Listar clientes activos (paginado) |
| GET | `/{id}` | Obtener cliente con sus vehículos |
| PUT | `/{id}` | Actualizar cliente |
| DELETE | `/{id}` | Eliminación lógica del cliente |

### Vehículos `/api/v1/vehicles`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Registrar vehículo |
| GET | `/` | Listar todos los vehículos |
| GET | `/{id}` | Obtener vehículo por ID |
| GET | `/client/{clientId}` | Vehículos de un cliente |

### Catálogo de servicios `/api/v1/services`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Crear servicio |
| GET | `/` | Listar servicios activos |
| PUT | `/{id}` | Actualizar servicio |
| PATCH | `/{id}/toggle` | Activar o desactivar servicio |

### Órdenes `/api/v1/orders`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/` | Crear orden |
| GET | `/` | Listar órdenes (`?status=&vehicleId=`) |
| GET | `/{id}` | Detalle completo de la orden |
| PATCH | `/{id}/status` | Avanzar estado de la orden |
| POST | `/{id}/items` | Agregar ítem a la orden |
| DELETE | `/{id}/items/{itemId}` | Eliminar ítem de la orden |
| POST | `/{id}/cancel` | Cancelar orden |

### Pagos `/api/v1/payments`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/order/{orderId}` | Registrar pago |
| GET | `/order/{orderId}` | Listar pagos de una orden |

---

## Decisiones de diseño

### Por qué `OrderItem` guarda `unitPrice` en lugar de leerlo del catálogo

`ServiceCatalog.basePrice` refleja el precio actual del servicio. Al crear una orden, el ítem guarda el precio vigente en ese momento como `unitPrice`. Esto funciona como una **instantánea del precio**: si el catálogo se actualiza después, las órdenes anteriores conservan el valor correcto. Sin esto, recalcular el total de una orden antigua con precios nuevos daría resultados incorrectos.

### Por qué las transiciones de estado se validan en la capa de servicio

El flujo válido es `REGISTRADA → EN_PROCESO → FINALIZADA → ENTREGADA`, con `CANCELADA` disponible desde `REGISTRADA` o `EN_PROCESO`. Esta es una **regla de negocio**, no una restricción de base de datos. Ponerla en el servicio permite:

1. Probarla con pruebas de lógica de negocio reales.
2. Devolver mensajes de error claros (`InvalidStatusTransitionException` → HTTP 422).
3. Modificarla fácilmente si el negocio agrega nuevos estados, sin tocar el esquema de la base de datos.

### Preparado para crecer — patrón Strategy en el cálculo de precios

`OrderItem.discount` ya permite descuentos por ítem. El siguiente paso natural es definir una interfaz `PricingStrategy`:

```java
interface PricingStrategy {
    BigDecimal apply(BigDecimal basePrice, int quantity);
}
```

`ServiceOrder.getTotal()` actualmente suma los subtotales de los ítems. Inyectar estrategias ahí (descuentos por porcentaje, precios por paquete, recargos por fidelidad) no requiere cambios estructurales, solo nuevas implementaciones y configurarlas al momento de crear la orden.

### Por qué se usa eliminación lógica en `Client` en lugar de borrado físico

Eliminar un cliente de la base de datos arrastraría (o rompería por restricciones FK) sus `Vehicle`s, y transitivamente todas sus `ServiceOrder`s, `OrderItem`s y `Payment`s, destruyendo el historial financiero. Con `active = false` se conservan todos los datos históricos para reportes, mientras el cliente deja de aparecer en las consultas activas.

---

## Datos de prueba (`data.sql`)

Se cargan automáticamente al iniciar con H2:

- **3 clientes** — Carlos Ramírez, María González, Luis Pérez
- **6 vehículos** — 2 autos (cliente 1), 1 moto + 1 camión (cliente 2), 1 camioneta + 1 auto (cliente 3)
- **5 servicios en catálogo** — Lavado básico, Lavado completo, Limpieza interior, Desengrase de motor, Pulido premium
- **2 órdenes** — Orden 1 (FINALIZADA, 2 ítems, 2 pagos por 110 000 COP en total); Orden 2 (REGISTRADA, 1 ítem)
