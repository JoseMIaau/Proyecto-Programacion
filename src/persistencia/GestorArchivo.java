package persistencia;

import modelo.Producto;
import modelo.Categorias;
import modelo.ClienteRegistrado;
import modelo.Compra;
import modelo.DetalleCompra;
import modelo.Admin;
import modelo.Pedido;
import modelo.EstadoPedido;
import modelo.TarifaEnvio;
import java.time.LocalDateTime;
import modelo.Cupon;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.time.LocalDate;

//Se encarga de la lectura y escritura en archivos CSV.
public class GestorArchivo {
    private String rutaArchivo;
    private static final String separador = ",";

    public GestorArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    // ---  PRODUCTOS ---
    // Formato: id,nombre,precio,stock,categoria,rutaImagen
    public void guardarCatalogo(List<Producto> productos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (Producto p : productos) {
                String linea = p.getId() + separador +
                        p.getNombre() + separador +
                        p.getPrecio() + separador +
                        (p.getStock() + p.getReservado()) + separador +
                        p.getCategoria().name() + separador +
                        (p.getRutaImagen() != null ? p.getRutaImagen() : "") + separador +
                        p.getPrecioBase() + separador +
                        p.isEnOferta();
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar inventario: " + e.getMessage());
        }
    }

    public List<Producto> cargarCatalogo() {
        List<Producto> productos = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) return productos;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split(separador, -1);
                if (p.length >= 5) {
                    int id = Integer.parseInt(p[0].trim());
                    String nombre = p[1].trim();
                    double precio = Double.parseDouble(p[2].trim());
                    int stock = Integer.parseInt(p[3].trim());
                    Categorias categoria = Categorias.valueOf(p[4].trim().toUpperCase());
                    String rutaImg = (p.length > 5) ? p[5].trim() : "";
                    double precioBase = (p.length > 6 && !p[6].trim().isEmpty())
                            ? Double.parseDouble(p[6].trim()) : precio;
                    boolean enOferta = (p.length > 7) && Boolean.parseBoolean(p[7].trim());

                    productos.add(new Producto(id, nombre, precio, precioBase, enOferta, stock, categoria, rutaImg));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar inventario: " + e.getMessage());
        }
        return productos;
    }

    // ---  ADMINS ---
    //guarda en el archivo de usuarios a las cuentas de administradores, se usa collection porque hashmap retorna eso
    public void guardarAdmin(Collection<Admin> admins) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (Admin a : admins) {
                String linea = a.getUsuario() + separador + a.getContrasena();
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar admins: " + e.getMessage());
        }
    }
    //carga las credenciales de admin, se usa hashmap por su eficiencia
    public HashMap<String, Admin> cargarAdmins() {
        HashMap<String, Admin> admins = new HashMap<>();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) return admins;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split(separador);
                if (p.length >= 2) {
                    String user = p[0].trim();
                    String pass = p[1].trim();
                    admins.put(user, new Admin(user, pass));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar admins: " + e.getMessage());
        }
        return admins;
    }

    // ---  HISTORIAL CLIENTES ---
    public void guardarClientes(Collection<ClienteRegistrado> clientes) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (ClienteRegistrado cliente : clientes) {
                String linea = cliente.getRun() + "|" + cliente.getNombre();
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar clientes: " + e.getMessage());
        }
    }

    public List<ClienteRegistrado> cargarClientes() {
        List<ClienteRegistrado> clientes = new ArrayList<>();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) return clientes;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length == 2) {
                    clientes.add(new ClienteRegistrado(p[0].trim(), p[1].trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar clientes: " + e.getMessage());
        }
        return clientes;
    }

    // --- HISTORIAL DE COMPRAS ---
    public void guardarCompras(Collection<Compra> compras) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (Compra compra : compras) {
                StringBuilder linea = new StringBuilder();
                String modLimpia = compra.getModalidadEntrega().replace("|", " ").replace(";", ",");
                String dirLimpia = compra.getDireccionEntrega().replace("|", " ").replace(";", ",");
                String cupLimpio = compra.getCodigoCupon().replace("|", " ").replace(";", ",");

                linea.append(compra.getidCompra()).append("|")
                    .append(compra.getRunCliente()).append("|")
                    .append(compra.getNombreCliente()).append("|")
                    .append(compra.getFecha()).append("|")
                    .append(compra.getSubtotal()).append("|")
                    .append(compra.getIva()).append("|")
                    .append(compra.getTotal()).append("|")
                    .append("META:").append(modLimpia).append(";")
                    .append(dirLimpia).append(";")
                    .append(compra.getCostoEnvio()).append(";")
                    .append(cupLimpio).append(";")
                    .append(compra.getMontoDescuento());

                for (DetalleCompra detalle : compra.getDetalles()) {
                    linea.append("|")
                        .append(detalle.getIdProducto()).append(",")
                        .append(detalle.getNombreProducto()).append(",")
                        .append(detalle.getCantidad()).append(",")
                        .append(detalle.getPrecioUnitario()).append(",")
                        .append(detalle.getSubtotal());
                }

                bw.write(linea.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar compras: " + e.getMessage());
        }
    }

    public List<Compra> cargarCompras() {
        List<Compra> compras = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) return compras;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length < 8) continue;

                int idCompra = Integer.parseInt(p[0].trim());
                String run = p[1].trim();
                String nombre = p[2].trim();
                String fecha = p[3].trim();
                double subtotal = Double.parseDouble(p[4]);
                double iva = Double.parseDouble(p[5]);
                double total = Double.parseDouble(p[6]);

                String modalidad = "Retiro en tienda";
                String direccion = "";
                double costoEnvio = 0.0;
                String codigoCupon = "";
                double montoDescuento = 0.0;

                List<DetalleCompra> detalles = new ArrayList<>();

                for (int i = 7; i < p.length; i++) {
                    if (p[i].isEmpty()) continue;
                    if (p[i].startsWith("META:")) {
                        String[] meta = p[i].substring(5).split(";", -1);
                        if (meta.length >= 5) {
                            modalidad = meta[0];
                            direccion = meta[1];
                            costoEnvio = Double.parseDouble(meta[2]);
                            codigoCupon = meta[3];
                            montoDescuento = Double.parseDouble(meta[4]);
                        }
                        continue;
                    }
                    String[] d = p[i].split(",", -1);
                    if (d.length != 5) continue;

                    detalles.add(new DetalleCompra(
                            Integer.parseInt(d[0]),
                            d[1].trim(),
                            Double.parseDouble(d[2]),
                            Double.parseDouble(d[3]),
                            Double.parseDouble(d[4])
                    ));
                }

                compras.add(new Compra(idCompra, run, nombre, fecha, subtotal, iva, total, detalles,
                        codigoCupon, montoDescuento, modalidad, direccion, costoEnvio));
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar compras: " + e.getMessage());
        }
        return compras;
    }
    // --- LISTA DE DESEOS ---
    public void guardarDeseos(java.util.Map<String, List<Integer>> deseosPorCliente) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (java.util.Map.Entry<String, List<Integer>> entry : deseosPorCliente.entrySet()) {
                if (entry.getValue().isEmpty()) continue;
                StringBuilder sb = new StringBuilder();
                sb.append(entry.getKey()).append("|");
                for (int i = 0; i < entry.getValue().size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(entry.getValue().get(i));
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar lista de deseos: " + e.getMessage());
        }
    }

    public java.util.Map<String, List<Integer>> cargarDeseos() {
        java.util.Map<String, List<Integer>> mapa = new java.util.LinkedHashMap<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) return mapa;

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] p = linea.split("\\|", -1);
                if (p.length >= 2 && !p[0].trim().isEmpty()) {
                    String idCliente = p[0].trim();
                    List<Integer> ids = new ArrayList<>();
                    if (!p[1].trim().isEmpty()) {
                        for (String num : p[1].split(",")) {
                            ids.add(Integer.parseInt(num.trim()));
                        }
                    }
                    mapa.put(idCliente, ids);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar lista de deseos: " + e.getMessage());
        }
        return mapa;
    }

    // --- PEDIDOS ---
    public void guardarPedidos(Collection<Pedido> pedidos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (Pedido pedido : pedidos) {
                String linea = pedido.getNumeroPedido() + "|"
                        + pedido.getCompra().getidCompra() + "|"
                        + pedido.getIdCliente() + "|"
                        + pedido.getEstado().name() + "|"
                        + pedido.getFechaCreacion();

                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar pedidos: " + e.getMessage());
        }
    }

    public List<Pedido> cargarPedidos(List<Compra> compras) {
        List<Pedido> pedidos = new ArrayList<>();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            return pedidos;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] datos = linea.split("\\|", -1);
                if (datos.length != 5) {
                    continue;
                }
                try {
                    int numeroPedido = Integer.parseInt(datos[0].trim());
                    int idCompra = Integer.parseInt(datos[1].trim());
                    String idCliente = datos[2].trim();
                    EstadoPedido estado = EstadoPedido.valueOf(datos[3].trim());
                    LocalDateTime fechaCreacion = LocalDateTime.parse(datos[4].trim());

                    Compra compraEncontrada = null;
                    for (Compra compra : compras) {
                        if (compra.getidCompra() == idCompra) {
                            compraEncontrada = compra;
                            break;
                        }
                    }
                    if (compraEncontrada != null) {
                        Pedido pedido = new Pedido(numeroPedido, compraEncontrada, idCliente, estado, fechaCreacion);
                        pedidos.add(pedido);
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Pedido inválido: " + linea);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar pedidos: " + e.getMessage());
        }
        return pedidos;
    }

    // --- CUPONES ---
    public void guardarCupones(Collection<Cupon> cupones) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            for (Cupon cupon : cupones) {
                String linea = cupon.getCodigo() + separador
                        + cupon.getTipo().name() + separador
                        + cupon.getValor() + separador
                        + cupon.getFechaVencimiento() + separador
                        + cupon.getUsosMaximos() + separador
                        + cupon.getUsosRealizados();

                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar cupones: " + e.getMessage());
        }
    }

    public List<Cupon> cargarCupones() {
        List<Cupon> cupones = new ArrayList<>();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            return cupones;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] datos = linea.split(separador, -1);
                    if (datos.length != 6) {
                        continue;
                    }

                    String codigo = datos[0].trim();
                    Cupon.TipoDescuento tipo = Cupon.TipoDescuento.valueOf(datos[1].trim());
                    double valor = Double.parseDouble(datos[2].trim());
                    LocalDate fechaVencimiento = LocalDate.parse(datos[3].trim());
                    int usosMaximos = Integer.parseInt(datos[4].trim());
                    int usosRealizados = Integer.parseInt(datos[5].trim());

                    Cupon cupon = new Cupon(codigo, tipo, valor, fechaVencimiento, usosMaximos);
                    cupon.setUsosRealizados(usosRealizados);
                    cupones.add(cupon);
                } catch (IllegalArgumentException e) {
                    System.err.println("Cupon invalido: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar cupones: " + e.getMessage());
        }

        return cupones;
    }

    // --- TARIFAS DE ENVIO ---
    public void guardarTarifas(List<TarifaEnvio> tarifas, double minimoEnvioGratis) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            bw.write("MINIMO|" + minimoEnvioGratis);
            bw.newLine();

            for (TarifaEnvio t : tarifas) {
                String linea = t.getZona() + "|"
                        + t.getDescripcion() + "|"
                        + t.getCosto() + "|"
                        + t.getDiasHabiles();
                bw.write(linea);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error al guardar tarifas de envío: " + e.getMessage());
        }
    }

    public double cargarMinimoEnvioGratis(double valorPorDefecto) {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return valorPorDefecto;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String primeraLinea = br.readLine();
            if (primeraLinea != null && primeraLinea.startsWith("MINIMO|")) {
                String[] partes = primeraLinea.split("\\|", -1);
                if (partes.length >= 2) {
                    return Double.parseDouble(partes[1].trim());
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar mínimo de envío gratis: " + e.getMessage());
        }

        return valorPorDefecto;
    }

    public List<TarifaEnvio> cargarTarifas() {
        List<TarifaEnvio> tarifas = new ArrayList<>();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return tarifas;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty() || linea.startsWith("MINIMO|")) {
                    continue;
                }
                String[] p = linea.split("\\|", -1);
                if (p.length >= 4) {
                    int zona = Integer.parseInt(p[0].trim());
                    String descripcion = p[1].trim();
                    double costo = Double.parseDouble(p[2].trim());
                    int dias = Integer.parseInt(p[3].trim());
                    tarifas.add(new TarifaEnvio(zona, descripcion, costo, dias));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar tarifas de envío: " + e.getMessage());
        }

        return tarifas;
    }
}