package cl.ipvg.gestor_de_inventario;

import java.io.Serializable;

public class ItemCarrito implements Serializable {
    private Producto producto;
    private int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public long getSubtotalCalculado() {
        if (producto == null || producto.getPrice() == null) return 0;
        try {
            String precioLimpio = producto.getPrice().replace("$", "").replace(".", "").trim();
            long precioValor = Long.parseLong(precioLimpio);
            return precioValor * cantidad;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
