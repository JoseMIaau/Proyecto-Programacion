package vista;

import red.Servidor;
import red.Servidor.ManejadorCliente;
import modelo.Inventario;
import modelo.Producto;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class VistaCarritosActivos extends JPanel {

    private final Servidor servidor;
    private final JPanel panelCarritos;
    private final Timer timer;
    private JButton btnAtras;

    public VistaCarritosActivos(Servidor servidor, BaseFrameAdmin frame) {
        this.servidor = servidor;

        setLayout(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Carritos Activos:");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        panelNorte.add(titulo, BorderLayout.WEST);

        JPanel panelConfig = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        long minActuales = Math.max(1, servidor.getTiempoExpiracionMs() / 60_000L);
        JTextField txtMinutos = new JTextField(String.valueOf(minActuales), 4);
        JButton btnGuardarTiempo = new JButton("Guardar expiración");

        btnGuardarTiempo.addActionListener(e -> {
            try {
                int mins = Integer.parseInt(txtMinutos.getText().trim());
                if (mins <= 0) {
                    JOptionPane.showMessageDialog(this, "Ingrese al menos 1 minuto.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long expMs = mins * 60_000L;
                long avisoMs = Math.min(60_000L, expMs / 2);
                servidor.configurarReserva(expMs, avisoMs);
                JOptionPane.showMessageDialog(this,
                        "Tiempo de expiración configurado en " + mins + " minuto(s).",
                        "Configuración guardada", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panelConfig.add(new JLabel("Expiración carrito (min):"));
        panelConfig.add(txtMinutos);
        panelConfig.add(btnGuardarTiempo);
        panelNorte.add(panelConfig, BorderLayout.EAST);

        add(panelNorte, BorderLayout.NORTH);

        panelCarritos = new JPanel();
        panelCarritos.setLayout(
            new BoxLayout(panelCarritos, BoxLayout.Y_AXIS)
        );
        add(new JScrollPane(panelCarritos), BorderLayout.CENTER);

        // Botón para volver
        JPanel pnlSur = new JPanel(new FlowLayout());
        btnAtras = new JButton("Volver");
        pnlSur.add(btnAtras);
        btnAtras.addActionListener(e -> frame.mostrarVista("ADMIN"));
        add(pnlSur, BorderLayout.SOUTH);

        timer = new Timer(1000, e -> actualizarCarritos());
        timer.start();
        actualizarCarritos();
    }

    public void actualizarCarritos() {

        panelCarritos.removeAll();

        for (ManejadorCliente cliente : servidor.getClientesActivos()) {
            Map<Integer, Integer> carrito = cliente.getMiCarrito();
            if (carrito.isEmpty()) {
                continue;
            }
            JLabel nombreCliente = new JLabel(
                cliente.getIdCliente() + ":"
            );
            nombreCliente.setFont(
                new Font("Arial", Font.BOLD, 16)
            );
            panelCarritos.add(nombreCliente);

            for (Map.Entry<Integer, Integer> item : carrito.entrySet()) {
                int idProducto = item.getKey();
                int cantidad = item.getValue();
                Producto producto = Inventario.getInstancia()
                        .buscarProducto(idProducto);

                if (producto != null) {
                    JLabel label = new JLabel(
                        producto.getNombre()
                        + "    |    "
                        + cantidad + " unidades"
                    );
                    panelCarritos.add(label);
                }
            }
            panelCarritos.add(Box.createVerticalStrut(15));
            panelCarritos.add(new JSeparator());
        }
        this.revalidate();
        this.repaint();
    }
}