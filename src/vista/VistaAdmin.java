package vista;

import modelo.Categorias;
import modelo.ClienteRegistrado;
import modelo.Compra;
import modelo.Cupon;
import modelo.DetalleCompra;
import modelo.Inventario;
import modelo.Producto;
import modelo.Pedido;
import modelo.GestorPedidos;
import modelo.EstadoPedido;
import modelo.TarifaEnvio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

public class VistaAdmin extends JPanel {

    private final BaseFrameAdmin frame;
    private final Inventario inventario;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private red.Servidor servidor;

    public VistaAdmin(BaseFrameAdmin frame) {
        this.frame = frame;
        this.inventario = Inventario.getInstancia();
        inicializarComponentes();
        poblarTabla();
    }

    public void setServidor(red.Servidor servidor) {
        this.servidor = servidor;
    }

    // --- INICIALIZACION UI ---
    private void inicializarComponentes() {
        setLayout(new BorderLayout(5, 5));

        String[] columnas = { "ID", "Nombre", "Precio", "Stock Total", "Stock Reservado", "Categoría", "Clientes Esperando" };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);

        JPanel panelLateral = new JPanel();
        panelLateral.setLayout(new GridLayout(11, 1, 10, 8));
        panelLateral.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));


        JButton btnAgregar = EstilosUI.roundedButton("Agregar Producto", EstilosUI.VERDE, EstilosUI.VERDE_CLARO);
        JButton btnModificar = EstilosUI.roundedButton("Modificar Producto", EstilosUI. VERDE, EstilosUI.VERDE_CLARO);
        JButton btnEstadisticas = EstilosUI.roundedButton("Estadísticas", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        JButton btnHistorial = EstilosUI.roundedButton("Gestion de Historial", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        JButton btnPedidos = EstilosUI.roundedButton("Gestionar Pedidos", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        JButton btnCarritosActivos = EstilosUI.roundedButton("Carritos Activos", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        JButton btnTarifas = EstilosUI.roundedButton("Configurar Envío", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        JButton btnCupones = EstilosUI.roundedButton("Gestion de cupones", EstilosUI.AMARILLO, Color.BLACK);
        JButton btnOfertas = EstilosUI.roundedButton("Ofertas Temporales", EstilosUI.AMARILLO, Color.BLACK);
        JButton btnEliminar = EstilosUI.roundedButton("Eliminar Producto", EstilosUI.ROJO, Color.WHITE);
        JButton btnVaciarInventario = EstilosUI.roundedButton("Vaciar Inventario", EstilosUI.ROJO, Color.WHITE);
        panelLateral.add(btnAgregar);
        panelLateral.add(btnModificar);
        panelLateral.add(btnEstadisticas);
        panelLateral.add(btnHistorial);
        panelLateral.add(btnPedidos);
        panelLateral.add(btnCarritosActivos);
        panelLateral.add(btnTarifas);
        panelLateral.add(btnCupones);
        panelLateral.add(btnOfertas);
        panelLateral.add(btnEliminar);
        panelLateral.add(btnVaciarInventario);


    JSplitPane division = new JSplitPane(
    JSplitPane.HORIZONTAL_SPLIT,
    panelLateral,
    new JScrollPane(tablaProductos)
);

        division.setResizeWeight(1.0 / 3.0);
        division.setDividerSize(5);
        add(division, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() ->
            division.setDividerLocation(1.0 / 3.0)
);
        // Listeners de botones
        btnAgregar.addActionListener(e -> frame.mostrarVista("AGREGAR"));
        btnModificar.addActionListener(e -> frame.mostrarVista("MODIFICAR"));
        btnEliminar.addActionListener(e -> eliminarProducto());     
        btnVaciarInventario.addActionListener(e -> vaciarInventario());
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());
        btnHistorial.addActionListener(e -> { mostrarHistorialClientes(); });
        btnPedidos.addActionListener(e -> mostrarPedidos());
        btnCarritosActivos.addActionListener(e -> {
            if (servidor != null) {
                frame.mostrarVista("CARROS");
            } else {
                JOptionPane.showMessageDialog(this, "El servidor no está activo. No se pueden mostrar los carritos activos.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        });
        btnTarifas.addActionListener(e -> configurarTarifasEnvio());
        btnCupones.addActionListener(e -> mostrarGestionCupones());
        btnOfertas.addActionListener(e -> mostrarGestionOfertas());
    }

    // --- ACCIONES DE TABLA E INVENTARIO ---

    public void poblarTabla() {
        modeloTabla.setRowCount(0);
        for (Producto p : inventario.leerProductos()) {
            int esperando = (servidor != null) ? servidor.contarClientesEsperando(p.getId()) : 0;
            String textoEsperando = esperando > 0 ? esperando + " cliente(s) esperando" : "0";
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), p.getReservado(), p.getCategoria(), textoEsperando
            });
        }
    }
    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla.", "Atención",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idProducto = Integer.parseInt(modeloTabla.getValueAt(fila, 0).toString());
        String nombreProducto = modeloTabla.getValueAt(fila, 1).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this, "¿Está seguro de eliminar el producto \"" + nombreProducto + "\"?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            if (inventario.eliminarProducto(idProducto)) {
                poblarTabla();
                JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.", "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el producto.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void vaciarInventario() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Estas seguro de que quieres vaciar todo el inventario?\nEsta acción no se puede deshacer",
                "Confirmacion de vaciado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (respuesta == JOptionPane.YES_OPTION) {
            if (inventario.vaciarInventario()) {
                poblarTabla();
                JOptionPane.showMessageDialog(this, "Inventario Vaciado Correctamente", "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void mostrarEstadisticas() {
        JComboBox<String> cmbCategoria = new JComboBox<>();
        cmbCategoria.addItem("INVENTARIO");
        for (Categorias categoria : Categorias.values()) {
            cmbCategoria.addItem(categoria.toString());
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Seleccione una categoría:"));
        panel.add(cmbCategoria);

        int resultado = JOptionPane.showConfirmDialog(
                this, panel, "Estadísticas de Productos",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado != JOptionPane.OK_OPTION)
            return;

        String seleccion = (String) cmbCategoria.getSelectedItem();

        if ("INVENTARIO".equals(seleccion)) {
            java.util.List<Producto> productos = inventario.leerProductos();
            int unidadesTotales = 0;
            for (Producto producto : productos) {
                unidadesTotales += producto.getStock();
            }

            double valorTotal = inventario.calculoValorTotalInventario();
            Producto menorStock = inventario.obtenerProductoPorMenorStockInventario();

            String mensaje = "RESUMEN DEL INVENTARIO\n------------------------------\n\n"
                    + "Cantidad de productos: " + productos.size() + "\n\n"
                    + "Unidades totales en stock: " + unidadesTotales + "\n\n"
                    + "Valor total del inventario: " + EstilosUI.formatearCLP(valorTotal) + "\n\n";

            if (menorStock != null) {
                mensaje += "Producto con menor stock:\n" + menorStock.getNombre() + "\nStock: "
                        + menorStock.getStock() + " unidades";
            } else {
                mensaje += "Producto con menor stock:\nNo existen productos en el inventario.";
            }

            JOptionPane.showMessageDialog(this, mensaje, "Resumen del Inventario",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Categorias categoriaSeleccionada = Categorias.valueOf(seleccion);
        double promedio = inventario.calcularPromedioPorCategoria(categoriaSeleccionada);
        Producto menorStock = inventario.obtenerProductoPorMenorStock(categoriaSeleccionada);

        String mensaje;
        if (menorStock == null) {
            mensaje = "No existen productos en la categoría " + categoriaSeleccionada + ".";
        } else {
            mensaje = "Categoría: " + categoriaSeleccionada + "\n\n"
                    + "Promedio de precios: " + EstilosUI.formatearCLP(promedio) + "\n\n"
                    + "Producto con menor stock: " + menorStock.getNombre() + "\n"
                    + "Stock: " + menorStock.getStock() + " unidades";
        }

        JOptionPane.showMessageDialog(this, mensaje, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarPedidos(){
        List<Pedido> pedidos = GestorPedidos.getInstancia().obtenerPedidos();
        if (pedidos.isEmpty()){
            JOptionPane.showMessageDialog(this, "No existen pedidos.");
            return;
        }
        String[] columnas = {
            "Pedido",
            "Cliente",
            "Total",
            "EsTado"
        };

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        for(Pedido pedido : pedidos){
            modelo.addRow(new Object[]{
                pedido.getNumeroPedido(), pedido.getCompra().getNombreCliente(), pedido.getCompra().getTotal(), pedido.getEstado()
            });
        }

        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        Object[] opciones = {
            "Avanzar Estado", "Cancelar", "Cerrar"
        };

        while (true){
            int opcion = JOptionPane.showOptionDialog(
                this,
                scroll,
                "Pedidos",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]
            );
            if (opcion == 2 || opcion == JOptionPane.CLOSED_OPTION){
                break;
            }
            int fila = tabla.getSelectedRow();
            if (fila == -1){
                JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un pedido."
                );
                continue;
            }
            int numeroPedido = Integer.parseInt(modelo.getValueAt(
                fila,
                0
                ).toString()
            );
            if (opcion == 0){
                boolean actualizado =
                GestorPedidos.getInstancia().avanzarEstado(numeroPedido);
                if (actualizado){
                    Pedido pedido = GestorPedidos.getInstancia().buscarPedido(numeroPedido);
                    modelo.setValueAt(
                        pedido.getEstado(),
                        fila,
                        3
                    );
                    if (servidor != null) {
                        servidor.notificarEstadoPedido(numeroPedido, pedido.getEstado().name());
                    }
                }
            }

            if (opcion == 1){
                boolean cancelado = GestorPedidos.getInstancia().cancelarPedido(numeroPedido);
                if (cancelado){
                    modelo.setValueAt(
                        EstadoPedido.CANCELADO,
                        fila,
                        3
                    );
                    poblarTabla();
                    Pedido pedidoCancelado = GestorPedidos.getInstancia().buscarPedido(numeroPedido);
                    if (servidor != null && pedidoCancelado != null) {
                        servidor.notificarEstadoPedido(numeroPedido, EstadoPedido.CANCELADO.name());
                        for (DetalleCompra det : pedidoCancelado.getCompra().getDetalles()) {
                            Producto prod = inventario.buscarProducto(det.getIdProducto());
                            if (prod != null) {
                                servidor.difundir(red.Protocolo.createJsonData(
                                        prod.getId(), red.Protocolo.STOCK + prod.getStock()));
                            }
                        }
                    }
                }
            }
        }
    }

    //Mostrar Clientes
    private void mostrarHistorialClientes() {
        List<ClienteRegistrado> clientes = inventario.obtenerClientesRegistrados();

        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Todavía no existen clientes registrados.",
                    "Historial de Clientes",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String[] columnas = {"RUN", "Nombre Completo"};

        DefaultTableModel modeloClientes = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        for (ClienteRegistrado cliente : clientes) {
            modeloClientes.addRow(new Object[]{
                    cliente.getRun(),
                    cliente.getNombre()
            });
        }

        JTable tablaClientes = new JTable(modeloClientes);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tablaClientes);
        scroll.setPreferredSize(new Dimension(620, 300));

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField txtBuscarRun = new JTextField();

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.add(new JLabel("Buscar por RUN:"), BorderLayout.WEST);
        panelBusqueda.add(txtBuscarRun, BorderLayout.CENTER);

        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        Object[] opciones = {"Ver Historial", "Cerrar"};

        while (true) {
            int opcion = JOptionPane.showOptionDialog(
                    this,
                    panel,
                    "Clientes Registrados",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (opcion != 0) {
                break;
            }

            String run = txtBuscarRun.getText().trim();

            if (run.isEmpty()) {
                int fila = tablaClientes.getSelectedRow();

                if (fila == -1) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Seleccione un cliente o ingrese su RUN.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    continue;
                }

                run = tablaClientes.getValueAt(fila, 0).toString();
            }

            ClienteRegistrado cliente = inventario.buscarClientePorRun(run);

            if (cliente == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "El Run ingresado no se encuentra ingresado",
                        "Cliente no encontrado",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            mostrarComprasCliente(cliente);
        }
    }

    //PARTE NUEVA - MOSTRAR COMPRAS DE UN CLIENTE
    private void mostrarComprasCliente(ClienteRegistrado cliente) {
        List<Compra> compras = inventario.buscarComprasPorRun(cliente.getRun());

        if (compras.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El cliente no tiene compras registradas.",
                    "Historial de Compras",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder historial = new StringBuilder();

        historial.append("CLIENTE: ").append(cliente.getNombre()).append("\n");
        historial.append("RUN: ").append(cliente.getRun()).append("\n");
        historial.append("====================================\n\n");

        int numeroCompra = 1;

        for (Compra compra : compras) {
            historial.append("COMPRA N° ").append(numeroCompra++).append("\n");
            historial.append("Fecha: ").append(compra.getFecha()).append("\n\n");

            for (DetalleCompra detalle : compra.getDetalles()) {
                historial.append("Producto: ")
                        .append(detalle.getNombreProducto()).append("\n");

                historial.append("Cantidad: ")
                        .append(detalle.getCantidad()).append("\n");

                historial.append("Precio unitario: ")
                        .append(EstilosUI.formatearCLP(detalle.getPrecioUnitario()))
                        .append("\n");

                historial.append("Subtotal producto: ")
                        .append(EstilosUI.formatearCLP(detalle.getSubtotal()))
                        .append("\n\n");
            }
            if (!compra.getCodigoCupon().isEmpty() || compra.getMontoDescuento() > 0) {
                historial.append("Cupón aplicado: ").append(compra.getCodigoCupon())
                        .append(" (-").append(EstilosUI.formatearCLP(compra.getMontoDescuento())).append(")\n");
            }
            historial.append("Modalidad de entrega: ").append(compra.getModalidadEntrega()).append("\n");
            if (!compra.getDireccionEntrega().isEmpty()) {
                historial.append("Dirección: ").append(compra.getDireccionEntrega()).append("\n");
            }
            historial.append("Costo de envío: ").append(EstilosUI.formatearCLP(compra.getCostoEnvio())).append("\n");
            historial.append("Subtotal: ")
                    .append(EstilosUI.formatearCLP(compra.getSubtotal()))
                    .append("\n");

            historial.append("IVA (19%): ")
                    .append(EstilosUI.formatearCLP(compra.getIva()))
                    .append("\n");

            historial.append("TOTAL: ")
                    .append(EstilosUI.formatearCLP(compra.getTotal()))
                    .append("\n");

            historial.append("------------------------------------\n\n");
        }

        JTextArea areaHistorial = new JTextArea(historial.toString());
        areaHistorial.setEditable(false);
        areaHistorial.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaHistorial.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(areaHistorial);
        scroll.setPreferredSize(new Dimension(650, 450));

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Historial de Compras - " + cliente.getNombre(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // --- TARIFAS DE ENVIO ---
    private void configurarTarifasEnvio() {
        String[] columnas = {"Zona", "Sector de Curicó", "Costo", "Días Hábiles"};

        DefaultTableModel modeloTarifas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<TarifaEnvio> tarifas = inventario.obtenerTarifasEnvio();
        for (TarifaEnvio t : tarifas) {
            modeloTarifas.addRow(new Object[]{
                t.getZona(),
                t.getDescripcion(),
                (int) t.getCosto(),
                t.getDiasHabiles()
            });
        }

        JTable tablaTarifas = new JTable(modeloTarifas);
        tablaTarifas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tablaTarifas);
        scroll.setPreferredSize(new Dimension(520, 180));

        JTextField txtMinimoGratis = new JTextField(String.valueOf((int) inventario.getMinimoEnvioGratis()), 10);
        JPanel panelMinimo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelMinimo.add(new JLabel("Envío gratis en compras desde:"));
        panelMinimo.add(txtMinimoGratis);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.add(panelMinimo, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);

        Object[] opciones = {"Editar zona", "Guardar mínimo gratis", "cerrar"};

        while (true) {
            int opcion = JOptionPane.showOptionDialog(
                    this,
                    panelPrincipal,
                    "Configuración de tarifas de envío - Curicó",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (opcion == 2 || opcion == JOptionPane.CLOSED_OPTION) {
                break;
            }

            if (opcion == 0) {
                int fila = tablaTarifas.getSelectedRow();
                if (fila == -1) {
                    JOptionPane.showMessageDialog(this, "Seleccione una zona de la tabla para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    continue;
                }

                int zona = Integer.parseInt(modeloTarifas.getValueAt(fila, 0).toString());
                String descActual = modeloTarifas.getValueAt(fila, 1).toString();
                String costoActual = modeloTarifas.getValueAt(fila, 2).toString();
                String diasActual = modeloTarifas.getValueAt(fila, 3).toString();

                JTextField txtDesc = new JTextField(descActual);
                JTextField txtCosto = new JTextField(costoActual);
                JTextField txtDias = new JTextField(diasActual);

                JPanel panelEditar = new JPanel(new GridLayout(3, 2, 8, 8));
                panelEditar.add(new JLabel("Descripción del sector:"));
                panelEditar.add(txtDesc);
                panelEditar.add(new JLabel("Nuevo costo:"));
                panelEditar.add(txtCosto);
                panelEditar.add(new JLabel("Días hábiles de entrega:"));
                panelEditar.add(txtDias);

                int confirmar = JOptionPane.showConfirmDialog(
                        this,
                        panelEditar,
                        "Editar zona " + zona,
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (confirmar == JOptionPane.OK_OPTION) {
                    try {
                        String nuevaDesc = txtDesc.getText().trim();
                        double nuevoCosto = Double.parseDouble(txtCosto.getText().trim());
                        int nuevosDias = Integer.parseInt(txtDias.getText().trim());

                        if (nuevaDesc.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "La descripción no puede estar vacía.", "Error", JOptionPane.ERROR_MESSAGE);
                            continue;
                        }
                        if (nuevoCosto < 0 || nuevosDias < 0) {
                            JOptionPane.showMessageDialog(this, "El costo y los días no pueden ser negativos.", "Error", JOptionPane.ERROR_MESSAGE);
                            continue;
                        }

                        if (inventario.actualizarTarifaEnvio(zona, nuevaDesc, nuevoCosto, nuevosDias)) {
                            modeloTarifas.setValueAt(nuevaDesc, fila, 1);
                            modeloTarifas.setValueAt((int) nuevoCosto, fila, 2);
                            modeloTarifas.setValueAt(nuevosDias, fila, 3);
                            JOptionPane.showMessageDialog(this, "Tarifa de zona " + zona + " actualizada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Ingrese números válidos para el costo y los días.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }

            if (opcion == 1) {
                try {
                    double nuevoMinimo = Double.parseDouble(txtMinimoGratis.getText().trim());
                    if (nuevoMinimo < 0) {
                        JOptionPane.showMessageDialog(this, "El monto mínimo no puede ser negativo.", "Error", JOptionPane.ERROR_MESSAGE);
                        continue;
                    }
                    if (inventario.setMinimoEnvioGratis(nuevoMinimo)) {
                        JOptionPane.showMessageDialog(this, "Monto mínimo de envío gratis actualizado a " + EstilosUI.formatearCLP(nuevoMinimo) + ".", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // muestra la ventana de administracion de cupones
    
   
private void mostrarGestionCupones() {

    JTextField txtCodigo = new JTextField();
    JComboBox<String> cmbTipo = new JComboBox<>(
        new String[]{"PORCENTAJE", "MONTO_FIJO"}
    );
    JTextField txtValor = new JTextField();
    JTextField txtVencimiento = new JTextField("Ejemplo: 31/12/2027");
    JTextField txtUsosMaximos = new JTextField();

    JPanel panel = new JPanel(new BorderLayout(10, 10));
    JPanel panelFormulario = new JPanel(new GridLayout(5, 2, 10, 10));

    panelFormulario.add(new JLabel("Código del cupón:"));
    panelFormulario.add(txtCodigo);

    panelFormulario.add(new JLabel("Tipo de descuento:"));
    panelFormulario.add(cmbTipo);

    panelFormulario.add(new JLabel("Valor del descuento:"));
    panelFormulario.add(txtValor);

    panelFormulario.add(new JLabel("Fecha de vencimiento (DD/MM/AAAA):"));
    panelFormulario.add(txtVencimiento);

    panelFormulario.add(new JLabel("Cantidad máxima de usos:"));
    panelFormulario.add(txtUsosMaximos);

    panel.add(panelFormulario, BorderLayout.NORTH);

    JButton btnVerCupones = new JButton("Ver Cupones Registrados");

    btnVerCupones.addActionListener(e -> mostrarTablaCupones());

    JPanel panelConsulta = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panelConsulta.add(new JLabel("Consultar cupones:"));
    panelConsulta.add(btnVerCupones);

    panel.add(panelConsulta, BorderLayout.SOUTH);

    int resultado = JOptionPane.showConfirmDialog(
        this,
        panel,
        "Crear Cupón",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (resultado != JOptionPane.OK_OPTION) {
        return;
    }

    try {
        String codigo = txtCodigo.getText().trim();

        Cupon.TipoDescuento tipo = Cupon.TipoDescuento.valueOf(
            (String) cmbTipo.getSelectedItem()
        );

        double valor = Double.parseDouble(txtValor.getText().trim());

        DateTimeFormatter formato = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

        LocalDate vencimiento = LocalDate.parse(
            txtVencimiento.getText().trim(), formato
        );

        int usosMaximos = Integer.parseInt(
            txtUsosMaximos.getText().trim()
        );

        Cupon cupon = new Cupon(
            codigo, tipo, valor, vencimiento, usosMaximos
        );

        if (inventario.crearCupon(cupon)) {
            JOptionPane.showMessageDialog(
                this,
                "Cupón creado correctamente.",
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE
            );

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Ya existe un cupón con ese código.",
                "Cupón duplicado",
                JOptionPane.WARNING_MESSAGE
            );
        }

    } catch (DateTimeParseException e) {
        JOptionPane.showMessageDialog(
            this,
            "Fecha inválida. Utilice el formato DD/MM/AAAA.",
            "Error de fecha",
            JOptionPane.ERROR_MESSAGE
        );

    } catch (IllegalArgumentException e) {
        JOptionPane.showMessageDialog(
            this,
            "Datos inválidos: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}


private void mostrarTablaCupones() {

    javax.swing.table.DefaultTableModel modeloTabla =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Código", "Tipo", "Valor", "Vencimiento", "Usos restantes", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    JTable tabla = new JTable(modeloTabla);
    tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

    Runnable actualizarTabla = () -> {
        modeloTabla.setRowCount(0);

        for (Cupon cupon : inventario.obtenerCupones()) {
            modeloTabla.addRow(new Object[]{
                cupon.getCodigo(),
                cupon.getTipo(),
                cupon.getValor(),
                cupon.getFechaVencimiento().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
                ),
                cupon.getUsosRestantes(),
                cupon.esValido() ? "Vigente" : "No vigente"
            });
        }
    };

    actualizarTabla.run();

    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setPreferredSize(new Dimension(750, 300));

    JButton btnEliminar = new JButton("Eliminar seleccionado");
    JButton btnCerrar = new JButton("Cerrar");

    JPanel panelBotones = new JPanel();
    panelBotones.add(btnEliminar);
    panelBotones.add(btnCerrar);

    JDialog dialog = new JDialog(
        javax.swing.SwingUtilities.getWindowAncestor(this),
        "Cupones registrados",
        java.awt.Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setLayout(new BorderLayout(10, 10));
    dialog.add(scroll, BorderLayout.CENTER);
    dialog.add(panelBotones, BorderLayout.SOUTH);

    btnEliminar.addActionListener(e -> {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                dialog,
                "Seleccione un cupón de la tabla.",
                "Aviso",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String codigo = modeloTabla.getValueAt(fila, 0).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
            dialog,
            "¿Está seguro de eliminar el cupón " + codigo + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion == JOptionPane.YES_OPTION) {

            if (inventario.eliminarCupon(codigo)) {
                actualizarTabla.run();

                JOptionPane.showMessageDialog(
                    dialog,
                    "Cupón eliminado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    });

    btnCerrar.addActionListener(e -> dialog.dispose());

    dialog.pack();
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
}

private void mostrarGestionOfertas() {
        String[] modos = {"Oferta por Producto", "Oferta por Categoría (%)", "Quitar Oferta de Producto", "Quitar Ofertas de Categoría"};
        JComboBox<String> cmbModo = new JComboBox<>(modos);
        JTextField txtIdProducto = new JTextField();
        JTextField txtValor = new JTextField();
        JComboBox<Categorias> cmbCat = new JComboBox<>(Categorias.values());

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Acción:"));
        panel.add(cmbModo);
        panel.add(new JLabel("ID Producto (si aplica):"));
        panel.add(txtIdProducto);
        panel.add(new JLabel("Categoría (si aplica):"));
        panel.add(cmbCat);
        panel.add(new JLabel("Precio oferta ($) o Descuento (%):"));
        panel.add(txtValor);

        int res = JOptionPane.showConfirmDialog(this, panel, "Gestión de Ofertas Temporales",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        int modo = cmbModo.getSelectedIndex();
        try {
            if (modo == 0) {
                int id = Integer.parseInt(txtIdProducto.getText().trim());
                double precioOferta = Double.parseDouble(txtValor.getText().trim());
                Producto p = inventario.buscarProducto(id);
                if (p == null) {
                    JOptionPane.showMessageDialog(this, "Producto no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                double anterior = p.getPrecio();
                if (inventario.aplicarOfertaProducto(id, precioOferta)) {
                    poblarTabla();
                    if (servidor != null) {
                        servidor.publicarCambioProducto(id, p.getNombre(), p.getStock(), p.getStock(), anterior, p.getPrecio());
                    }
                    JOptionPane.showMessageDialog(this, "Oferta aplicada a " + p.getNombre(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "El precio de oferta debe ser menor al precio base ($" + (int) p.getPrecioBase() + ").", "Error", JOptionPane.WARNING_MESSAGE);
                }
            } else if (modo == 1) {
                Categorias cat = (Categorias) cmbCat.getSelectedItem();
                double pct = Double.parseDouble(txtValor.getText().trim());
                java.util.Map<Integer, Double> preciosAnteriores = new java.util.HashMap<>();
                for (Producto p : inventario.filtrarPorCategoria(cat)) {
                    preciosAnteriores.put(p.getId(), p.getPrecio());
                }
                int cant = inventario.aplicarOfertaCategoria(cat, pct);
                if (cant > 0) {
                    poblarTabla();
                    if (servidor != null) {
                        for (Producto p : inventario.filtrarPorCategoria(cat)) {
                            double ant = preciosAnteriores.getOrDefault(p.getId(), p.getPrecio());
                            servidor.publicarCambioProducto(p.getId(), p.getNombre(), p.getStock(), p.getStock(), ant, p.getPrecio());
                        }
                    }
                    JOptionPane.showMessageDialog(this, "Oferta del " + (int) pct + "% aplicada a " + cant + " productos.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                }
            } else if (modo == 2) {
                int id = Integer.parseInt(txtIdProducto.getText().trim());
                Producto p = inventario.buscarProducto(id);
                if (p != null) {
                    double ant = p.getPrecio();
                    if (inventario.quitarOfertaProducto(id)) {
                        poblarTabla();
                        if (servidor != null) {
                            servidor.publicarCambioProducto(id, p.getNombre(), p.getStock(), p.getStock(), ant, p.getPrecio());
                        }
                        JOptionPane.showMessageDialog(this, "Oferta finalizada para " + p.getNombre(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } else if (modo == 3) {
                Categorias cat = (Categorias) cmbCat.getSelectedItem();
                java.util.Map<Integer, Double> preciosAnteriores = new java.util.HashMap<>();
                for (Producto p : inventario.filtrarPorCategoria(cat)) {
                    preciosAnteriores.put(p.getId(), p.getPrecio());
                }
                int cant = inventario.quitarOfertasCategoria(cat);
                poblarTabla();
                if (servidor != null) {
                    for (Producto p : inventario.filtrarPorCategoria(cat)) {
                        double ant = preciosAnteriores.getOrDefault(p.getId(), p.getPrecio());
                        servidor.publicarCambioProducto(p.getId(), p.getNombre(), p.getStock(), p.getStock(), ant, p.getPrecio());
                    }
                }
                JOptionPane.showMessageDialog(this, "Se quitaron las ofertas de " + cant + " productos.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
