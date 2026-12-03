"""Genera docs/informe/Informe_Final_Patrones_Diseno.docx a partir de la carátula UTP.

Uso (desde la raíz del proyecto):  python docs/informe/generar_informe.py
"""
from pathlib import Path

from docxgen import Documento, construir

RAIZ = Path(__file__).resolve().parents[2]
UML = RAIZ / "docs" / "uml"
PLANTILLA = RAIZ / "docs" / "entrada" / "Caratula_UTP_Plantilla.dotx"
SALIDA = RAIZ / "docs" / "informe" / "Informe_Final_Patrones_Diseno.docx"
REPO = "https://github.com/AJAlenKeneddy/patrones-diseno-pedidos-restaurante"

d = Documento()

# =============================================================================== ÍNDICE
d.indice()

# =============================================================================== 1. CONTEXTO
d.h1("1. Contexto del Proyecto", nueva_pagina=True)
d.h2("1.1. Identificación del Problema")
d.p("Un restaurante con servicio de delivery necesita un sistema para registrar pedidos, cobrarlos y seguir su "
    "estado hasta la entrega. Si este sistema se escribe sin un diseño previo, suele terminar en una sola clase "
    "`Pedido` de cientos de líneas. Esa clase crea productos con cadenas de `if/else`, calcula precios, "
    "llama directamente a cada pasarela de pago, decide el siguiente estado con un `switch` e imprime los avisos. "
    "Cada cambio del negocio (una promoción nueva, otra billetera digital, un extra en la carta) obliga a modificar "
    "esa clase y a volver a probar todo.")
d.p("El proyecto aborda seis **problemas habituales de diseño** que aparecen en este dominio:")
d.numerada([
    "**Creación de objetos:** crear distintos tipos de productos y pedidos sin llenar el código de `if/else` ni de `new` dispersos.",
    "**Combinaciones de extras:** agregar queso, tocino o convertir en combo un producto sin crear una subclase por cada combinación.",
    "**Integración con terceros:** usar pasarelas de pago externas (Yape y tarjetas mediante Niubiz, simuladas) cuyas interfaces son incompatibles con el sistema.",
    "**Notificaciones:** avisar al cliente, a la cocina y al repartidor cuando el pedido cambia de estado, sin que el pedido conozca a cada uno.",
    "**Reglas variables:** aplicar distintas políticas de descuento (estudiante, cupón, happy hour) sin modificar la clase `Pedido`.",
    "**Flujo de estados:** controlar el ciclo Registrado → En preparación → En camino → Entregado / Cancelado e impedir transiciones inválidas sin un `switch` gigante.",
])

d.h2("1.2. Alcance y Objetivos")
d.p("El proyecto no es una aplicación comercial completa. Es un conjunto de ejemplos pequeños y funcionales, "
    "escritos con Programación Orientada a Objetos en Java, que demuestran cómo se reconoce cada problema y cómo "
    "se resuelve con patrones GoF, principios SOLID y patrones GRASP. Todo se ejecuta por consola, sin base de "
    "datos ni frameworks.")
d.etiqueta("Funcionalidades implementadas")
d.vinetas([
    "Carta de hamburguesas, pizzas y bebidas creada mediante fábricas, con validación de variantes inexistentes.",
    "Extras acumulables sobre cualquier producto (queso cheddar, tocino ahumado, combo con papas y gaseosa).",
    "Registro de pedidos para delivery o recojo en tienda, con referencia y notas opcionales.",
    "Cuatro políticas de descuento intercambiables en tiempo de ejecución.",
    "Cobro con Yape o tarjeta, incluidos los casos de rechazo (límite superado, tarjeta sin fondos).",
    "Ciclo de vida del pedido con reglas: no pasa a cocina sin pago, no se cancela si ya está en camino.",
    "Avisos automáticos al cliente (SMS simulado), a la pantalla de cocina y a la app del repartidor.",
    "Una demo narrada por consola y 35 pruebas unitarias automatizadas con JUnit 5.",
])
d.etiqueta("Objetivos específicos de diseño")
d.vinetas([
    "**Reducir el acoplamiento:** que las clases dependan de interfaces (`PasarelaPago`, `EstrategiaDescuento`, `ObservadorPedido`, `RepositorioPedidos`) y no de implementaciones concretas.",
    "**Facilitar la extensión:** que un descuento, un extra, una pasarela o un observador nuevo se agregue con una clase nueva, sin modificar las existentes.",
    "**Facilitar la creación de objetos complejos:** centralizar la creación de productos (Factory Method) y de pedidos con datos opcionales (Builder).",
    "**Mantener alta cohesión:** que cada clase tenga una sola razón para cambiar.",
    "**Evitar antipatrones** como God Class, Spaghetti Code, Copy-Paste Programming y Magic Numbers.",
])

d.h2("1.3. Tecnología Utilizada")
d.tabla(["Elemento", "Detalle"], [
    ["Lenguaje", "Java 17 (clases, interfaces, records y `BigDecimal` para montos exactos)"],
    ["Paradigma", "Programación Orientada a Objetos: encapsulamiento, herencia, polimorfismo e interfaces"],
    ["Construcción", "Apache Maven 3.9 mediante Maven Wrapper (`mvnw`), sin instalación previa"],
    ["Pruebas", "JUnit 5.11: 35 pruebas en 9 clases de prueba, todas aprobadas"],
    ["Diagramas", "PlantUML (diagramas de clases, secuencia y estados) exportados a PNG"],
    ["Entorno", "Visual Studio Code en Windows 11; control de versiones con Git y GitHub"],
    ["Repositorio", f"[{REPO}]({REPO})"],
], [2400, 6960], "Tecnología y herramientas del proyecto")
d.p("La elección de Java sigue la bibliografía del curso (Gamma et al., 1994; Larman, 2003), donde los patrones "
    "se explican con lenguajes orientados a objetos de tipado estático. El código se organiza en un paquete por "
    "responsabilidad: `modelo`, `creacional`, `estructural`, `comportamiento`, `controlador`, `servicio`, "
    "`repositorio` y `app`.")

