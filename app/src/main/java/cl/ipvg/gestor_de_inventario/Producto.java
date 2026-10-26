package cl.ipvg.gestor_de_inventario;

import java.io.Serializable;
import com.google.firebase.firestore.FirebaseFirestore;

public class Producto implements Serializable {
    private String name;
    private String code;
    private int stock;
    private String price;
    private boolean state;

    public Producto(String name, String code, int stock, String price, boolean state) {
        this.name = name;
        this.code = code;
        this.stock = stock;
        this.price = price;
        this.state = state;
    }

    public Producto(String name, String code, int stock, String price) {
        this(name, code, stock, price, true);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
       this.price = price;
    }

    public boolean getState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void createProducto(Producto producto) {
        db.collection("productos")
                .add(producto)
                .addOnSuccessListener(documentReference -> {
                })
                .addOnFailureListener(e -> {
                });
    }
}
