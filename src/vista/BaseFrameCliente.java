package vista;

import modelo.Categorias;
import javax.swing.*;
import java.awt.*;

public class BaseFrameCliente extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    private VistaMenuPrincipal vistaMenuPrincipal;
    private VistaProductos vistaProductos;
    private VistaCarrito vistaCarrito;
    private VistaListaDeseados vistaListaDeseados;
    private VistaChatIA vistaChatIA;
    private VistaPedidosCliente vistaPedidosCliente;

    public BaseFrameCliente() {
        super("SuperCuricó - Tienda Online");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1180, 780);
        setLocationRelativeTo(null);

        vistaMenuPrincipal = new VistaMenuPrincipal(this);
        vistaProductos = new VistaProductos(this);
        vistaCarrito = new VistaCarrito(this);
        vistaListaDeseados = new VistaListaDeseados(this);
        vistaChatIA = new VistaChatIA(this);
        vistaPedidosCliente = new VistaPedidosCliente(this);

        root.add(vistaMenuPrincipal, "INICIO");
        root.add(vistaProductos, "PRODUCTOS");
        root.add(vistaCarrito, "CARRO");
        root.add(vistaListaDeseados, "DESEOS");
        root.add(vistaChatIA, "CHAT_IA");
        root.add(vistaPedidosCliente, "PEDIDOS");

        setContentPane(root);
        cardLayout.show(root, "INICIO");
    }

    public void mostrarVista(String vista) {
        if ("PRODUCTOS".equals(vista)) {
            vistaProductos.mostrarTodosLosProductos();
        } else if ("CARRO".equals(vista)) {
            vistaCarrito.actualizarCarrito();
        } else if ("DESEOS".equals(vista)) {
            vistaListaDeseados.actualizarVista();
        } else if ("PEDIDOS".equals(vista)){
            vistaPedidosCliente.actualizarVista();
        }
        cardLayout.show(root, vista);
    }

    public void mostrarProductosPorCategoria(Categorias cat) {
        vistaProductos.filtrarPorCategoria(cat);
        cardLayout.show(root, "PRODUCTOS");
    }

    public void mostrarMenuPrincipal() {
        cardLayout.show(root, "INICIO");
    }

    public void buscarProductosPorTexto(String query) {
        vistaProductos.buscarPorTexto(query);
        vistaProductos.setTextoBuscador(query);
        cardLayout.show(root, "PRODUCTOS");
    }

    public VistaProductos getVistaProductos() {
        return vistaProductos;
    }

    public VistaCarrito getVistaCarrito() {
        return vistaCarrito;
    }

    public VistaListaDeseados getVistaListaDeseados(){
        return vistaListaDeseados;
    }

    public VistaChatIA getVistaChatIA() {
        return vistaChatIA;
    }

    public VistaPedidosCliente getVistaPedidosCliente() {
        return vistaPedidosCliente;
    }
}