# =============================================================================== 2. SOLID
d.h1("2. Fundamentos de Diseño (Principios SOLID)")
d.p("En esta sección no se definen los principios: se muestra dónde y cómo se aplicaron. En el código, cada "
    "aplicación está marcada con un comentario buscable como `// [SOLID-OCP]`.")
d.h2("2.1. Aplicación de Principios SOLID")

d.h3("Principio Abierto/Cerrado (OCP)")
d.p("**¿Cómo se agregan funcionalidades sin modificar código existente?** Los puntos de cambio del negocio se "
    "modelaron como abstracciones. `Pedido` solo conoce la interfaz `EstrategiaDescuento`; por eso una promoción "
    "nueva (por ejemplo, \"2x1 los martes\") es una clase nueva que implementa la interfaz, y `Pedido` queda "
    "cerrado a modificaciones. Lo mismo ocurre con los extras (`ExtraDecorator`), las pasarelas (`PasarelaPago`), "
    "las categorías de la carta (`ProductoFactory`) y los observadores (`ObservadorPedido`).")
d.codigo("""// [SOLID-OCP] Nueva promoción = nueva clase; Pedido no se modifica.
public interface EstrategiaDescuento {
    BigDecimal calcular(BigDecimal subtotal);
    String descripcion();
}

// En Pedido: no sabe QUÉ descuento es, solo lo pide a la estrategia
public BigDecimal descuento() {
    BigDecimal subtotal = subtotal();
    return Montos.redondear(estrategiaDescuento.calcular(subtotal).min(subtotal));
}""", "OCP en EstrategiaDescuento y Pedido.descuento()")
d.p("Como evidencia, la prueba `StrategyTest.elDescuentoNuncaSuperaElSubtotal` crea una estrategia nueva dentro "
    "de la propia prueba (una clase anónima) y `Pedido` la usa sin ningún cambio.")

d.h3("Principio de Responsabilidad Única (SRP)")
d.p("**¿Cómo se segmentaron las clases?** Se separó cada razón de cambio en una clase distinta. `Pedido` "
    "gestiona sus líneas, sus totales y su ciclo de vida; no cobra, no guarda y no imprime avisos. El cobro está "
    "en `ServicioPago`, la suscripción de observadores en `ServicioNotificaciones`, la persistencia en "
    "`PedidoRepositorioEnMemoria` y la coordinación de eventos en `PedidoController`.")
d.codigo("""// [SOLID-SRP] ServicioPago cobra; Pedido solo registra el resultado.
public ResultadoPago pagar(Pedido pedido, PasarelaPago pasarela) {
    if (!pedido.estado().admiteCambios()) {
        throw new TransicionInvalidaException(pedido.estado().nombre(), "pagar");
    }
    ResultadoPago resultado = pasarela.cobrar(pedido.id(), pedido.total());
    if (resultado.aprobado()) {
        pedido.registrarPago(resultado.codigoOperacion());
    }
    return resultado;
}""", "SRP: ServicioPago separa el cobro de la clase Pedido")

d.h3("Principio de Inversión de Dependencias (DIP)")
d.p("Los módulos de alto nivel (controlador y servicios) dependen de abstracciones que se reciben por "
    "constructor. Solo `Main` (la raíz de composición) conoce las clases concretas. Por eso las pruebas pueden "
    "reemplazar el repositorio, el generador de ids o la pasarela por dobles de prueba sin tocar el controlador.")
d.codigo("""public PedidoController(RepositorioPedidos repositorio, ServicioPago servicioPago,
        ServicioNotificaciones servicioNotificaciones, Supplier<String> generadorIds) { ... }

// app.Main: el ÚNICO lugar donde se eligen implementaciones concretas
PedidoController controlador = new PedidoController(
        new PedidoRepositorioEnMemoria(), new ServicioPago(),
        notificaciones, GeneradorIdPedido.getInstancia());""", "DIP: inyección por constructor en PedidoController")

d.p("Los otros dos principios también se cumplen y están verificados en las pruebas:")
d.tabla(["Principio", "Aplicación en el proyecto"], [
    ["LSP (Sustitución de Liskov)", "Un producto decorado (`new ConQueso(clasica)`) se usa donde se espera un `Producto` y conserva su categoría y un precio no negativo. Todos los estados devuelven el siguiente estado o lanzan `TransicionInvalidaException` (prueba `todosLosEstadosRespetanElContrato`)."],
    ["ISP (Segregación de Interfaces)", "Interfaces pequeñas: `ObservadorPedido` tiene un método; `PasarelaPago` y `EstrategiaDescuento`, dos; `RepositorioPedidos`, tres. Ningún implementador está obligado a métodos que no usa."],
], [2600, 6760], "LSP e ISP en el código")

d.h2("2.2. Diseño de Clases Inicial (Diagrama General)")
d.p("El diagrama general muestra los paquetes y las dependencias principales. Las flechas salen de las clases "
    "concretas y llegan, en su mayoría, a interfaces (`RepositorioPedidos`, `PasarelaPago`, `EstadoPedido`, "
    "`EstrategiaDescuento`, `ObservadorPedido`, `Producto`), lo que evidencia el bajo acoplamiento.")
