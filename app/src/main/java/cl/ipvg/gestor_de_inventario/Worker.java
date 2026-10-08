
package cl.ipvg.gestor_de_inventario;

import java.io.Serializable;

public class Worker implements Serializable {
    private String first_name;
    private String second_name;
    private String city;
    private String region-province;
    private String country;
    private String run;
    private String address;

    public Worker(String first_name, String second_name, String city, String region-province, String country, String run, String address){
        this.first_name = first_name;
        this.second_name = second_name;
        this.city = city;
        this.region-province = region-province;
        this.country = country;
        this.run = run;
        this.address = address;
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
        return region-province;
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

    public set_first_name(){
        this.first_name = first_name;
    }
    public set_second_name(){
        this.second_name = second_name;
    }
    public set_city(){
        this.city = city;
    }
    public set_region_province(){
        this.region-province = region-province;
    }
    public set_country(){
        this.country = country;
    }
    public set_run(){
        this.run = run;
    }
    public set_address(){
        this.address = address;
    }
}
