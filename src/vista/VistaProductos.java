package vista;

import modelo.Categorias;
import modelo.Inventario;
import modelo.Producto;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.ArrayList;

public class VistaProductos extends JPanel {
    private final BaseFrameCliente frame;
    private final JPanel grid;
    private final JLabel headerTitle;
    private final JTextField searchField, precioMin, precioMax;
    private Categorias categoriaActual = null;

    public VistaProductos(BaseFrameCliente frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(EstilosUI.FONDO);

        searchField = new JTextField();
        precioMin = new JTextField(6);
        precioMax = new JTextField(6);
        headerTitle = new JLabel("Catálogo de Productos");

        add(createHeader(), BorderLayout.NORTH);
        add(createPanelFiltro(), BorderLayout.WEST);

        grid = new JPanel(new GridLayout(0, 4, 20, 20));
        grid.setBackground(EstilosUI.FONDO);
        grid.setBorder(new EmptyBorder(25, 45, 25, 45));

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        mostrarTodosLosProductos();
    }

    // --- FILTRADOS Y CARGA DE PRODUCTOS ---

    public void mostrarTodosLosProductos() {
        categoriaActual = null;
        headerTitle.setText("Todos los Productos");
        renderizarLista(Inventario.getInstancia().leerProductos());
    }

    public void filtrarPorCategoria(Categorias cat) {
        categoriaActual = cat;
        headerTitle.setText("Categoría: " + cat.name().replace("_", " "));
        renderizarLista(Inventario.getInstancia().filtrarPorCategoria(cat));
    }

    public void buscarPorTexto(String query) {
        headerTitle.setText("Resultados para: \"" + query + "\"");
        renderizarLista(Inventario.getInstancia().buscarPorNombre(query));
    }

    public void setTextoBuscador(String texto) {
        searchField.setText(texto);
        searchField.setForeground(Color.BLACK);
    }

    private void filtrarPorPrecio() {
        try {
            double minimo = 0;
            double maximo = Double.MAX_VALUE;

            if (!precioMin.getText().trim().isEmpty()) minimo = Double.parseDouble(precioMin.getText().trim());
            if (!precioMax.getText().trim().isEmpty()) maximo = Double.parseDouble(precioMax.getText().trim());

            if (minimo > maximo) {
                JOptionPane.showMessageDialog(this, "El precio mínimo no puede ser mayor al máximo.");
                return;
            }
            
            List<Producto> productos = Inventario.getInstancia().leerProductos();
            List<Producto> filtrados = new ArrayList<>();

            for (Producto producto : productos) {
                if (producto.getPrecio() >= minimo && producto.getPrecio() <= maximo) {
                    filtrados.add(producto);
                }
            }
            renderizarLista(filtrados);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese precios válidos.");
        }
    }

