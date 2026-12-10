package io.github.shuurei.bestioles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "species")
public class Species {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String commonName;

    @Column(nullable = false, length = 200)
    private String latinName;

    public Integer getId() {
        return id;
    }

    public String getLatinName() {
        return latinName;
    }

    public String getCommonName() {
        return commonName;
    }

    @Override
    public String toString() {
        return "Species[" + id + ", " + commonName + "]";
    }
}
