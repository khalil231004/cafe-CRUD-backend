package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
public class ItemPesanan extends PanacheEntity {
    @ManyToOne
    public org.acme.entity.Pesanan pesanan;

    @ManyToOne
    public Menu menu;

    public Integer qty;
}