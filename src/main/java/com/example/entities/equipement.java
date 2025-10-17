package com.example.entities;


import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "equipement")
public class equipement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable = false)
    private String nom;

    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    @Column(length = 500)
    private String description;

    // Relation ManyToMany avec Salle
    @ManyToMany(mappedBy = "equipement")
    private Set<salles> salles = new HashSet<>();

    // Constructeur par défaut requis par JPA
    public equipement() {
    }

    public equipement(String nom) {
        this.nom = nom;
    }

    public equipement(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<salles> getSalles() {
        return salles;
    }

    public void setSalles(Set<salles> salles) {
        this.salles = salles;
    }

    @Override
    public String toString() {
        return "equipement{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}