package com.isvane.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class StoreInventory extends PanacheEntityBase {

    @Id
    public Long id;

    public int storeDucks;
}
