package modelo;

public class Producto {
    private int id;
    private String nombre;
    private double precio;
    private double precioBase;
    private boolean enOferta;
    private int stock;
    private int reservado;
    private Categorias categoria;
    private String rutaImagen;

    public Producto(int id, String nombre, double precio, int stock, Categorias categoria, String rutaImagen) {
        this(id, nombre, precio, precio, false, stock, categoria, rutaImagen);
    }

    public Producto(int id, String nombre, double precio, double precioBase, boolean enOferta,
                    int stock, Categorias categoria, String rutaImagen) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.precioBase = precioBase > 0 ? precioBase : precio;
        this.enOferta = enOferta;
        this.stock = stock;
        this.reservado = 0;
        this.categoria = categoria;
        this.rutaImagen = rutaImagen;
    }

    //Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public double getPrecioBase() { return precioBase; }
    public boolean isEnOferta() { return enOferta; }
    public int getStock() { return stock; }
    public Categorias getCategoria() { return categoria; }
    public String getRutaImagen() { return rutaImagen; }
    public int getReservado() { return reservado; }
    public int getStockTotalReal() { return stock + reservado; }

    //Setters
    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecio(double precio) {
        this.precio = precio;
        if (!this.enOferta) {
            this.precioBase = precio;
        }
    }
    public void setEstadoOferta(double precioBase, boolean enOferta) {
        this.precioBase = precioBase;
        this.enOferta = enOferta;
    }

    public void setStock(int stock) { this.stock = stock; }
    public void setCategoria(Categorias categoria) { this.categoria = categoria; }
    public void setReservado(int reservado) { this.reservado = reservado; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }

    public void aplicarOferta(double precioOferta) {
        if (precioOferta >= 0 && precioOferta < this.precioBase) {
            this.precio = precioOferta;
            this.enOferta = true;
        }
    }

    public void quitarOferta() {
        if (this.enOferta) {
            this.precio = this.precioBase;
            this.enOferta = false;
        }
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " ($" + (int) precio + ") | Stock: " + stock + " | Cat: " + categoria;
    }
}