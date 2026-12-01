package red;

import java.io.*;
import java.net.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import modelo.Inventario;
import modelo.Producto;

//Maneja la conexion socket desde la aplicacion del Cliente hacia el Servidor Admin.
public class Cliente {
    private static Cliente instancia;
    private final String host;
    private final int puerto;
    private volatile Socket socket;
    private volatile PrintWriter out;
    private volatile boolean conectado = false;

    private Runnable onStockUpdateCallback;
    private Consumer<String> alRecibirRespuestaIA;
    private Consumer<String> alCambiarConexion;
    private BiConsumer<String, String> mostradorAvisos = Cliente::avisoPorDefecto;

    private BiConsumer<Integer, String> alCambiarEstadoPedido;
    private Consumer<Long> alCambiarTiempoReserva;
    private volatile long tiempoReservaMs = 15 * 60_000L;

    public Cliente(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
        instancia = this;
    }

    public static Cliente getInstancia() { return instancia; }

    public void setOnStockUpdateCallback(Runnable callback) { this.onStockUpdateCallback = callback; }
    public void setAlRecibirRespuestaIA(Consumer<String> notificador) { this.alRecibirRespuestaIA = notificador; }
    public void setAlCambiarConexion(Consumer<String> listener) { this.alCambiarConexion = listener; }
    public void setMostradorAvisos(BiConsumer<String, String> mostrador) { this.mostradorAvisos = mostrador; }

    public void setAlCambiarEstadoPedido(BiConsumer<Integer, String> listener) { this.alCambiarEstadoPedido = listener; }
    public void setAlCambiarTiempoReserva(Consumer<Long> listener) { this.alCambiarTiempoReserva = listener; }
    public long getTiempoReservaMs() { return tiempoReservaMs; }

    public boolean estaConectado() { return conectado; }

