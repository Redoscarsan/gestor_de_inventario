package cl.ipvg.gestor_de_inventario;

import java.io.Serializable;
import com.google.firebase.firestore.FirebaseFirestore;

public class Role implements Serializable {
    private String name_role;
    private String description;
    private int level_access;
    private String type;

    public Role(String name_role, String description, int level_access, String type){
        this.name_role = name_role;
        this.description = description;
        this.level_access = level_access;
        this.type = type;
    }

    public String get_role_name(){
        return name_role;
    }
    public String get_description(){
        return description;
    }
    public int get_level(){
        return level_access;
    }
    public String get_type(){
        return type;
    }

    public void set_name(){
        this.name_role = name_role;
    }
    public void set_description(){
        this.description = description;
    }
    public void set_level(){
        this.level_access = level_access;
    }
    public void set_type(){
        this.type = type;
    }
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    public void createRole(Role role) {
        db.collection("roles")
                .add(role)
                .addOnSuccessListener(documentReference -> {
                })
                .addOnFailureListener(e -> {
                });
    }

}
