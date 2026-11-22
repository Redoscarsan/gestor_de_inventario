package cl.ipvg.gestor_de_inventario;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class InventarioRepositorio {

    private static InventarioRepositorio instancia;
    private final List<Producto> productos;
    private final CollectionReference productosRef;

    // Interfaces para notificar a la Activity/Fragment cuando Firestore responda
    public interface OnProductosCargadosListener {
        void onExito(List<Producto> listaProductos);
        void onError(Exception e);
    }

    public interface OnOperacionListener {
        void onCompletado();
        void onError(Exception e);
    }

    private InventarioRepositorio() {
        productos = new ArrayList<>();
        productosRef = FirebaseFirestore.getInstance().collection("productos");
    }

    public static synchronized InventarioRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new InventarioRepositorio();
        }
        return instancia;
    }

    public void obtenerTodos(OnProductosCargadosListener listener) {
        productosRef.get()
                .addOnSuccessListener(querySnapshot -> {
                    productos.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Producto p = doc.toObject(Producto.class);
                        productos.add(p);
                    }
                    if (listener != null) {
                        listener.onExito(new ArrayList<>(productos));
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) {
                        listener.onError(e);
                    }
                });
    }

    public Producto obtenerPorCodigo(String codigo) {
        if (codigo == null) return null;
        for (Producto p : productos) {
            if (p.getCode() != null && p.getCode().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    public void agregarProducto(Producto nuevo, OnOperacionListener listener) {
        if (nuevo == null) return;

        productosRef.add(nuevo)
                .addOnSuccessListener(documentReference -> {
                    productos.add(0, nuevo);
                    if (listener != null) listener.onCompletado();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void actualizarProducto(String codigo, int nuevoStock, String nuevoPrecio, OnOperacionListener listener) {
        if (codigo == null) return;
        boolean nuevoEstado = nuevoStock > 0;

        productosRef.whereEqualTo("code", codigo).get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        if (nuevoPrecio != null && !nuevoPrecio.trim().isEmpty()) {
                            doc.getReference().update(
                                    "stock", nuevoStock,
                                    "state", nuevoEstado,
                                    "price", nuevoPrecio
                            );
                        } else {
                            doc.getReference().update(
                                    "stock", nuevoStock,
                                    "state", nuevoEstado
                            );
                        }
                    }
                    Producto local = obtenerPorCodigo(codigo);
                    if (local != null) {
                        local.setStock(nuevoStock);
                        local.setState(nuevoEstado);
                        if (nuevoPrecio != null && !nuevoPrecio.trim().isEmpty()) {
                            local.setPrice(nuevoPrecio);
                        }
                    }
                    if (listener != null) listener.onCompletado();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void actualizarStock(String codigo, int nuevoStock, OnOperacionListener listener) {
        actualizarProducto(codigo, nuevoStock, null, listener);
    }

    public void eliminarProducto(String codigo, OnOperacionListener listener) {
        if (codigo == null) return;

        productosRef.whereEqualTo("code", codigo).get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        doc.getReference().delete();
                    }
                    for (int i = 0; i < productos.size(); i++) {
                        if (productos.get(i).getCode().equalsIgnoreCase(codigo)) {
                            productos.remove(i);
                            break;
                        }
                    }
                    if (listener != null) listener.onCompletado();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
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
