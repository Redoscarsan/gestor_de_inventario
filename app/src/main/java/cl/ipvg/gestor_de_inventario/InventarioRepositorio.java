package cl.ipvg.gestor_de_inventario;

import java.util.ArrayList;
import java.util.List;

public class InventarioRepositorio {

    private static InventarioRepositorio instancia;
    private final List<Producto> productos;

    private InventarioRepositorio() {
        productos = new ArrayList<>();
        inicializarDatosMuestra();
    }

    public static synchronized InventarioRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new InventarioRepositorio();
        }
        return instancia;
    }

    private void inicializarDatosMuestra() {
        productos.add(new Producto("Producto A", "PRD-001", 24, "$ 12.990", true));
        productos.add(new Producto("Producto B", "PRD-002", 5, "$ 8.500", true));
        productos.add(new Producto("Producto C", "PRD-003", 2, "$ 15.000", true));
        productos.add(new Producto("Producto D", "PRD-004", 0, "$ 3.990", false));
        productos.add(new Producto("Producto E", "PRD-005", 18, "$ 22.990", true));
        productos.add(new Producto("Producto F", "PRD-006", 1, "$ 6.490", true));
        productos.add(new Producto("Producto G", "PRD-007", 42, "$ 1.500", true));
        productos.add(new Producto("Producto H", "PRD-008", 0, "$ 35.000", false));
    }

    public List<Producto> obtenerTodos() {
        return new ArrayList<>(productos);
    }

    public Producto obtenerPorCodigo(String codigo) {
        if (codigo == null) return null;
        for (Producto p : productos) {
            if (p.getCode().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    public void agregarProducto(Producto nuevo) {
        if (nuevo != null) {
            productos.add(0, nuevo);
        }
    }

    public void actualizarStock(String codigo, int nuevoStock) {
        if (codigo == null) return;
        for (Producto p : productos) {
            if (p.getCode().equalsIgnoreCase(codigo)) {
                p.setStock(nuevoStock);
                break;
            }
        }
    }

    public void eliminarProducto(String codigo) {
        if (codigo == null) return;
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getCode().equalsIgnoreCase(codigo)) {
                productos.remove(i);
                break;
            }
        }
    }

    public int contarTotal() {
        return productos.size();
    }

    public int contarStockCritico() {
        int contador = 0;
        for (Producto p : productos) {
            if (p.getStock() <= 3) {
                contador++;
            }
        }
        return contador;
    }
}
