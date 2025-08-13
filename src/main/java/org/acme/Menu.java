package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import java.util.List;

@Entity
public class Menu extends PanacheEntity {
    public String name;
    public Integer harga;
    public String kategori;


    public static Menu findByName(String name) {
        return find("name", name).firstResult();
    }

    public static List<Menu> findByKategori(String kategori) {
        return list("kategori", kategori);
    }

    public static boolean deleteByName(String name) {
        return delete("name", name) > 0;
    }
}