d.imagen(UML / "01_clases_general.png", "Diagrama de clases general del sistema de pedidos")

# =============================================================================== 3. GoF
d.h1("3. Aplicación de Patrones de Diseño (GOF)")
d.p("Se implementaron nueve patrones GoF, tres por categoría, cada uno en su propio paquete. La siguiente tabla "
    "resume qué problema resuelve cada uno; el detalle está en los apartados 3.1 a 3.3.")
d.tabla(["Categoría", "Patrón", "Problema que resuelve", "Clases clave"], [
    ["Creacional", "Factory Method", "Crear productos sin if/else", "`ProductoFactory`, `HamburguesaFactory`"],
    ["Creacional", "Singleton", "Un solo generador de ids y una sola configuración", "`GeneradorIdPedido`, `ConfiguracionRestaurante`"],
    ["Creacional", "Builder", "Pedido con muchos datos opcionales", "`PedidoBuilder`"],
    ["Estructural", "Decorator", "Extras combinables", "`ExtraDecorator`, `ConQueso`, `ConTocino`"],
    ["Estructural", "Adapter", "Pasarelas externas incompatibles", "`YapeAdapter`, `TarjetaAdapter`"],
    ["Estructural", "Facade", "Flujo completo en una llamada", "`PedidoFacade`"],
    ["Comportamiento", "Observer", "Avisos a cliente, cocina y repartidor", "`ObservadorPedido`, `Pedido`"],
    ["Comportamiento", "Strategy", "Políticas de descuento", "`EstrategiaDescuento`"],
    ["Comportamiento", "State", "Flujo de estados con reglas", "`EstadoPedido`, `Registrado`, ..."],
], [1750, 1450, 2860, 3300], "Resumen de patrones GoF aplicados")

# ----------------------------------------------------------------------- 3.1 Creacionales
d.h2("3.1. Patrones Creacionales")

d.h3("Factory Method")
d.etiqueta("Patrón implementado")
d.p("`ProductoFactory` es el creador abstracto. Su método `crear(variante)` define el algoritmo común "
    "(normalizar el texto, buscar la variante en la carta y validar que exista) y delega en el método fábrica "
    "`instanciar(item)` la decisión de qué clase concreta crear. `HamburguesaFactory`, `PizzaFactory` y "
    "`BebidaFactory` son los creadores concretos.")
