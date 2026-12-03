# Guion de exposición: Sistema de Pedidos para Restaurante con Delivery

**Curso:** Diseño de Patrones (UTP, sección 20106) · **Expositor:** Alen Keneddy Aguilar Jara (trabajo individual)
**Duración objetivo:** 15 minutos + preguntas · **Formato:** cámara encendida, pantalla compartida

> Antes de empezar, deja abiertos: (1) la presentación `docs/presentacion.pptx`, (2) VS Code con el proyecto,
> (3) una terminal en la raíz con `chcp 65001` ya ejecutado. Ejecuta una vez `mvnw.cmd -q compile` para que la
> demo arranque rápido.
>
> Truco para mostrar código: en VS Code usa `Ctrl+P` y escribe el nombre de la clase; para saltar a una marca,
> `Ctrl+Shift+F` y busca por ejemplo `[GoF-State]`.

## Reparto del tiempo (1 integrante, 4 bloques)

| Bloque | Contenido | Diapositivas | Tiempo |
|---|---|---|---|
| 1 | Contexto + SOLID | 1–4 | 3:00 |
| 2 | Patrones creacionales | 5 | 3:00 |
| 3 | Patrones estructurales | 6–7 | 3:30 |
| 4 | Comportamiento + GRASP + demo final | 8–12 | 5:30 |
| | **Total** | | **15:00** |

Para **cada patrón** sigue siempre el mismo orden: **problema → solución → código → demo**.

---

## Bloque 1. Contexto y SOLID (3:00)

**Diapositiva 1 (portada), 0:20**
> "Buenos días/tardes, profesora. Soy Alen Aguilar y presento mi trabajo final: un sistema de pedidos para un
> restaurante con delivery, donde aplico patrones GoF, principios SOLID y patrones GRASP en Java 17."

**Diapositiva 2 (el problema), 1:00**
> "Si este sistema se programa sin diseño, todo termina en una clase `Pedido` enorme: crea productos con
> if/else, calcula descuentos, llama a Yape, decide el estado con un switch e imprime los avisos. Identifiqué
> seis problemas habituales…" (léelos en voz alta, señalando el patrón que resuelve cada uno).

**Diapositiva 3 (SOLID en el código), 1:00**
- OCP: "una promoción nueva es una clase nueva; `Pedido` no cambia".
- SRP: "`Pedido` no cobra: lo hace `ServicioPago`".
- DIP: "el controlador recibe interfaces por constructor; solo `Main` conoce las clases concretas".
- **Mostrar código:** `PedidoController` (constructor) y `app/Main.java` (raíz de composición).

**Diapositiva 4 (diagrama general), 0:40**
> "Fíjense en que casi todas las flechas terminan en una interfaz: eso es el bajo acoplamiento."

## Bloque 2. Patrones creacionales (3:00)

**Diapositiva 5**

1. **Factory Method (1:15)**
   - Problema: "`new Pizza(...)` e if/else repetidos en cada lugar que necesita un producto".
   - Solución: "`ProductoFactory.crear()` valida y delega en `instanciar()`, que decide cada subclase".
   - Código: `ProductoFactory.java` y `PizzaFactory.java` (solo el método `instanciar`).
   - Demo: paso **[1]** de la salida (variante "cerveza" rechazada).
2. **Singleton (1:00)**
   - Problema: "dos generadores darían ids repetidos".
   - Solución: "holder idiom + `AtomicInteger`; la configuración es un enum singleton".
   - Código: `GeneradorIdPedido.java`. Mencionar la prueba de 8 hilos y 4 000 ids.
   - Aclarar: "no lo uso como variable global: el controlador recibe un `Supplier`".
3. **Builder (0:45)**
   - Problema: "constructor con muchos parámetros opcionales".
   - Código: llamada `crearPedido(ana, b -> b.paraDelivery(...).conNotas(...))` en `DemoConsola`.
   - Demo: paso **[3]**.

## Bloque 3. Patrones estructurales (3:30)

