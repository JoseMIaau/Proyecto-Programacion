package vista;

import modelo.EstadoPedido;
import modelo.GestorPedidos;
import modelo.Pedido;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VistaPedidosCliente extends JPanel {
    private final BaseFrameCliente frame;
    private final JPanel panelPedidos;

    public VistaPedidosCliente(BaseFrameCliente frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(EstilosUI.FONDO);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstilosUI.VERDE);
        header.setBorder(new EmptyBorder(10, 25, 10, 25));

        JButton btnVolver = EstilosUI.iconButton("☰");
        btnVolver.setToolTipText("Volver al Inicio");
        btnVolver.addActionListener(e -> frame.mostrarVista("INICIO"));
        header.add(btnVolver, BorderLayout.WEST);

        JLabel title = new JLabel("📦 Seguimiento de Mis Pedidos", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.CENTER);

        JButton btnRefrescar = EstilosUI.roundedButton("Actualizar", EstilosUI.VERDE_CLARO, EstilosUI.VERDE);
        btnRefrescar.addActionListener(e -> actualizarVista());
        header.add(btnRefrescar, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        panelPedidos = new JPanel();
        panelPedidos.setLayout(new BoxLayout(panelPedidos, BoxLayout.Y_AXIS));
        panelPedidos.setBackground(EstilosUI.FONDO);
        panelPedidos.setBorder(new EmptyBorder(20, 40, 20, 40));

        JScrollPane scroll = new JScrollPane(panelPedidos);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        actualizarVista();
    }

    public void actualizarVista() {
        panelPedidos.removeAll();
        List<Pedido> pedidos = GestorPedidos.getInstancia().obtenerPedidos();

        if (pedidos.isEmpty()) {
            JLabel lblVacio = new JLabel("Aún no tienes pedidos realizados en esta sesión.");
            lblVacio.setFont(EstilosUI.FONT_BOLD);
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblVacio.setBorder(new EmptyBorder(50, 0, 0, 0));
            panelPedidos.add(lblVacio);
        } else {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (int i = pedidos.size() - 1; i >= 0; i--) {
                Pedido p = pedidos.get(i);
                panelPedidos.add(crearTarjetaPedido(p, fmt));
                panelPedidos.add(Box.createVerticalStrut(12));
            }
        }

        panelPedidos.revalidate();
        panelPedidos.repaint();
    }

    private JPanel crearTarjetaPedido(Pedido p, DateTimeFormatter fmt) {
        JPanel card = new JPanel(new BorderLayout(15, 5));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(900, 115));
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(215, 225, 215), 1, true),
                new EmptyBorder(12, 18, 12, 18)
        ));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblNum = new JLabel("Pedido N° " + p.getNumeroPedido() + "  •  " + p.getFechaCreacion().format(fmt));
        lblNum.setFont(EstilosUI.FONT_BOLD);

        JLabel lblCliente = new JLabel("Cliente: " + p.getCompra().getNombreCliente()
                + " (" + p.getCompra().getRunCliente() + ")  |  " + p.getCompra().getModalidadEntrega());
        lblCliente.setFont(EstilosUI.FONT_NORMAL);

        JLabel lblTotal = new JLabel("Total pagado: " + EstilosUI.formatearCLP(p.getCompra().getTotal())
                + " (" + p.getCompra().getDetalles().size() + " productos)");
        lblTotal.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTotal.setForeground(Color.DARK_GRAY);

        info.add(lblNum);
        info.add(Box.createVerticalStrut(4));
        info.add(lblCliente);
        info.add(Box.createVerticalStrut(4));
        info.add(lblTotal);

        JLabel badge = new JLabel(p.getEstado().name().replace("_", " "), SwingConstants.CENTER);
        badge.setFont(new Font("SansSerif", Font.BOLD, 14));
        badge.setOpaque(true);
        badge.setPreferredSize(new Dimension(170, 40));
        badge.setForeground(Color.WHITE);
        badge.setBackground(colorEstado(p.getEstado()));

        card.add(info, BorderLayout.CENTER);
        card.add(badge, BorderLayout.EAST);
        return card;
    }

    private Color colorEstado(EstadoPedido estado) {
        switch (estado) {
            case PENDIENTE: return new Color(217, 130, 43);
            case EN_PREPARACION: return new Color(41, 128, 185);
            case DESPACHADO: return new Color(142, 68, 173);
            case ENTREGADO: return new Color(46, 125, 50);
            case CANCELADO: return new Color(192, 57, 43);
            default: return Color.GRAY;
        }
    }
}