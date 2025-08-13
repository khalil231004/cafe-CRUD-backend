package org.acme.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.acme.ItemPesanan;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Pesanan extends PanacheEntity {
    public Integer noMeja;
    public String pelanggan;
    public String status = "aktif";
    public LocalDateTime waktu = LocalDateTime.now();

    @OneToMany(mappedBy = "pesanan", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<ItemPesanan> items = new ArrayList<>(); // Inisialisasi list

    public void addItem(ItemPesanan item) {
        items.add(item);
        item.pesanan = this;
    }
}