**Diapositiva 6: Decorator (1:30)**
- Problema: "3 extras × 3 hamburguesas = explosión de subclases".
- Solución: "cada extra envuelve al producto y suma su costo".
- Código: `ExtraDecorator.precio()` y la línea `new AgrandarCombo(new ConTocino(new ConQueso(clasica)))`.
- Demo: paso **[2]**: 15.90 → 18.40 → 21.90 → 29.80.

**Diapositiva 7: Adapter + Facade (2:00)**
- Problema: "Yape usa céntimos y excepciones; Niubiz usa double y un Map de códigos".
- Solución: "`PasarelaPago` es nuestra interfaz; cada adaptador traduce".
- Código: `YapeAdapter.cobrar()`.
- Demo: paso **[5]**: tarjeta rechazada (código 116) y luego Yape aprobado.
- Facade (30 s): "`pedidoExpress` hace todo en una llamada; es opcional y no reemplaza al controlador". Paso **[8]**.

## Bloque 4. Comportamiento, GRASP y demo (5:30)

**Diapositiva 8: Strategy (1:00)**
- Problema: "las promociones cambian cada semana".
- Código: `EstrategiaDescuento` y `DescuentoHappyHour.calcular()` (el `Clock` inyectado).
- Demo: paso **[4]**: mismo pedido, cuatro totales distintos.

**Diapositiva 9: State (1:15)**
- Problema: "switch gigante sobre un String de estado".
- Código: `EstadoBase` (todo prohibido por defecto) y `Registrado.avanzar()` (exige pago).
- Demo: paso **[7]**: tres intentos bloqueados con `TransicionInvalidaException`.

**Diapositiva 10: Observer (1:00)**
- Problema: "avisar a cliente, cocina y repartidor sin que `Pedido` los conozca".
- Código: `Pedido.notificar()` y `PantallaCocina.actualizar()`.
- Demo: paso **[6]**: cada avance produce SMS, cocina y repartidor.

**Diapositiva 11: GRASP + secuencia (1:15)**
- Controlador: "`avanzarEstado` busca, delega y guarda; no decide nada".
- Experto: "`LineaPedido.importe()` y `Pedido.subtotal()`". Creador: "`Pedido.agregar()` crea la línea".
- Fabricación Pura: "`ServicioPago`, `ServicioNotificaciones`, repositorio en memoria".
- Antipatrones: "evité God Class, Spaghetti, Magic Numbers, Copy-Paste y Golden Hammer (detalle en el informe 4.2)".

**Diapositiva 12: Cierre + demo en vivo (1:00)**
- Ejecutar en la terminal:
  ```
  mvnw.cmd test          (mostrar: Tests run: 35, Failures: 0)
  mvnw.cmd -q exec:java  (desplazarse por los pasos [1] a [8])
  ```
- Cierre: "Nueve patrones, tres por categoría, cada uno resolviendo un problema concreto; SOLID y GRASP
  visibles en la estructura y 35 pruebas que lo respaldan. Muchas gracias."

---

## Preguntas probables y respuestas cortas

| Pregunta | Respuesta |
|---|---|
| ¿Por qué no usaste un enum con switch para los estados? | Porque cada regla nueva obligaría a modificar el switch (viola OCP) y las reglas quedarían lejos del estado que las conoce. |
| ¿El Singleton no es un antipatrón? | Lo es si se usa como variable global. Aquí se inyecta como `Supplier<String>`, y las pruebas usan otro generador. |
| ¿Qué pasa si agrego Plin? | Creo `PlinAdapter implements PasarelaPago`. No cambio `ServicioPago` ni `Pedido`. |
| ¿Por qué `BigDecimal`? | `double` produce errores de redondeo con dinero; `Montos` centraliza escala y redondeo. |
| ¿Dónde está la diferencia entre Decorator y herencia? | La herencia fija la combinación al compilar; el Decorator la arma en tiempo de ejecución. |
| ¿Por qué el estado recibe el Pedido? | Porque algunas reglas dependen del contexto (pagado, delivery). El estado no modifica el pedido: devuelve el siguiente estado. |
