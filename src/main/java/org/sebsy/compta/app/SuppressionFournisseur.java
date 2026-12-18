package org.sebsy.compta.app;

import jakarta.persistence.EntityManager;
import org.hibernate.exception.ConstraintViolationException;
import org.sebsy.compta.domain.Adresse;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;
import java.util.UUID;

public class SuppressionFournisseur {
    public static void main(String[] args) {
        try {
            essayerSuppression("Fournisseur 1", false);
            essayerSuppression("Fournisseur de test", true);
        } finally {
            Jpa.close();
        }
    }

    private static void essayerSuppression(String libelle, boolean creerPourLeTest) {
        try (var em = Jpa.factory().createEntityManager()) {
            var tx = em.getTransaction();
            tx.begin();
            try {
                Long id = creerPourLeTest ? creerFournisseurAvecDeuxArticles(em) : 1L;
                var fournisseur = em.find(Fournisseur.class, id);
                if (fournisseur == null) {
                    throw new IllegalStateException("Fournisseur introuvable : " + id);
                }

                System.out.println("Tentative : " + libelle);
                try {
                    em.remove(fournisseur);
                    em.flush();
                    System.out.println(libelle + " : suppression acceptée");
                } catch (ConstraintViolationException e) {
                    System.out.println(libelle + " : suppression refusée par MariaDB");
                    System.out.println("Message SQL : " + e.getSQLException().getMessage());
                }
            } finally {
                if (tx.isActive()) tx.rollback();
            }
        }
    }

    private static Long creerFournisseurAvecDeuxArticles(EntityManager em) {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        var adresse = new Adresse("12 rue du Test", "75001", "Paris");
        var fournisseur = new Fournisseur(null, "Test suppression " + suffixe, adresse);
        em.persist(fournisseur);

        for (int i = 1; i <= 2; i++) {
            var article = new Article(null, "Q" + i + "-" + suffixe,
                    new BigDecimal("12.50"), "Article de test " + i, true);
            fournisseur.ajouterArticle(article);
            em.persist(article);
        }

        em.flush();
        Long id = fournisseur.getId();
        em.clear();
        return id;
    }
}