    //Inicia un hilo secundario para escuchar mensajes del servidor sin que se congele la ventana.
    public void conectar() {
        Thread hilo = new Thread(() -> {
            String motivoCierre = null;
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, puerto), 5000); // no se queda colgado si la ip no responde
                socket = s;
                out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
                conectado = true;
                notificarConexion("conectado");

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        procesarLinea(line);
                    } catch (RuntimeException ex) {
                        System.err.println("[!] mensaje ignorado (" + ex + "): " + line);
                    }
                }
                motivoCierre = "El servidor cerró la conexión.";
            } catch (SocketTimeoutException e) {
                motivoCierre = "Tiempo de espera agotado al conectar con " + host + ":" + puerto + ".";
            } catch (IOException e) {
                motivoCierre = "No se pudo mantener la conexión con " + host + ":" + puerto + " (" + e.getMessage() + ").";
            } finally {
                conectado = false;
                out = null;
                if (socket != null && !socket.isClosed()) {
                    try {
                        socket.close();
                    } catch (IOException ignored) {}
                }
                socket = null;
                if (motivoCierre != null) notificarConexion(motivoCierre);
            }
        }, "cliente-socket");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void procesarLinea(String line) {
        String type = Protocolo.extractJsonField(line, "type");

        if (Protocolo.TYPE_DATA.equals(type)) {
            String sNumero = Protocolo.extractJsonField(line, "numero");
            String texto = Protocolo.extractJsonField(line, "texto");
            if (sNumero == null || texto == null) return;
            int idProd = Integer.parseInt(sNumero);

            if (texto.startsWith(Protocolo.STOCK)) {
                int nuevoStock = Integer.parseInt(texto.substring(Protocolo.STOCK.length()));
                enEdt(() -> {
                    Producto p = Inventario.getInstancia().buscarProducto(idProd);
                    if (p != null) { p.setStock(nuevoStock); refrescarVistas(); }
                });

            } else if (texto.startsWith(Protocolo.PRECIO)) {
                double nuevoPrecio = Double.parseDouble(texto.substring(Protocolo.PRECIO.length()));
                enEdt(() -> {
                    Producto p = Inventario.getInstancia().buscarProducto(idProd);
                    if (p != null) { p.setPrecio(nuevoPrecio); refrescarVistas(); }
                });

            } else if (texto.startsWith(Protocolo.RECHAZADO)) {
                // formato: RECHAZADO:<cantidad>:<motivo>
                String[] partes = texto.substring(Protocolo.RECHAZADO.length()).split(":", 2);
                int cant = Integer.parseInt(partes[0]);
                String motivo = partes.length > 1 ? partes[1] : "El servidor rechazó el producto.";
                enEdt(() -> {
                    Inventario.getInstancia().revertirAgregado(idProd, cant);
                    refrescarVistas();
                    mostradorAvisos.accept("No se pudo agregar", motivo);
                });

            } else if (texto.startsWith(Protocolo.OFERTA)) {
                String[] partes = texto.substring(Protocolo.OFERTA.length()).split(":", 2);
                double pBase = Double.parseDouble(partes[0]);
                boolean enOferta = partes.length > 1 && Boolean.parseBoolean(partes[1]);
                enEdt(() -> {
                    Producto p = Inventario.getInstancia().buscarProducto(idProd);
                    if (p != null) {
                        p.setEstadoOferta(pBase, enOferta);
                        refrescarVistas();
                    }
                });

            } else if (texto.startsWith(Protocolo.ESTADO_PEDIDO)) {
                String nuevoEstadoStr = texto.substring(Protocolo.ESTADO_PEDIDO.length()).trim();
                enEdt(() -> {
                    try {
                        modelo.EstadoPedido est = modelo.EstadoPedido.valueOf(nuevoEstadoStr);
                        modelo.GestorPedidos.getInstancia().actualizarEstadoDesdeServidor(idProd, est);
                    } catch (IllegalArgumentException ignored) {}
                    if (alCambiarEstadoPedido != null) {
                        alCambiarEstadoPedido.accept(idProd, nuevoEstadoStr);
                    }
                    mostradorAvisos.accept("Estado de Pedido",
                            "El pedido N° " + idProd + " cambió su estado a: " + nuevoEstadoStr.replace("_", " "));
                });

            } else if (texto.startsWith(Protocolo.CONFIG_RESERVA)) {
                long ms = Long.parseLong(texto.substring(Protocolo.CONFIG_RESERVA.length()).trim());
                tiempoReservaMs = ms;
                if (alCambiarTiempoReserva != null) {
                    enEdt(() -> alCambiarTiempoReserva.accept(ms));
                }
            
            }else if (texto.startsWith("ALERTA_CARRITO:")) {
                String mensaje = texto.substring(15);
                enEdt(() -> mostradorAvisos.accept("Aviso de Inactividad", mensaje));

            } else if (texto.startsWith("NOTIFICACION:")) {
                String mensaje = texto.substring(13);
                enEdt(() -> mostradorAvisos.accept("Nueva Notificación", mensaje));

            } else if (texto.startsWith("EXPIRADO:")) {
                String mensaje = texto.substring(9);
                enEdt(() -> {
                    Inventario.getInstancia().limpiarCarritoLocal();
                    refrescarVistas();
                    mostradorAvisos.accept("Carrito Expirado", mensaje);
                });

            } else if (texto.startsWith(Protocolo.RESPUESTA_IA)) {
                String resp = texto.substring(Protocolo.RESPUESTA_IA.length());
                if (alRecibirRespuestaIA != null) {
                    enEdt(() -> alRecibirRespuestaIA.accept(resp));
                }

            } else if (texto.startsWith(Protocolo.ERROR_IA)) {
                String err = texto.substring(Protocolo.ERROR_IA.length());
                if (alRecibirRespuestaIA != null) {
                    enEdt(() -> alRecibirRespuestaIA.accept("ERROR:" + err));
                }
            }
        }
    }

    private void refrescarVistas() {
        if (onStockUpdateCallback != null) onStockUpdateCallback.run();
    }

    private void notificarConexion(String estado) {
        if (alCambiarConexion != null) enEdt(() -> alCambiarConexion.accept(estado));
    }

    private static void enEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }

    private static void avisoPorDefecto(String titulo, String mensaje) {
        try {
            javax.swing.JOptionPane.showMessageDialog(null, mensaje, titulo, javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } catch (java.awt.HeadlessException e) {
            System.out.println("[AVISO] " + titulo + ": " + mensaje);
        }
    }

    public boolean enviarDatos(int numero, String texto) {
        PrintWriter w = out;
        if (w == null) return false;
        w.println(Protocolo.createJsonData(numero, texto));
        return !w.checkError();
    }
}