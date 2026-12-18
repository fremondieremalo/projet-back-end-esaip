package org.sebsy.compta.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bon")
public class Bon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false)
    private int numero;

    @Column(name = "date_cmde", updatable = false)
    private LocalDateTime dateCommande;

    private Integer delai;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Statut statut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_fou", nullable = false)
    private Fournisseur fournisseur;

    public Bon() {}

    public Bon(int numero, LocalDateTime dateCommande, Fournisseur fournisseur) {
        this.numero = numero;
        this.dateCommande = dateCommande;
        this.fournisseur = fournisseur;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public LocalDateTime getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDateTime dateCommande) { this.dateCommande = dateCommande; }

    public Integer getDelai() { return delai; }
    public void setDelai(Integer delai) { this.delai = delai; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Bon autre)) return false;
        return numero == autre.getNumero();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(numero);
    }
}
