package org.sebsy.compta.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 13, unique = true, updatable = false)
    private String ref;

    @Column(nullable = false, precision = 7, scale = 2)
    private BigDecimal prix;

    private String designation;
    private boolean actif;

    @Transient
    private BigDecimal prixTtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fou", nullable = false)
    private Fournisseur fournisseur;

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    public Article() {}

    public Article(Long id, String ref, BigDecimal prix, String designation, boolean actif) {
        this.id = id;
        this.ref = ref;
        this.prix = prix;
        this.designation = designation;
        this.actif = actif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }

    public BigDecimal getPrixTtc() {
        if (this.prix != null) {
            return this.prix.multiply(BigDecimal.valueOf(1.20)).setScale(2, RoundingMode.HALF_UP);
        }
        return null;
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Article autre)) return false;
        return ref != null && ref.equals(autre.getRef());
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hashCode(ref);
    }
}
