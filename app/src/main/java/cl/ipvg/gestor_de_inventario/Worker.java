
package cl.ipvg.gestor_de_inventario;

import java.io.Serializable;
import com.google.firebase.firestore.FirebaseFirestore;
public class Worker implements Serializable {
    private String first_name;
    private String second_name;
    private String city;
    private String region_province;
    private String country;
    private String run;
    private String address;
    private String phone;

    public Worker(String first_name, String second_name, String city, String region_province, String country, String run, String address, String phone){
        this.first_name = first_name;
        this.second_name = second_name;
        this.city = city;
        this.region_province = region_province;
        this.country = country;
        this.run = run;
        this.address = address;
        this.phone = phone;
    }

    public String get_first_name(){
        return first_name;
    }
    public String get_second_name(){
        return second_name;
    }
    public String get_city(){
        return city;
    }
    public String get_region(){
        return region_province;
    }
    public String get_country(){
        return country;
    }
    public String get_run(){
        return run;
    }
    public String get_address(){
        return address;
    }
    public String getPhone() { return phone; }

    public void set_first_name(){
        this.first_name = first_name;
    }
    public void set_second_name(){
        this.second_name = second_name;
    }
    public void set_city(){
        this.city = city;
    }
    public void set_region_province(){
        this.region_province = region_province;
    }
    public void set_country(){
        this.country = country;
    }
    public void set_run(){
        this.run = run;
    }
    public void set_address(){
        this.address = address;
    }

    public void setPhone(String phone){
        this.phone = phone;
    }
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    public void createWorker(Worker worker) {
        db.collection("workers")
                .document(worker.get_run())
                .set(worker)
                .addOnSuccessListener(aVoid -> {
                })
                .addOnFailureListener(e -> {
                });
    }

}
