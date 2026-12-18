package org.sebsy.compta.domain;

import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.sebsy.compta.infra.Jpa;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class RelationsTest {

    @Test
    void leFournisseur1AQuatreArticles() {
        Jpa.factory().inTransaction(em -> {
            var fournisseur = em.find(Fournisseur.class, 1L);
            assertThat(fournisseur).isNotNull();
            assertThat(fournisseur.getArticles()).hasSize(4);
        });
    }

    @Test
    void lireLeNomDuFournisseurApresFermetureLeveUneException() {
        Article article = Jpa.factory().fromTransaction(em -> {
            var articleCharge = em.find(Article.class, 1L);
            assertThat(articleCharge).isNotNull();

            var fournisseur = articleCharge.getFournisseur();
            assertThat(fournisseur.getClass()).isNotEqualTo(Fournisseur.class);
            assertThat(org.hibernate.Hibernate.isInitialized(fournisseur)).isFalse();

            return articleCharge;
        });

        var erreur = catchThrowable(() -> article.getFournisseur().getNom());
        assertThat(erreur).isInstanceOf(org.hibernate.LazyInitializationException.class);
    }

    @Test
    void ajouterArticleEnregistreLeBonFournisseur() {
        try (var em = Jpa.factory().createEntityManager()) {
            var tx = em.getTransaction();
            tx.begin();
            try {
                var fournisseur = em.find(Fournisseur.class, 3L);
                assertThat(fournisseur).isNotNull();

                var article = new Article(null, "TP08-Q9", new BigDecimal("12.50"),
                        "Article de test", true);
                fournisseur.ajouterArticle(article);
                em.persist(article);
                em.flush();

                var id = article.getId();
                assertThat(id).isNotNull();
                em.clear();

                var articleRelu = em.find(Article.class, id);
                assertThat(articleRelu).isNotNull();
                assertThat(articleRelu.getFournisseur().getId()).isEqualTo(3L);

                em.remove(articleRelu);
                em.flush();
                tx.commit();
            } finally {
                if (tx.isActive()) tx.rollback();
            }
        }
    }

    @Test
    void ajouterUniquementDuCoteFournisseurNeRenseignePasLaCleEtrangere()
            throws ReflectiveOperationException {
        var factory = Jpa.factory();
        var stats = factory.getStatistics();

        try (var em = factory.createEntityManager()) {
            var tx = em.getTransaction();
            tx.begin();
            try {
                stats.clear();
                var fournisseur = em.find(Fournisseur.class, 3L);
                assertThat(fournisseur).isNotNull();
                assertThat(stats.getPrepareStatementCount()).isEqualTo(1L);

                var article = new Article(null, "TP08-Q8", new BigDecimal("12.50"),
                        "Article de test", true);

                var champ = Fournisseur.class.getDeclaredField("articles");
                champ.setAccessible(true);
                @SuppressWarnings("unchecked")
                var articles = (List<Article>) champ.get(fournisseur);
                articles.add(article);

                assertThat(article.getFournisseur()).isNull();
                var erreur = catchThrowable(() -> em.persist(article));
                System.out.println("Exception de persist : " + erreur);
                System.out.println("Requêtes préparées : " + stats.getPrepareStatementCount());

                assertThat(erreur).isInstanceOf(PropertyValueException.class);
                assertThat(((PropertyValueException) erreur).getPropertyName())
                        .isEqualTo("fournisseur");
                assertThat(stats.getPrepareStatementCount()).isEqualTo(1L);
            } finally {
                if (tx.isActive()) tx.rollback();
            }
        }
    }
}
