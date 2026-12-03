# Sistema de Pedidos para un Restaurante con Delivery

Trabajo final del curso **Diseño de Patrones** (UTP, sección 20106, ciclo VI).
Autor: Alen Keneddy Aguilar Jara (U25311414). Docente: Valdivia Eguiluz, Jeymi Melanie.

Son ejemplos pequeños de Programación Orientada a Objetos en **Java 17**. Muestran cómo se
reconocen problemas habituales de diseño y cómo se resuelven con **patrones GoF**, **principios SOLID**
y **patrones GRASP**. Es una aplicación de consola, sin base de datos ni frameworks.

## Requisitos

- JDK 17 o superior (`java -version`)
- No hace falta instalar Maven: el proyecto trae **Maven Wrapper** (`mvnw` / `mvnw.cmd`), que lo descarga la primera vez.

## Compilar, probar y ejecutar

```bash
# Windows (PowerShell / CMD)
mvnw.cmd test          # compila y ejecuta las 35 pruebas JUnit 5
mvnw.cmd -q exec:java  # ejecuta la demo narrada por consola

# Linux / macOS / Git Bash
./mvnw test
./mvnw -q exec:java

# Alternativa sin el plugin exec
mvnw.cmd -q package -DskipTests
java -jar target/pedidos-restaurante-1.0.0.jar
```

> Si en la consola de Windows aparecen caracteres raros en las tildes, ejecute `chcp 65001` antes de la demo.

## Problema → Patrón → Clases

| # | Problema habitual | Patrón | Clases principales (paquete `pe.utp.pedidos`) |
|---|---|---|---|
| 1 | Crear distintos tipos de productos sin `if/else` ni `new` por todos lados | **Factory Method** (creacional) | `creacional.ProductoFactory`, `HamburguesaFactory`, `PizzaFactory`, `BebidaFactory` |
| 1b | Un único generador de ids y una única configuración global, seguros entre hilos | **Singleton** (creacional) | `creacional.GeneradorIdPedido` (holder idiom), `creacional.ConfiguracionRestaurante` (enum) |
| 1c | Pedidos con muchos datos opcionales (delivery, referencia, notas) | **Builder** (creacional) | `creacional.PedidoBuilder` |
| 2 | Agregar extras (queso, tocino, combo) sin una subclase por combinación | **Decorator** (estructural) | `estructural.decorator.ExtraDecorator`, `ConQueso`, `ConTocino`, `AgrandarCombo` |
| 3 | Integrar pasarelas de pago externas con interfaces incompatibles | **Adapter** (estructural) | `estructural.adapter.PasarelaPago`, `YapeAdapter`, `TarjetaAdapter`, `externo.YapeApiExterna`, `externo.NiubizSDK` |
| 3b | Ofrecer el flujo completo en una sola llamada | **Facade** (estructural) | `estructural.facade.PedidoFacade` |
| 4 | Avisar a cliente, cocina y repartidor cuando cambia el estado | **Observer** (comportamiento) | `comportamiento.observer.ObservadorPedido`, `NotificadorCliente`, `PantallaCocina`, `AppRepartidor`; sujeto: `modelo.Pedido` |
| 5 | Aplicar distintas políticas de descuento sin modificar `Pedido` | **Strategy** (comportamiento) | `comportamiento.strategy.EstrategiaDescuento`, `SinDescuento`, `DescuentoEstudiante`, `DescuentoCupon`, `DescuentoHappyHour` |
| 6 | Controlar el flujo Registrado → En preparación → En camino → Entregado / Cancelado sin un `switch` gigante | **State** (comportamiento) | `comportamiento.state.EstadoPedido`, `Registrado`, `EnPreparacion`, `EnCamino`, `Entregado`, `Cancelado`, `TransicionInvalidaException` |

## SOLID y GRASP en el código

Las clases están marcadas con comentarios buscables como `// [GoF-Decorator]`, `// [SOLID-OCP]` o
`// [GRASP-Experto]` (búsqueda: `grep -rn "\[SOLID-" src`).

| Principio / patrón | Dónde se ve |
|---|---|
| SRP | `Pedido` (líneas y totales) ≠ `ServicioPago` (cobro) ≠ `ServicioNotificaciones` (suscripción) ≠ `PedidoRepositorioEnMemoria` (persistencia) |
| OCP | Nuevo descuento, extra, pasarela o fábrica = nueva clase; no se modifica código existente |
| LSP | Cualquier `ExtraDecorator` es un `Producto`; cualquier `EstadoPedido` cumple el mismo contrato (probado en `StateTest`) |
| ISP | Interfaces pequeñas: `PasarelaPago`, `ObservadorPedido`, `EstrategiaDescuento`, `RepositorioPedidos` |
| DIP | `PedidoController` recibe `RepositorioPedidos`, servicios y `Supplier<String>` por constructor; el ensamblado está solo en `app.Main` |
| GRASP Controlador | `controlador.PedidoController` (crearPedido, agregarProducto, aplicarDescuento, pagar, avanzarEstado, cancelar) |
| GRASP Experto | `LineaPedido.importe()`, `Pedido.subtotal()` |
| GRASP Creador | `Pedido.agregar(...)` crea `LineaPedido` |
| GRASP Fabricación Pura | `ServicioPago`, `ServicioNotificaciones`, `PedidoRepositorioEnMemoria` |
| Alta cohesión / Bajo acoplamiento | Cada paquete depende de interfaces; ver `docs/uml/01_clases_general.png` |

## Estructura

```
src/main/java/pe/utp/pedidos/
├── modelo/          Producto, Pedido, LineaPedido, Cliente, DatosEntrega, Montos
├── creacional/      Factory Method, Singleton, Builder
├── estructural/     decorator/, adapter/ (+ externo/ simulado), facade/
├── comportamiento/  observer/, strategy/, state/
├── controlador/     PedidoController (GRASP Controlador)
├── servicio/        ServicioPago, ServicioNotificaciones (Fabricación Pura)
├── repositorio/     RepositorioPedidos + implementación en memoria
└── app/             Main (raíz de composición) y DemoConsola
docs/
├── uml/             diagramas PlantUML (.puml) y PNG
├── informe/         informe final (.docx / .pdf)
├── guion_exposicion.md
└── presentacion.pptx
```
