package io.github.shuurei.bestioles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50, unique = true)
    private String label;

    protected Role() {
    }

    public Role(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return "Role[" + id + ", " + label + "]";
    }
}