d.etiqueta("Justificación")
d.p("Sin este patrón, cada lugar que necesita un producto tendría un `if (tipo.equals(\"pizza\")) new Pizza(...)`. "
    "Con Factory Method, el cliente pide por categoría y variante y nunca escribe `new Pizza`. Una categoría "
    "nueva (postres) es una subclase nueva de `ProductoFactory`, sin tocar a las demás (OCP). Además, los precios "
    "de la carta quedan en un solo lugar por categoría.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "02_factory_method.png", "Estructura del patrón Factory Method", 13)
d.codigo("""public abstract class ProductoFactory {
    public final Producto crear(String variante) {           // operación común
        String clave = variante.trim().toLowerCase(Locale.ROOT);
        ItemCarta item = carta().get(clave);
        if (item == null) throw new ProductoNoDisponibleException(variante, variantes());
        return instanciar(item);
    }
    protected abstract Producto instanciar(ItemCarta item);  // [GoF-FactoryMethod]
}
public class PizzaFactory extends ProductoFactory {
    protected Producto instanciar(ItemCarta item) {
        return new Pizza(item.nombre(), item.precio());
    }
}""", "ProductoFactory y un creador concreto")

d.h3("Singleton")
d.etiqueta("Patrón implementado")
d.p("Se aplicó en dos variantes thread-safe. `GeneradorIdPedido` usa el idiom *Initialization-on-demand holder* "
    "(la JVM inicializa la clase interna `Holder` una sola vez y de forma segura entre hilos) y un "
    "`AtomicInteger` para el contador. `ConfiguracionRestaurante` usa un *enum singleton* (Bloch, 2018).")
d.etiqueta("Justificación")
d.p("Si existieran dos generadores de ids, dos pedidos podrían recibir el mismo código. Si la configuración "
    "(costo de delivery, porcentajes y horario del happy hour) estuviera duplicada, los valores podrían quedar "
    "inconsistentes. Para no caer en el antipatrón de \"Singleton como variable global\", el controlador no llama a "
    "`getInstancia()`: recibe un `Supplier<String>` por constructor (DIP) y las pruebas le pasan otro generador. "
    "La prueba `generadorEsThreadSafeYNoRepiteIds` genera 4 000 ids desde 8 hilos y verifica que no se repitan.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "03_singleton.png", "Estructura de los dos Singleton", 11.5)
d.codigo("""public final class GeneradorIdPedido implements Supplier<String> {
    private final AtomicInteger contador = new AtomicInteger();
    private GeneradorIdPedido() { }
    private static final class Holder {
        private static final GeneradorIdPedido INSTANCIA = new GeneradorIdPedido();
    }
    public static GeneradorIdPedido getInstancia() { return Holder.INSTANCIA; }
    public String siguiente() { return String.format("PED-%04d", contador.incrementAndGet()); }
}
public enum ConfiguracionRestaurante { INSTANCIA; /* costoDelivery(), porcentajes... */ }""",
         "Singleton con holder idiom y con enum")

d.h3("Builder")
d.etiqueta("Patrón implementado")
d.p("`PedidoBuilder` construye un `Pedido` paso a paso. Solo el id y el cliente son obligatorios; la dirección "
    "de delivery, la referencia y las notas para cocina son opcionales y tienen métodos con nombre. `build()` "
    "resuelve los valores por defecto: sin dirección es \"Recojo en tienda\" y el costo de envío es cero.")
d.etiqueta("Justificación")
d.p("Evita el constructor telescópico `new Pedido(id, cliente, dir, null, null, true, ...)`, difícil de leer y "
    "propenso a errores de orden. El controlador recibe las opciones como una función sobre el builder, lo que "
    "deja la llamada muy legible.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "04_builder.png", "Estructura del patrón Builder", 11)
d.codigo("""Pedido pedido = controlador.crearPedido(ana, b -> b
        .paraDelivery("Av. Petit Thouars 116, Lima")
        .conReferencia("Frente a la UTP")
        .conNotas("Sin cebolla"));

public Pedido build() {
    boolean esDelivery = direccion != null;
    DatosEntrega entrega = new DatosEntrega(esDelivery ? direccion : RECOJO_EN_TIENDA,
            referencia, notas, esDelivery ? costoDelivery : Montos.CERO);
    return new Pedido(id, cliente, entrega);
}""", "Uso del Builder desde el controlador y método build()")

# ----------------------------------------------------------------------- 3.2 Estructurales
d.h2("3.2. Patrones Estructurales")

d.h3("Decorator")
d.etiqueta("Patrón implementado")
d.p("`ExtraDecorator` implementa `Producto` y, a la vez, envuelve otro `Producto`. Su `precio()` suma el costo "
    "del extra al precio del producto envuelto, y su `descripcion()` agrega el nombre del extra. `ConQueso`, "
    "`ConTocino` y `AgrandarCombo` son los decoradores concretos.")
d.etiqueta("Justificación")
d.p("Con herencia, tres extras sobre tres hamburguesas exigirían clases como `HamburguesaClasicaConQuesoYTocino`: "
    "el número de subclases crece de forma combinatoria. El Decorator compone los extras en tiempo de ejecución, "
    "en cualquier orden y cantidad (incluso doble queso). Como el resultado sigue siendo un `Producto`, "
    "`LineaPedido` y `Pedido` lo usan sin saber que está decorado (LSP).")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "05_decorator.png", "Estructura del patrón Decorator", 14)
d.codigo("""public abstract class ExtraDecorator implements Producto {
    private final Producto envuelto;
    protected abstract BigDecimal costoExtra();
    protected abstract String nombreExtra();
    public BigDecimal precio() { return Montos.redondear(envuelto.precio().add(costoExtra())); }
    public String descripcion() { return envuelto.descripcion() + " + " + nombreExtra(); }
}
// Composición en tiempo de ejecución: 15.90 + 2.50 + 3.50 + 7.90 = S/ 29.80
Producto combo = new AgrandarCombo(new ConTocino(new ConQueso(clasica)));""",
         "Decorador base y composición de extras")

d.h3("Adapter")
d.etiqueta("Patrón implementado")
d.p("`PasarelaPago` es la interfaz propia del sistema (Target). `YapeApiExterna` y `NiubizSDK` simulan "
    "librerías de terceros que no se pueden modificar (Adaptees). `YapeAdapter` y `TarjetaAdapter` traducen entre "
    "ambas firmas.")
d.etiqueta("Justificación")
d.p("Las APIs externas son incompatibles entre sí y con el sistema: Yape trabaja con céntimos en un `int`, pide "
    "el celular y avisa los rechazos con una excepción verificada; Niubiz recibe un `double`, un código de moneda "
    "y devuelve un `Map` con códigos como \"000\". Los adaptadores aíslan esas diferencias, de modo que "
    "`ServicioPago` trata a todas las pasarelas igual. Integrar Plin o PayPal sería otro adaptador, sin cambiar "
    "`ServicioPago` (OCP), y se evita depender de un proveedor concreto (*vendor lock-in*).")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "06_adapter.png", "Estructura del patrón Adapter", 15)
d.codigo("""public class YapeAdapter implements PasarelaPago {
    public ResultadoPago cobrar(String idPedido, BigDecimal monto) {
        int centimos = monto.movePointRight(2).intValueExact();         // soles -> céntimos
        try {
            String op = api.solicitarCobro(celularPagador, centimos, "Pedido " + idPedido);
            return ResultadoPago.aprobado(MEDIO, op);
        } catch (YapeRechazoException e) {                       // excepción -> rechazo
            return ResultadoPago.rechazado(MEDIO, "Yape rechazó el cobro: " + e.getMessage());
        }
    }
}""", "YapeAdapter traduce la API externa a PasarelaPago")

d.h3("Facade")
d.etiqueta("Patrón implementado")
d.p("`PedidoFacade.pedidoExpress(...)` ejecuta en una sola llamada el flujo completo: crea el pedido, obtiene el "
    "producto de la fábrica, le aplica los extras, lo agrega, cobra con la pasarela y, si el pago se aprueba, lo "
    "envía a cocina.")
d.etiqueta("Justificación")
d.p("Un cliente sencillo (por ejemplo, un botón \"Repetir mi último pedido\") no debería conocer las fábricas, "
    "los decoradores, el controlador y la pasarela. La fachada simplifica sin ocultar: quien necesite control "
    "fino sigue usando `PedidoController`. Se marcó como patrón opcional para no caer en *Golden Hammer*: solo "
    "agrega valor en este caso de uso concreto.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "07_facade.png", "Estructura del patrón Facade", 11)
d.codigo("""Pedido express = facade.pedidoExpress(luis, "Jr. Ica 450, Lima",
        Categoria.HAMBURGUESA, "royal",
        List.of(ConQueso::new, AgrandarCombo::new),        // extras como decoradores
        new TarjetaAdapter(new NiubizSDK(), "tok_visa_4242"));
// -> PED-0003 | estado: En preparación | pagado: true""", "Uso de la fachada en la demo")

# ----------------------------------------------------------------------- 3.3 Comportamiento
d.h2("3.3. Patrones de Comportamiento")

d.h3("Observer")
d.etiqueta("Patrón implementado")
d.p("`Pedido` es el sujeto: mantiene una lista de `ObservadorPedido` y, cada vez que cambia de estado, les envía "
    "un `EventoPedido` inmutable (modelo *push*). `NotificadorCliente`, `PantallaCocina` y `AppRepartidor` son "
    "los observadores concretos; cada uno decide a qué eventos reacciona. `ServicioNotificaciones` suscribe a "
    "cada pedido nuevo los observadores configurados.")
d.etiqueta("Justificación")
d.p("Gestiona la interacción uno-a-muchos sin acoplamiento: `Pedido` no sabe que existe una cocina ni un "
    "repartidor. La cocina solo reacciona a \"En preparación\"; el repartidor, a \"En camino\" y \"Entregado\" si "
    "el pedido es delivery. Agregar un aviso por correo es otra clase que implementa la interfaz.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "08_observer.png", "Estructura del patrón Observer", 13)
d.codigo("""// Sujeto (Pedido)
private void cambiarA(EstadoPedido nuevo) {
    EstadoPedido anterior = estado;
    estado = nuevo;
    notificar(anterior, nuevo);
}
private void notificar(EstadoPedido anterior, EstadoPedido nuevo) {   // [GoF-Observer]
    EventoPedido evento = new EventoPedido(id, cliente, entrega,
            anterior.nombre(), nuevo.nombre());
    observadores.forEach(o -> o.actualizar(evento));
}
// Observador concreto (PantallaCocina)
public void actualizar(EventoPedido evento) {
    if (evento.pasoA(EnPreparacion.NOMBRE)) {
        salida.accept("[COCINA] Preparar pedido " + evento.idPedido());
    }
}""", "Notificación del sujeto y reacción de un observador")

d.h3("Strategy")
d.etiqueta("Patrón implementado")
d.p("`EstrategiaDescuento` define la familia de algoritmos; `SinDescuento`, `DescuentoEstudiante` (10 %), "
    "`DescuentoCupon` (monto fijo con compra mínima) y `DescuentoHappyHour` (20 % entre las 15:00 y las 18:00) "
    "son las estrategias concretas. `Pedido` es el contexto y puede cambiar de estrategia en tiempo de ejecución.")
d.etiqueta("Justificación")
d.p("Las promociones cambian con frecuencia. Si el cálculo estuviera dentro de `Pedido` con `if (tipo == ...)`, "
    "cada campaña obligaría a modificar y volver a probar esa clase. `SinDescuento` actúa como *Null Object*: "
    "evita preguntar `if (descuento != null)`. `DescuentoHappyHour` recibe un `Clock` por constructor, lo que "
    "permite probarla a cualquier hora.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "09_strategy.png", "Estructura del patrón Strategy", 12.5)
d.codigo("""public BigDecimal calcular(BigDecimal subtotal) {                   // DescuentoHappyHour
    LocalTime ahora = LocalTime.now(reloj);
    boolean enFranja = !ahora.isBefore(inicio) && ahora.isBefore(fin);
    return enFranja ? Montos.porcentaje(subtotal, porcentaje) : Montos.CERO;
}
// Mismo pedido (subtotal S/ 68.10 + delivery S/ 5.00), distintas estrategias:
//   Sin descuento  -> S/ 73.10      Estudiante 10%  -> S/ 66.29
//   Cupón UTP15    -> S/ 58.10      Happy Hour 20%  -> S/ 59.48""", "Estrategia de happy hour y salida de la demo")

d.h3("State")
d.etiqueta("Patrón implementado")
d.p("`EstadoPedido` es la interfaz de estado; `Registrado`, `EnPreparacion`, `EnCamino`, `Entregado` y "
    "`Cancelado` son los estados concretos. La clase abstracta `EstadoBase` define que, por defecto, ninguna "
    "transición está permitida; cada estado sobrescribe solo las que acepta. `Pedido` es el contexto y delega en "
    "su estado actual.")
d.etiqueta("Justificación")
d.p("Controla el flujo de control sin un `switch` gigante. Las reglas viven en el estado que las conoce: "
    "`Registrado` exige que el pedido esté pagado para pasar a cocina; `EnPreparacion` decide si el siguiente "
    "estado es \"En camino\" (delivery) o \"Entregado\" (recojo en tienda); `EnCamino` no permite cancelar. Las "
    "transiciones inválidas lanzan `TransicionInvalidaException`. Además, solo `Registrado` admite agregar "
    "productos, aplicar descuentos o pagar.")
d.etiqueta("Evidencia práctica")
d.imagen(UML / "10_state.png", "Estructura del patrón State", 11.5)
d.imagen(UML / "12_estados_pedido.png", "Diagrama de estados del pedido", 9.5)
d.codigo("""abstract class EstadoBase implements EstadoPedido {   // por defecto, todo prohibido
    public EstadoPedido avanzar(Pedido p) {
        throw new TransicionInvalidaException(nombre(), "avanzar");
    }
    public EstadoPedido cancelar(Pedido p) {
        throw new TransicionInvalidaException(nombre(), "cancelar");
    }
}
public class Registrado extends EstadoBase {
    public EstadoPedido avanzar(Pedido pedido) {
        if (!pedido.estaPagado()) {
            throw new TransicionInvalidaException(
                    "El pedido " + pedido.id() + " no puede pasar a cocina sin estar pagado");
        }
        return new EnPreparacion();
    }
    public EstadoPedido cancelar(Pedido pedido) { return new Cancelado(); }
}
// Contexto (Pedido): sin switch
public void avanzar() { cambiarA(estado.avanzar(this)); }""", "Estado base, un estado concreto y el contexto")

# =============================================================================== 4. GRASP
d.h1("4. Asignación de Responsabilidades y Calidad (Patrones GRASP)")
d.h2("4.1. Uso de Patrones GRASP")

d.h3("Controlador: manejo de los eventos del sistema")
d.p("`PedidoController` es el controlador de caso de uso (Larman, 2003). Recibe todos los eventos del sistema "
    "(`crearPedido`, `agregarProducto`, `aplicarDescuento`, `pagar`, `avanzarEstado` y `cancelar`) y los delega: "
    "busca el pedido en el repositorio, llama al objeto que tiene la responsabilidad y guarda el resultado. No "
    "contiene reglas de negocio, lo que evita que se convierta en una God Class. El diagrama de secuencia muestra "
    "cómo el controlador coordina el Builder, el servicio de pago, el Adapter, el State y el Observer.")
d.codigo("""public EstadoPedido avanzarEstado(String idPedido) {   // [GRASP-Controlador]
    Pedido pedido = buscar(idPedido);    // 1. obtiene el objeto del dominio
    pedido.avanzar();                    // 2. delega la regla (State + Observer)
    repositorio.guardar(pedido);         // 3. persiste mediante la abstracción
    return pedido.estado();
}""", "El controlador delega; no decide")
d.imagen(UML / "11_secuencia_flujo.png", "Diagrama de secuencia crearPedido → pagar → avanzarEstado")

d.h3("Alta cohesión y bajo acoplamiento")
d.p("Cada clase tiene un propósito acotado (alta cohesión) y depende de pocas clases, casi siempre de "
    "interfaces (bajo acoplamiento). La tabla muestra las dependencias reales de las clases centrales:")
d.tabla(["Clase", "Única responsabilidad", "Depende de"], [
    ["`Pedido`", "Líneas, totales y ciclo de vida", "`EstadoPedido`, `EstrategiaDescuento`, `ObservadorPedido` (interfaces)"],
    ["`PedidoController`", "Recibir y delegar eventos", "`RepositorioPedidos` (interfaz), 2 servicios, `Supplier<String>`"],
    ["`ServicioPago`", "Cobrar un pedido", "`PasarelaPago` (interfaz)"],
    ["`ServicioNotificaciones`", "Suscribir observadores", "`ObservadorPedido` (interfaz)"],
    ["`YapeAdapter`", "Traducir a la API de Yape", "`YapeApiExterna` (adaptee)"],
    ["`PantallaCocina`", "Avisar a cocina", "`EventoPedido` (datos inmutables)"],
], [2300, 3000, 4060], "Cohesión y dependencias de las clases centrales")
d.p("Dos decisiones reducen aún más el acoplamiento: los observadores reciben un `EventoPedido` con los datos "
    "necesarios en lugar del `Pedido` completo, y la salida por consola se inyecta como `Consumer<String>`, por lo "
    "que las pruebas verifican los mensajes sin capturar `System.out`.")

d.h3("Experto en Información y Creador")
d.p("La responsabilidad de calcular se asignó a quien tiene la información. `LineaPedido` conoce el producto y la "
    "cantidad, por eso calcula su importe; `Pedido` conoce todas sus líneas, por eso calcula el subtotal. "
    "Además, `Pedido` crea sus `LineaPedido` (Creador) porque las contiene y las agrega; el constructor de "
    "`LineaPedido` es de paquete para que nadie más las cree.")
d.codigo("""public BigDecimal importe() {                      // LineaPedido [GRASP-Experto]
    return Montos.redondear(producto.precio().multiply(BigDecimal.valueOf(cantidad)));
}
public LineaPedido agregar(Producto producto, int cantidad) {   // Pedido [GRASP-Creador]
    exigirQueAdmitaCambios("agregar productos");
    LineaPedido linea = new LineaPedido(producto, cantidad);
    lineas.add(linea);
    return linea;
}
public BigDecimal subtotal() {                     // Pedido [GRASP-Experto]
    return lineas.stream().map(LineaPedido::importe).reduce(Montos.CERO, BigDecimal::add);
}""", "Experto en Información y Creador")

d.h3("Fabricación Pura")
d.p("`ServicioPago`, `ServicioNotificaciones` y `PedidoRepositorioEnMemoria` no representan conceptos del "
    "restaurante: son clases \"inventadas\" para sacar del dominio las responsabilidades técnicas (cobrar, "
    "suscribir y persistir). Así `Pedido` mantiene alta cohesión y el repositorio en memoria podría reemplazarse "
    "por uno con base de datos implementando la misma interfaz.")

d.h2("4.2. Antipatrones Evitados")
d.p("Siguiendo a Brown et al. (1998), se consideraron antipatrones de desarrollo y también organizacionales. "
    "Para tres de ellos se muestra el código que se habría escrito sin patrones (antes) y la solución aplicada "
    "(después).")

d.h3("God Class y Spaghetti Code → State + Strategy + Fabricación Pura")
d.codigo("""// ANTES: una clase que lo hace todo, con un switch por cada operación
class Pedido {
    String estado = "REGISTRADO";
    void avanzar() {
        switch (estado) {
            case "REGISTRADO": if (pagado) estado = "PREPARACION"; break;
            case "PREPARACION": estado = delivery ? "CAMINO" : "ENTREGADO"; break;
            case "CAMINO": estado = "ENTREGADO"; break;
            default: System.out.println("error");
        }
        System.out.println("SMS: " + estado);  // y además notifica, cobra, guarda...
    }
}""", "Antes: God Class con switch de estados")
d.codigo("""// DESPUÉS: cada estado decide; Pedido delega y notifica a los observadores
public void avanzar() { cambiarA(estado.avanzar(this)); }""", "Después: State")

d.h3("Magic Numbers → constantes con nombre y configuración centralizada")
d.codigo("""// ANTES
total = subtotal * 0.9 + 5;                       // ¿qué es 0.9? ¿qué es 5?
if (hora >= 15 && hora < 18) total = total * 0.8;""", "Antes: números mágicos")
d.codigo("""// DESPUÉS: valores con nombre en un solo lugar
private final BigDecimal costoDelivery = soles("5.00");        // ConfiguracionRestaurante
private final BigDecimal porcentajeEstudiante = new BigDecimal("10");
private final LocalTime inicioHappyHour = LocalTime.of(15, 0);
static final BigDecimal COSTO = Montos.soles("2.50");          // ConQueso""", "Después: constantes y configuración")

d.h3("Otros antipatrones considerados")
d.tabla(["Antipatrón", "Tipo", "Cómo se evitó"], [
    ["Copy-Paste Programming", "Desarrollo", "Lo común está una sola vez: `ProductoBase` (nombre, precio, validación), `ProductoFactory.crear` (búsqueda y validación), `EstadoBase` (transiciones inválidas) y `Montos` (redondeo y porcentajes)."],
    ["Golden Hammer", "Desarrollo", "No se forzaron patrones: no se usó Abstract Factory porque no hay familias de productos, y la Facade se limitó a un caso de uso. Cada patrón responde a uno de los seis problemas."],
    ["Lava Flow", "Desarrollo", "No hay código muerto ni comentado; los fragmentos \"antes\" solo existen en este informe. Las 35 pruebas cubren todas las clases del dominio."],
    ["Singleton abusado (variable global)", "Desarrollo", "El generador de ids se inyecta como `Supplier<String>`; ninguna clase de negocio llama a `getInstancia()`."],
    ["Vendor Lock-In", "Arquitectura", "Los adaptadores aíslan a Yape y Niubiz; cambiar de proveedor no afecta a `ServicioPago` ni a `Pedido`."],
    ["Analysis Paralysis / Death by Planning", "Organizacional", "Se trabajó por etapas cortas y verificables (modelo, creacionales, estructurales, comportamiento, GRASP, UML), cada una cerrada con pruebas y un commit en el repositorio."],
    ["Smoke and Mirrors", "Organizacional", "La demo no simula resultados: ejecuta el código real y su comportamiento está respaldado por pruebas automatizadas."],
], [2300, 1400, 5660], "Antipatrones de desarrollo y organizacionales considerados")

# =============================================================================== 5. CONCLUSIONES
d.h1("5. Conclusiones y Lecciones Aprendidas")
d.h2("5.1. Resultados y Logros")
d.vinetas([
    "Se resolvieron los seis problemas planteados con nueve patrones GoF (tres por categoría), cada uno justificado por un problema concreto y ubicado en su propio paquete.",
    "Los principios SOLID se reflejan en la estructura: un descuento, un extra, una pasarela o un observador nuevo se agregan sin modificar clases existentes, y todas las dependencias se inyectan por constructor.",
    "Los patrones GRASP organizan las responsabilidades: un Controlador que solo delega, Expertos que calculan con su propia información y Fabricaciones Puras que mantienen limpio el dominio.",
    "La solución es funcional y verificable: compila con Maven Wrapper, la demo recorre los ocho escenarios y las 35 pruebas JUnit pasan (`mvnw test`: Tests run: 35, Failures: 0, Errors: 0).",
])
d.tabla(["Clase de prueba", "Pruebas", "Qué verifica"], [
    ["`ProductoFactoryTest`", "3", "Tipo concreto por fábrica, uso por la abstracción, variante inexistente"],
    ["`SingletonYBuilderTest`", "4", "Misma instancia, ids únicos con 8 hilos, valores por defecto del Builder"],
    ["`DecoratorTest`", "3", "Precio acumulado, descripción en orden, sustitución en el pedido (LSP)"],
    ["`AdapterTest`", "4", "Uso uniforme, traducción de excepción y de códigos de rechazo"],
    ["`StrategyTest`", "5", "Cada estrategia, mínimo de cupón, franja horaria, cambio en tiempo de ejecución"],
    ["`StateTest`", "7", "Flujo delivery y recojo, transiciones inválidas, estados finales, contrato (LSP)"],
    ["`ObserverTest`", "3", "Notificación a todos, desuscripción, reacción selectiva de cada observador"],
    ["`PedidoControllerTest`", "4", "Flujo completo con dobles de prueba, pago rechazado, Facade"],
    ["`PedidoTest`", "2", "Experto (importe y subtotal) y validación de cantidad"],
], [2700, 900, 5760], "Pruebas automatizadas (35 en total, todas aprobadas)")

d.h2("5.2. Retos de Diseño")
d.vinetas([
    "**Dependencia mutua entre Pedido y sus estados.** El patrón State requiere que el estado consulte al contexto (¿está pagado?, ¿es delivery?). Se resolvió pasando el `Pedido` como parámetro y haciendo que los estados devuelvan el siguiente estado en lugar de modificar el contexto; así `Pedido` controla el cambio y la notificación en un solo punto.",
    "**Dónde validar el pago.** Validar en la pasarela duplicaba reglas en cada adaptador. Se ubicó en `ServicioPago` (antes de llamar a la pasarela) y en `Pedido.registrarPago` (regla del dominio), y el State define en qué estado se admite.",
    "**Probar código que depende de la hora.** El happy hour dependía del reloj real. Inyectar un `Clock` permitió pruebas deterministas y una demo repetible.",
    "**No abusar de los patrones.** La tentación era usar un patrón en cada clase (Golden Hammer). Se aplicó cada uno solo donde resolvía un problema real, y se descartó Abstract Factory.",
    "**Dinero exacto.** Usar `double` producía errores de redondeo; se usó `BigDecimal` con escala y redondeo centralizados en `Montos`.",
])

d.h2("5.3. Consideraciones Futuras")
d.vinetas([
    "Implementar `RepositorioPedidos` con JPA y una base de datos real, sin cambiar el controlador (DIP).",
    "Exponer `PedidoController` como API REST (Spring Boot) para una app móvil.",
    "Agregar un reembolso automático al cancelar un pedido pagado, mediante un observador nuevo.",
    "Usar **Command** para registrar y deshacer acciones del cajero, y **Chain of Responsibility** para validar pedidos (stock, zona de reparto, monto mínimo).",
    "Notificar de forma asíncrona (cola de mensajes) para que un observador lento no retrase el cambio de estado.",
])

# =============================================================================== 6. REFERENCIAS
d.h1("6. Referencias")
for ref in [
    "Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley.",
    "Brown, W. J., Malveau, R. C., McCormick, H. W., & Mowbray, T. J. (1998). *AntiPatterns: Refactoring software, architectures, and projects in crisis*. John Wiley & Sons.",
    "Freeman, E., & Robson, E. (2020). *Head first design patterns* (2.ª ed.). O'Reilly Media.",
    "Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.",
    "Larman, C. (2003). *UML y patrones: Una introducción al análisis y diseño orientado a objetos y al proceso unificado* (2.ª ed.). Pearson Educación.",
    "Martin, R. C. (2003). *Agile software development: Principles, patterns, and practices*. Prentice Hall.",
    "Martin, R. C. (2018). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.",
    "Shvets, A. (2019). *Dive into design patterns*. Refactoring.Guru.",
]:
    d.p(ref, "Referencia")

# =============================================================================== ANEXO
d.h1("Anexo A. Trazabilidad con la rúbrica", nueva_pagina=True)
d.p("La tabla relaciona cada criterio de la rúbrica (nivel \"Estándar Esperado\") con la sección del informe y "
    "las clases donde se cumple.")
d.tabla(["Criterio (Estándar Esperado)", "Dónde se cumple (sección del informe)", "Evidencia en el código"], [
    ["I. Patrones GoF de las tres categorías, aplicados y justificados de forma correcta y eficiente, con POO",
     "3.1 Creacionales, 3.2 Estructurales, 3.3 Comportamiento (patrón, justificación, UML y código); Tabla 3",
     "`creacional.*`, `estructural.decorator/adapter/facade`, `comportamiento.observer/strategy/state`"],
    ["II. Aplicación consciente de SOLID (SRP, OCP...)",
     "2.1 (OCP, SRP y DIP con código; LSP e ISP en Tabla 2)",
     "`EstrategiaDescuento`, `ServicioPago`, `PedidoController`, `ExtraDecorator`; marcas `[SOLID-*]`"],
    ["II. GRASP: alta cohesión y bajo acoplamiento",
     "2.2 (diagrama general), 4.1 (Tabla 4)",
     "Dependencias hacia interfaces; `EventoPedido`; `Consumer<String>` inyectado"],
    ["II. GRASP: Controlador",
     "4.1 Controlador y diagrama de secuencia",
     "`controlador.PedidoController`"],
    ["II. GRASP: Experto en información",
     "4.1 Experto en Información y Creador",
     "`LineaPedido.importe()`, `Pedido.subtotal()`, `Pedido.agregar()`"],
    ["III. Solución funcional que resuelve el problema",
     "1.2 Alcance, 5.1 Resultados (Tabla 6: 35 pruebas aprobadas)",
     "`app.Main` / `DemoConsola`; `src/test/java`"],
    ["III. Código limpio y uso apropiado de Java/POO",
     "1.3 Tecnología, fragmentos de las secciones 2 a 4",
     "Paquetes por responsabilidad, records, `BigDecimal`, inyección por constructor"],
    ["III. Antipatrones considerados y evitados",
     "4.2 (antes/después y Tabla 5, de desarrollo y organizacionales)",
     "`ProductoBase`, `EstadoBase`, `Montos`, `ConfiguracionRestaurante`"],
    ["IV. Exposición clara que liga patrones con el código",
     "Fragmentos de código por patrón; guion de exposición y diapositivas",
     "`docs/guion_exposicion.md`, `docs/presentacion.pptx`, demo numerada"],
    ["IV. Documentación y avances",
     "Este informe, diagramas UML y README",
     "`docs/uml/*.puml|png`, `README.md`, historial de commits por etapa en GitHub"],
], [2900, 3230, 3230], "Trazabilidad entre la rúbrica y el trabajo entregado")

# =============================================================================== CONSTRUIR
construir(
    plantilla=PLANTILLA,
    salida=SALIDA,
    campos={
        "Curso: ": "Diseño de Patrones",
        "Profesor: ": "Valdivia Eguiluz, Jeymi Melanie",
        "Ciclo: ": "VI",
        "Fecha de Entrega: ": "06/12/2026",
        "          Sección: ": "20106",
    },
    tarea="Trabajo Final",
    integrantes="Trabajo individual",
    url_repo=REPO,
    cuerpo=d,
)
print("Generado:", SALIDA)