    private JPanel createPanelFiltro() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(EstilosUI.FONDO);
    panel.setPreferredSize(new Dimension(180, 0));
    panel.setBorder(new EmptyBorder(25, 15, 25, 15));
    JLabel titulo = new JLabel("Filtros");
    titulo.setFont(EstilosUI.FONT_BOLD);
    JLabel lblDesde = new JLabel("Desde $");
    JLabel lblHasta = new JLabel("Hasta $");
    precioMin.setMaximumSize(new Dimension(150, 30));
    precioMax.setMaximumSize(new Dimension(150, 30));
    JButton btnFiltrar = EstilosUI.roundedButton("Filtrar", EstilosUI.VERDE, EstilosUI.VERDE_CLARO);
    btnFiltrar.addActionListener(e -> filtrarPorPrecio());
    JButton btnAbarrotes = EstilosUI.roundedButton("Abarrotes", EstilosUI.VERDE_CLARO, EstilosUI.VERDE); 
    btnAbarrotes.addActionListener(e -> filtrarPorCategoria(Categorias.ABARROTES));
    JButton btnLacteos = EstilosUI.roundedButton("Lácteos", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnLacteos.addActionListener(e -> filtrarPorCategoria(Categorias.LACTEOS));
    JButton btnBebidas = EstilosUI.roundedButton("Bebidas", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnBebidas.addActionListener(e -> filtrarPorCategoria(Categorias.BEBIDAS));
    JButton btnPanaderia = EstilosUI.roundedButton("Panadería", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnPanaderia.addActionListener(e -> filtrarPorCategoria(Categorias.PANADERIA));
    JButton btnLimpieza = EstilosUI.roundedButton("Limpieza", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnLimpieza.addActionListener(e -> filtrarPorCategoria(Categorias.LIMPIEZA));
    JButton btnCarniceria = EstilosUI.roundedButton("Carnicería", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnCarniceria.addActionListener(e -> filtrarPorCategoria(Categorias.CARNICERIA));
    JButton btnFrutas_Y_Verduras = EstilosUI.roundedButton("Frutas y Verduras", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
    btnFrutas_Y_Verduras.addActionListener(e -> filtrarPorCategoria(Categorias.FRUTAS_Y_VERDURAS));


    
    titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblDesde.setAlignmentX(Component.LEFT_ALIGNMENT);
    lblHasta.setAlignmentX(Component.LEFT_ALIGNMENT);
    precioMin.setAlignmentX(Component.LEFT_ALIGNMENT);
    precioMax.setAlignmentX(Component.LEFT_ALIGNMENT);
    btnFiltrar.setAlignmentX(Component.CENTER_ALIGNMENT);
    
    JButton[] botones = {
    btnFiltrar,
    btnAbarrotes,
    btnLacteos,
    btnBebidas,
    btnPanaderia,
    btnLimpieza,
    btnCarniceria,
    btnFrutas_Y_Verduras
};

for (JButton boton : botones) {
    boton.setPreferredSize(new Dimension(150, 40));
    boton.setMaximumSize(new Dimension(150, 40));
    boton.setMinimumSize(new Dimension(150, 40));
    boton.setAlignmentX(Component.LEFT_ALIGNMENT);
}

    panel.add(titulo);
    panel.add(Box.createVerticalStrut(20));
    panel.add(lblDesde);
    panel.add(precioMin);
    panel.add(Box.createVerticalStrut(10));
    panel.add(lblHasta);
    panel.add(precioMax);
    panel.add(Box.createVerticalStrut(15));

    for (JButton boton : botones) {
        panel.add(boton);
        panel.add(Box.createVerticalStrut(10));
}

return panel;
}
        
    private void renderizarLista(List<Producto> lista) {
        grid.removeAll();
        if (lista.isEmpty()) {
            JLabel vacio = new JLabel("No se encontraron productos registrados.");
            vacio.setFont(EstilosUI.FONT_BOLD);
            grid.add(vacio);
        } else {
            for (Producto p : lista) {
                grid.add(createProductCard(p));
            }
        }
        grid.revalidate();
        grid.repaint();
    }
    
    public void refrescarVistaActual() {
        if (categoriaActual != null) {
            filtrarPorCategoria(categoriaActual);
        } else {
            mostrarTodosLosProductos();
        }
    }

    // --- CONSTRUCCION UI ---

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(EstilosUI.VERDE);
        header.setBorder(new EmptyBorder(12, 25, 12, 25));

        // Lado Izquierdo
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setOpaque(false);

        JButton btnVolver = EstilosUI.iconButton("☰");
        btnVolver.setToolTipText("Volver al Inicio");
        btnVolver.addActionListener(e -> frame.mostrarVista("INICIO"));
        left.add(btnVolver);

        headerTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerTitle.setForeground(Color.WHITE);
        left.add(headerTitle);
        header.add(left, BorderLayout.WEST);

        // Buscador Central
        String placeholder = "Buscar...";
        searchField.setText(placeholder);
        searchField.setFont(EstilosUI.FONT_NORMAL);
        searchField.setBorder(new CompoundBorder(new LineBorder(new Color(220, 220, 220), 1, true), new EmptyBorder(6, 12, 6, 12)));
        
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals(placeholder)) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(placeholder);
                    searchField.setForeground(Color.GRAY);
                    mostrarTodosLosProductos(); 
                }
            }
        });

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = searchField.getText().trim();
                if (texto.isEmpty() || texto.equals(placeholder)) {
                    mostrarTodosLosProductos();
                } else {
                    buscarPorTexto(texto);
                }
            }
        });

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(searchField, BorderLayout.CENTER);
        header.add(centro, BorderLayout.CENTER);

        // Carrito y deseados
        JButton btnPedidos = EstilosUI.iconButton("📦");
        btnPedidos.setToolTipText("Mis Pedidos");
        btnPedidos.addActionListener(e -> frame.mostrarVista("PEDIDOS"));


        JButton btnDeseos = EstilosUI.iconButton("❤️");
        btnDeseos.setToolTipText("Lista de Deseados");
        btnDeseos.addActionListener(e -> frame.mostrarVista("DESEOS"));

        JButton cart = EstilosUI.iconButton("🛒");
        cart.setToolTipText("Mi Carrito");
        cart.addActionListener(e -> frame.mostrarVista("CARRO"));

        JPanel panelDerecho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelDerecho.setOpaque(false);
        panelDerecho.add(btnPedidos);
        panelDerecho.add(btnDeseos);
        panelDerecho.add(cart);

        header.add(panelDerecho, BorderLayout.EAST);

        return header;
    }

    private JPanel createProductCard(Producto prod) {
        JPanel card = new JPanel();
        card.setBackground(EstilosUI.FONDO);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 230), 1, true), new EmptyBorder(12, 12, 12, 12)));

        JPanel boxColor = new JPanel(new BorderLayout());
        boxColor.setBackground(Color.WHITE);
        boxColor.setMaximumSize(new Dimension(140, 80));
        boxColor.setPreferredSize(new Dimension(140, 80));
        boxColor.setMinimumSize(new Dimension(140, 80));
        boxColor.setAlignmentX(Component.CENTER_ALIGNMENT);

        String ruta = prod.getRutaImagen();

        if (ruta != null && !ruta.isEmpty()) {
            ImageIcon icono = new ImageIcon(ruta);
            if (icono.getIconWidth() > 0 && icono.getIconHeight() > 0) {
                int anchoOriginal = icono.getIconWidth();
                int altoOriginal = icono.getIconHeight();
                double escala = Math.min(140.0 / anchoOriginal, 80.0 / altoOriginal);
                int ancho = Math.max(1, (int) (anchoOriginal * escala));
                int alto = Math.max(1, (int) (altoOriginal * escala));
                Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
                JLabel lblImagen = new JLabel(new ImageIcon(imagen));
                lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
                lblImagen.setVerticalAlignment(SwingConstants.CENTER);
                boxColor.add(lblImagen, BorderLayout.CENTER);
            }
        }

        JLabel nameLabel = new JLabel(prod.getNombre());
        nameLabel.setFont(EstilosUI.FONT_BOLD);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel priceLabel;
        if (prod.isEnOferta()) {
            priceLabel = new JLabel("<html><span style='color:gray;text-decoration:line-through;'>$"
                    + (int) prod.getPrecioBase() + "</span> <b style='color:#C62828;'>OFERTA $"
                    + (int) prod.getPrecio() + "</b></html>");
        } else {
            priceLabel = new JLabel("$" + (int) prod.getPrecio());
        }
        priceLabel.setFont(EstilosUI.FONT_NORMAL);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel stockLabel = new JLabel("Stock: " + prod.getStock());
        stockLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stockLabel.setForeground(Color.GRAY);
        stockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        panelAcciones.setOpaque(false);
        panelAcciones.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelAcciones.setMaximumSize(new Dimension(210, 38));

        JButton addBtn;
        if (prod.getStock() > 0) {
            addBtn = EstilosUI.roundedButton("Agregar", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
            addBtn.addActionListener(e -> showQuantityDialog(prod));
        } else {
            addBtn = EstilosUI.roundedButton("Avísame", new Color(255, 230, 120), new Color(180, 120, 0));
            addBtn.addActionListener(e -> marcarComoFavorito(prod, true));
        }

        boolean yaEsFav = Inventario.getInstancia().esFavorito(prod.getId());
        JButton favBtn = EstilosUI.roundedButton(
                yaEsFav ? "❤️" : "♡",
                yaEsFav ? new Color(255, 220, 225) : new Color(240, 240, 240),
                new Color(200, 35, 55)
        );
        favBtn.setToolTipText(yaEsFav ? "Quitar de favoritos" : "Guardar en lista de deseos");
        favBtn.addActionListener(e -> marcarComoFavorito(prod, false));

        panelAcciones.add(addBtn);
        panelAcciones.add(favBtn);

        card.add(boxColor);
        card.add(Box.createVerticalStrut(8));
        card.add(nameLabel);
        card.add(priceLabel);
        card.add(stockLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(panelAcciones);

        return card;
    }

    private void showQuantityDialog(Producto prod) {
        JDialog dialog = new JDialog(frame, "Agregar " + prod.getNombre(), true);
        dialog.setSize(420, 230);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(EstilosUI.VERDE);
        JLabel title = new JLabel(" Seleccionar cantidad para " + prod.getNombre());
        title.setForeground(Color.WHITE);
        title.setFont(EstilosUI.FONT_BOLD);
        title.setBorder(new EmptyBorder(8, 12, 8, 12));
        top.add(title, BorderLayout.CENTER);
        dialog.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(EstilosUI.FONDO);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setOpaque(false);

        JLabel lbl = new JLabel("Cantidad:");
        lbl.setFont(EstilosUI.FONT_BOLD);
        JTextField txtUnits = new JTextField("1", 4);
        txtUnits.setHorizontalAlignment(JTextField.CENTER);
        txtUnits.setEditable(true);
        
        JButton botonMenos = new JButton("-");
        JButton botonMas = new JButton("+");
        botonMenos.setPreferredSize(new Dimension(45, 32));
        botonMas.setPreferredSize(new Dimension(45, 32));
        botonMenos.setFocusPainted(false);
        botonMas.setFocusPainted(false);

        botonMenos.addActionListener(click -> {
            try {
                int cantidadActual = Integer.parseInt(txtUnits.getText().trim());
                if (cantidadActual > 1) {
                    cantidadActual--; 
                    txtUnits.setText(String.valueOf(cantidadActual));
                }
            } catch (NumberFormatException ex) { txtUnits.setText("1"); }
        });

        botonMas.addActionListener(click -> {
            try {
                int cantidadActual = Integer.parseInt(txtUnits.getText().trim());
                if (cantidadActual < prod.getStock()) {
                    cantidadActual++;
                    txtUnits.setText(String.valueOf(cantidadActual));
                } else {
                    JOptionPane.showMessageDialog(dialog, "No hay más stock", "Stock insuficiente", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) { txtUnits.setText("1"); }
        });

        row.add(lbl);
        row.add(botonMenos);
        row.add(txtUnits);
        row.add(botonMas);
        body.add(row);
        body.add(Box.createVerticalStrut(20));

        JButton btnConfirmar = EstilosUI.roundedButton("CONFIRMAR", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        btnConfirmar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConfirmar.addActionListener(e -> {
            try {
                String texto = txtUnits.getText().trim();
                if (texto.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Debe ingresar una cantidad.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int cant = Integer.parseInt(texto);
                if (cant <= 0) {
                    JOptionPane.showMessageDialog(dialog, "La cantidad debe ser mayor a 0.", "Cantidad Inválida", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                red.Cliente cl = red.Cliente.getInstancia();
                if (cl == null || !cl.estaConectado()) {
                    JOptionPane.showMessageDialog(dialog, "Sin conexión con el servidor. No se puede reservar stock.",
                            "Sin conexión", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (Inventario.getInstancia().agregarAlCarrito(prod, cant)) {
                    cl.enviarDatos(prod.getId(), "AGREGAR:" + cant);
                    frame.getVistaCarrito().reiniciarCuentaRegresiva();
                    JOptionPane.showMessageDialog(dialog, "¡" + prod.getNombre() + " agregado al carrito!");
                    dialog.dispose();
                    refrescarVistaActual();
                } else {
                    JOptionPane.showMessageDialog(dialog, "No se puede agregar: la cantidad supera el stock disponible ("
                            + prod.getStock() + ").", "Stock Insuficiente", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Por favor ingrese un número entero válido.", "Formato Inválido", JOptionPane.ERROR_MESSAGE);
                txtUnits.setText("1");
            }
        });

        body.add(btnConfirmar);
        dialog.add(body, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void marcarComoFavorito(Producto prod, boolean soloAgregar) {
        Inventario inv = Inventario.getInstancia();
        if (!inv.tieneClienteDeseosIdentificado()) {
            String id = JOptionPane.showInputDialog(
                    frame,
                    "Ingrese su RUN o nombre de usuario para guardar sus favoritos:",
                    "Identificación de Cliente",
                    JOptionPane.QUESTION_MESSAGE
            );
            if (id == null || id.trim().isEmpty()) return;
            inv.identificarClienteDeseos(id);
        }

        if (inv.esFavorito(prod.getId())) {
            if (soloAgregar) {
                JOptionPane.showMessageDialog(frame,
                        "Este producto ya está en tu lista de deseos. Te avisaremos cuando haya novedades.",
                        "Lista de Deseos", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            inv.quitarDeFavoritos(prod.getId());
            JOptionPane.showMessageDialog(frame,
                    "Se quitó '" + prod.getNombre() + "' de tu lista de deseos.",
                    "Lista de Deseos", JOptionPane.INFORMATION_MESSAGE);
        } else {
            inv.agregarAFavoritos(prod);
            String msg = prod.getStock() == 0
                    ? "¡Anotado! Te avisaremos cuando '" + prod.getNombre() + "' vuelva a tener stock o baje de precio."
                    : "¡Guardado! '" + prod.getNombre() + "' se añadió a tu lista de deseos.";
            JOptionPane.showMessageDialog(frame, msg, "Lista de Deseos", JOptionPane.INFORMATION_MESSAGE);
        }

        refrescarVistaActual();
        frame.getVistaListaDeseados().actualizarVista();
    }
}