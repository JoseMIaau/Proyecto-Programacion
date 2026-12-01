import vista.BaseFrameCliente;
import red.Cliente;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainCliente {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            String ipServidor = JOptionPane.showInputDialog(
                    null,
                    "Ingrese la IP del Servidor Administrador (Ej: 192.168.1.100):",
                    "Conexión de Red",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (ipServidor == null || ipServidor.trim().isEmpty()) {
                ipServidor = "localhost";
            }

            BaseFrameCliente frame = new BaseFrameCliente();
            frame.setVisible(true);

            Cliente cliente = new Cliente(ipServidor.trim(), 65432);

            cliente.setOnStockUpdateCallback(() -> {
                frame.getVistaProductos().refrescarVistaActual();
                frame.getVistaCarrito().actualizarCarrito();
                frame.getVistaListaDeseados().actualizarVista();
            });
            cliente.setAlCambiarEstadoPedido((numPedido, estado) -> frame.getVistaPedidosCliente().actualizarVista());
            cliente.setAlCambiarTiempoReserva(ms -> frame.getVistaCarrito().reiniciarCuentaRegresiva());

            cliente.setAlCambiarConexion(estado -> {
                if (!"conectado".equals(estado)) {
                    JOptionPane.showMessageDialog(frame,
                            estado + "\nLos cambios no se enviarán al servidor. Reinicie la aplicación para reconectar.",
                            "Sin conexión", JOptionPane.ERROR_MESSAGE);
                }
            });
            cliente.conectar();
        });
    }
}