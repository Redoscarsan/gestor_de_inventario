package cl.ipvg.gestor_de_inventario;

public class Producto {
    private String nombre;
    private String codigo;
    private int stock;
    private String precio;

    public Producto(String nombre, String codigo, int stock, String precio) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.stock = stock;
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getStock() {
        return stock;
    }

    public String getPrecio() {
        return precio;
    }
}
