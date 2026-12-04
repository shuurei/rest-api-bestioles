package io.github.shuurei.bestioles.model;

import jakarta.persistence.*;

@Entity
public class Species {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String commonName;

    @Column(nullable = false, length = 200)
    private String latinName;

    protected Species() {}
}
