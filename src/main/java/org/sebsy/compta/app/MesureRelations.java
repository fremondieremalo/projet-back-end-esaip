package org.sebsy.compta.app;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.infra.Jpa;

public class MesureRelations {
    public static void main(String[] args) {
        try (var factory = Jpa.factory()) {
            var stats = factory.getStatistics();
            if (!stats.isStatisticsEnabled()) {
                throw new IllegalStateException("Les statistiques Hibernate sont désactivées");
            }

            try (var em = factory.createEntityManager()) {
                stats.clear();
                em.find(Article.class, 1L);
                System.out.println("Article 1 : " + stats.getPrepareStatementCount()
                        + " requête(s)");
            }

            try (var em = factory.createEntityManager()) {
                stats.clear();
                var articles = em.createQuery("select a from Article a", Article.class)
                        .getResultList();
                System.out.println("Liste de " + articles.size() + " article(s) : "
                        + stats.getPrepareStatementCount() + " requête(s)");
            }
        }
    }
}
