package org.sebsy.compta.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import java.util.Objects;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name="fournisseur")
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60, unique = true)
    private String nom;
    @Embedded
    @AttributeOverride(name = "codePostal", column = @Column(name = "code_postal"))
    private Adresse adresse;

    @OneToMany(mappedBy = "fournisseur", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Article> articles = new ArrayList<>();

    public List<Article> getArticles() {
        return List.copyOf(articles);
    }

    public void ajouterArticle(Article article) {
        Objects.requireNonNull(article, "article");
        articles.add(article);
        article.setFournisseur(this);
    }

    protected Fournisseur() {
    }

    public Fournisseur(Long id, String nom, Adresse adresse) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public Adresse getAdresse() {
        return adresse;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fournisseur that = (Fournisseur) o;
        return Objects.equals(nom, that.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }
}
