package org.sebsy.compta.domain;

import jakarta.persistence.*;
import org.junit.jupiter.api.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class IdentiteTest {
    private static EntityManagerFactory factory;
    private EntityManager em;

    @BeforeAll
    static void ouvrirFactory() {
        factory = new PersistenceConfiguration("identite-test")
                .managedClass(Fournisseur.class)
                .managedClass(Article.class)
                .managedClass(FournisseurParId.class)
                .property("jakarta.persistence.jdbc.url", System.getenv("DB_URL"))
                .property("jakarta.persistence.jdbc.user", System.getenv("DB_USER"))
                .property("jakarta.persistence.jdbc.password", System.getenv("DB_PASSWORD"))
                .property("hibernate.hbm2ddl.auto", "validate")
                .createEntityManagerFactory();
    }

    @BeforeEach
    void commencerTransaction() {
        em = factory.createEntityManager();
        em.getTransaction().begin();
    }

    @AfterEach
    void annulerTransaction() {
        if (em == null) return;
        try {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } finally {
            em.close();
        }
    }

    @AfterAll
    static void fermerFactory() {
        if (factory != null) factory.close();
    }

    @Test
    void leHashSetPerdLeFournisseurQuandSonIdEstAttribue() {
        var fournisseur = new FournisseurParId("Test-" + UUID.randomUUID(), "Paris");
        var fournisseurs = new HashSet<FournisseurParId>();

        fournisseurs.add(fournisseur);
        assertThat(fournisseurs.contains(fournisseur)).isTrue();

        em.persist(fournisseur);
        em.flush();

        assertThat(fournisseur.id).isNotNull();
        assertThat(fournisseurs).hasSize(1);
        assertThat(fournisseurs.contains(fournisseur)).isFalse();
    }

    @Test
    void leHashSetRetrouveLeFournisseurQuandSonNomResteLeMeme() {
        var adresse = new Adresse("12 rue du Test", "75001", "Paris");
        var fournisseur = new Fournisseur(null, "Test-" + UUID.randomUUID(), adresse);
        var fournisseurs = new HashSet<Fournisseur>();

        fournisseurs.add(fournisseur);
        assertThat(fournisseurs.contains(fournisseur)).isTrue();

        em.persist(fournisseur);
        em.flush();

        assertThat(fournisseur.getId()).isNotNull();
        assertThat(fournisseurs).hasSize(1);
        assertThat(fournisseurs.contains(fournisseur)).isTrue();
    }

    @Test
    void articleChargeEstEgalAuProxy() {
        Article article = em.find(Article.class, 1L);
        assertThat(article).isNotNull();

        try (EntityManager autreEm = factory.createEntityManager()) {
            var transaction = autreEm.getTransaction();
            transaction.begin();
            try {
                Article proxy = autreEm.getReference(Article.class, 1L);

                assertThat(proxy.getClass()).isNotEqualTo(Article.class);
                assertThat(article.equals(proxy))
                        .as("L'article 1 doit être égal à son proxy")
                        .isTrue();
            } finally {
                if (transaction.isActive()) transaction.rollback();
            }
        }
    }

    @Entity
    @Table(name = "fournisseur")
    public static class FournisseurParId {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 60, unique = true)
        private String nom;

        private String ville;

        protected FournisseurParId() {}

        FournisseurParId(String nom, String ville) {
            this.nom = nom;
            this.ville = ville;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            FournisseurParId autre = (FournisseurParId) obj;
            return Objects.equals(id, autre.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }
}
