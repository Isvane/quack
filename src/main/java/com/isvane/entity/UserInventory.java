package com.isvane.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class UserInventory extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public String userId;

    public int ducks;
}
