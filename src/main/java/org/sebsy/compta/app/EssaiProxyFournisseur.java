package org.sebsy.compta.app;

import org.hibernate.LazyInitializationException;
import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

public class EssaiProxyFournisseur {
    public static void main(String[] args) {
        try (var factory = Jpa.factory()) {
            var stats = factory.getStatistics();

            try (var em = factory.createEntityManager()) {
                var tx = em.getTransaction();
                tx.begin();
                try {
                    var article = em.find(Article.class, 1L);
                    var fournisseur = article.getFournisseur();
                    System.out.println("Classe : " + fournisseur.getClass().getName());

                    stats.clear();
                    var id = fournisseur.getId();
                    System.out.println("getId() = " + id + " | requêtes : "
                            + stats.getPrepareStatementCount());

                    stats.clear();
                    var nom = fournisseur.getNom();
                    System.out.println("getNom() = " + nom + " | requêtes : "
                            + stats.getPrepareStatementCount());

                    tx.commit();
                } finally {
                    if (tx.isActive()) tx.rollback();
                }
            }

            Article articleDetache;
            try (var em = factory.createEntityManager()) {
                var tx = em.getTransaction();
                tx.begin();
                try {
                    articleDetache = em.find(Article.class, 1L);
                    tx.commit();
                } finally {
                    if (tx.isActive()) tx.rollback();
                }
            }

            try {
                System.out.println("Nom après fermeture : "
                        + articleDetache.getFournisseur().getNom());
            } catch (LazyInitializationException e) {
                System.out.println("Exception après fermeture : " + e);
            }
        }
    }
}
