# Proyecto-Programacion — SuperCuricó (Hito 3)

## Descripción del Proyecto
Sistema de tienda online y gestión de supermercado (**SuperCuricó**) desarrollado íntegramente en **Java puro**, utilizando una arquitectura **Cliente-Servidor mediante Sockets TCP**. 

El proyecto extiende la base funcional del Hito 2 (catálogo, carrito concurrente, inventario y cálculo de totales) incorporando seis nuevas funcionalidades, incluyendo un **Asistente Virtual con IA** conectado directamente a la API REST de Gemini mediante `HttpURLConnection` y un parser JSON propio, sin utilizar librerías externas ni bases de datos de terceros (persistencia local en archivos CSV).

Video demo: https://www.youtube.com/watch?v=wshCa6qP0lg
---



## Equipo de Trabajo y Coevaluación

**Backend**
* `javiwisiddi` — Javiera Ortega
* `JoseMIaau` — José Maureira

**Frontend**
* `Straciastellarossa` — Antonia Medina
* `Mauricio-S-Rojas` — Mauricio Rojas

**Coevaluación**
* José Maureira: `7.0`
* Javiera Ortega: `6.9`
* Antonia Medina: `6.8`
* Mauricio Rojas: `6.7`

---

## Funcionalidades Implementadas (Hito 3)

1. **Asistente Virtual con API de Gemini (Cliente / Servidor):** Chat integrado en la tienda con contexto del inventario en tiempo real, historial conversacional de sesión (10 turnos), detección de productos recomendados `[ID:X]` con botones para agregar directamente al carrito y manejo de errores/timeouts sin bloquear la interfaz.
2. **Despacho y Cálculo de Costo de Envío (Cliente / Admin):** Selección entre *Retiro en tienda* ($0) y *Despacho a domicilio* por zonas de Curicó, tarifas y monto mínimo de envío gratis configurables por el administrador, cálculo de fecha estimada en días hábiles e inclusión del envío antes del IVA (19%).
3. **Descuentos, Cupones y Ofertas Temporales (Cliente / Admin):** Creación y validación de cupones (porcentaje o monto fijo) con fecha de vencimiento y límite de usos, además de ofertas temporales por producto o categoría sincronizadas en vivo por sockets.
4. **Seguimiento del Estado de Pedidos (Cliente / Admin):** Generación automática de pedidos con número único y flujo de estados (`PENDIENTE` → `EN_PREPARACION` → `DESPACHADO` → `ENTREGADO` o `CANCELADO`), notificaciones en tiempo real al cliente y restauración automática de stock al cancelar antes del despacho.
5. **Lista de Deseos y Aviso de Reposición (Cliente / Admin):** Identificación de clientes por RUN/usuario, suscripción a productos sin stock (*"Avísame"*), contador de clientes en espera en el panel administrador, alertas en vivo por reposición o rebaja de precio y traslado directo al carrito.
6. **Expiración de Carritos y Liberación Automática de Stock (Cliente / Admin):** Reserva temporal de stock configurable por el administrador (15 minutos por defecto), temporizador visual en el carrito, alerta de inactividad un minuto antes de vencer y liberación automática del stock al expirar o desconectarse.

---

## Arquitectura del Proyecto

* `IA`: Cliente HTTP nativo (`GeminiAPIClient`) para consultas a la API REST de Gemini con respaldo automático entre modelos.
* `modelo`: Lógica de dominio y reglas de negocio (`Inventario` Singleton, `GestorPedidos`, `Producto`, `Carrito`, `Compra`, `Cupon`, `Despacho`, `TarifaEnvio`, `ListaDeseos`, `Pedido`).
* `persistencia`: Serialización y recuperación en 8 archivos CSV (`GestorArchivo`: `inventario.csv`, `usuarios.csv`, `clientes.csv`, `compras.csv`, `deseos.csv`, `cupones.csv`, `tarifas.csv`, `pedidos.csv`).
* `red`: Comunicación Cliente-Servidor por sockets multihilo (`Servidor`, `Cliente`, `Protocolo` y parser propio `Json`).
* `vista`: Interfaces gráficas en Java Swing organizadas con `CardLayout` para administrador (`BaseFrameAdmin`) y clientes (`BaseFrameCliente`).

---

## Requisitos del Sistema

* **Java Development Kit (JDK):** Versión 17 o superior (desarrollado y probado en JDK 21).
* **Sistema Operativo:** Windows, Linux o macOS.
* **Dependencias:** Ninguna. El proyecto utiliza exclusivamente las librerías estándar de Java.
* **Conexión a Internet:** Requerida únicamente para las consultas al Asistente IA con Gemini.

---

## Configuración de la API Key de Gemini

Por seguridad, la clave de la API no está incluida en el código fuente ni en el repositorio (`.env` y `config.properties` están excluidos en `.gitignore`). Antes de iniciar el servidor, configura `GEMINI_API_KEY` mediante cualquiera de las siguientes opciones en la carpeta donde se ejecuta `ServidorAdmin.jar`:

1. **Archivo `.env`** en la raíz del proyecto:
   ```env
   GEMINI_API_KEY=tu_api_key_de_gemini

---

## Crear ejecutable en terminal

1. Compilar los paquetes en la carpeta bin
mkdir -p bin
javac -encoding UTF-8 -d bin src/IA/*.java src/modelo/*.java src/persistencia/*.java src/red/*.java src/vista/*.java src/*.java

2. Copiar recursos gráficos al classpath (banners y categorías)
cp -r src/imagenes bin/

3. Generar los ejecutables .jar
jar cfe ServidorAdmin.jar MainAdmin -C bin .
jar cfe AplicacionCliente.jar MainCliente -C bin .

## Instrucciones de ejecución

Para evitar errores de conexión ejecuta primero ServidorAdmin.jar

Para ejecutar el segundo abrer AplicacionCliente.jar, al abrirse aparecerá una ventana que solicitará la dirección IPv4, esta ip tiene que ser la misma de donde se ejecuta ServidorAdmin



