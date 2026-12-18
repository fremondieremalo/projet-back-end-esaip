TP3 :
Question 6 :
new BigDecimal(0.1) -> 0.1000000000000000055511151231257827021181583404541015625
BigDecimal.valueOf(0.1) -> 0.1
new BigDecimal("0.10") -> 0.10


Question 10 :
Lorsque l'on commente la ligne qui n'autorise pas l'autocommit dans la classe Tx, le programme refuse les requêtes. En effet, on ne connait pas toujours l'intention de chaque requête et on ne peut pas commit quelque chose sans vérifications.

Question 11 :
Itération de l'échec et message complet : HikariPool-1 - Connection is not available, request timed out after 2001ms (total=13, active=13, idle=0, waiting=0)
Délai avant échec : 2001ms, nous avions réglé à 2000
Rapport fuite : HikariCP écrit un avertissement au bout de 20 secondes pour leak dans les logs qu'une connexion a été prise mais pas libérée

TP5 :
Question 2 : createEntityManagerFactory retourne une instance de type : EntityManagerFactory, jakarta.persistence apporte la capacité à lier du java a une base de données
J'ai lancé le mvn dependency:tree -Dincludes=jakarta.persistence, voici les lignes importantes selon moi :
[INFO] org.sebsy:demo-data-access:jar:1.0.0-SNAPSHOT
[INFO] \- org.hibernate.orm:hibernate-core:jar:7.4.13.Final:compile
[INFO]    \- jakarta.persistence:jakarta.persistence-api:jar:3.2.0:compile
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  16.703 s
[INFO] Finished at: 2026-10-14T11:10:27+02:00
[INFO] ------------------------------------------------------------------------

Question 4 :
ExceptionInInitializerError: Unable to build Hibernate SessionFactory  [persistence unit: compta]: Schema validation: missing column [codePostal] in table [fournisseur]

Question 5 :
On corrige dans l'entité propriétaire (Fournisseur) car l'objet valeur (Adresse) est fait pour être réutilisable par d'autres entités, elles pourront donc mapper ces données sur des colonnes nommées différemment.

Question 6 :
La compilation fonctionne

Question 7 :
18/10/2026 10h36 -> je pense que hibernate va refuser de démarrer car integer en java est différent de bigint en SQL
résultat : cela a fonctionné : DEBUG org.hibernate.SQL - select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
                                Quincaillerie du Maine
                                Adresse complète ? false
                                
avec string a la place de int pour id cela ne fonctionne pas :
[ERROR] Failed to execute goal org.codehaus.mojo:exec-maven-plugin:3.6.4:java (default-cli) on project demo-data-access: An exception occurred while executing the Java class. null: ExceptionInInitializerError: Unable to build Hibernate SessionFactory  [persistence unit: compta]: Schema validation: wrong column type encountered in column [id] in table [article]; found [bigint (Types#BIGINT)], but expecting [varchar(255) (Types#VARCHAR)] -> [Help 1]


validate vérifie la compatibilité exacte des types JDBC, il tolère un type plus petit (Integer vers BIGINT), mais bloque les incompatibilités (String vers BIGINT)

la limite d'un Integer en java est d'environ 2,14 milliards. Si l'ID BIGINT en base de données dépasse cette valeur, l'application Java plantera pour dépassement de capacité

Question 8 :
j'ai changé le nom de la table fournisseur avec une erreur a fournisseurs :
[ERROR] Failed to execute goal org.codehaus.mojo:exec-maven-plugin:3.6.4:java (default-cli) on project demo-data-access: An exception occurred while executing the Java class. null: ExceptionInInitializerError: Unable to build Hibernate SessionFactory  [persistence unit: compta]: Schema validation: missing table [fournisseurs] -> [Help 1]

Question 9 : 
Oui l'application demarre
alter table if exists fournisseur modify column rue varchar(255)
Error executing DDL "alter table if exists fournisseur modify column code_postal varchar(255)" via JDBC [(conn=3427) ALTER command denied to user 'app'@'172.18.0.1' for table `compta`.`fournisseur`]
C'est la gestion stricte des droits sur la base de données. L'utilisateur app n'a pas les droits de modifier la structure, il ne peut faire que de la manipulation de données, ce qui empêche Hibernate de modifier la structure de la table.
Hibernate aurait modifié la structure reelle de la table en production pour l'adapter au code Java. C'est un risque qui peut provoquer des pertes de données ou la perte de colonnes utiles pour d'autrs

Question 10 :
DEBUG org.hibernate.SQL - select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
== : true
nb req exec q10 : 1

== renvoie true et 1 seule commande executée

Question 11 :
DEBUG org.hibernate.SQL - select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
DEBUG org.hibernate.SQL - select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
== : false
equals : true
nb req exec q11 : 2

== renvoie false, equals renvoie true et 2 commandes executées



TP 6
Question 2 :
Si l'on ne met pas transient, il va y avoir une erreur car JPA va mapper la valeur sur la bdd mais il n'y a pas de colonne pour la valeur de prixttc

Question 3 :
La classe ne s'initialise pas lorsque l'on remplace bigdecimale par double :
Exception in thread "main" java.lang.NoClassDefFoundError: Could not initialize class org.sebsy.compta.infra.Jpa
	at org.sebsy.compta.app.EssaiMapping.main(EssaiMapping.java:42)
Caused by: java.lang.ExceptionInInitializerError: Exception jakarta.persistence.PersistenceException: Unable to build Hibernate SessionFactory  [persistence unit: compta]  [in thread "main"]
	at org.hibernate.jpa.boot.internal.EntityManagerFactoryBuilderImpl.build(EntityManagerFactoryBuilderImpl.java:1457)
	at org.hibernate.jpa.HibernatePersistenceProvider.createEntityManagerFactory(HibernatePersistenceProvider.java:264)
	at jakarta.persistence.Persistence.createEntityManagerFactory(Persistence.java:119)
	at jakarta.persistence.PersistenceConfiguration.createEntityManagerFactory(PersistenceConfiguration.java:224)
	at org.hibernate.jpa.HibernatePersistenceConfiguration.createEntityManagerFactory(HibernatePersistenceConfiguration.java:157)
	at org.sebsy.compta.infra.Jpa.<clinit>(Jpa.java:18)
	at org.sebsy.compta.app.EssaiMapping.main(EssaiMapping.java:13)
	
	
Question 4 :
Échec de l'insertion. Message d'erreur : could not execute statement [(conn=103) Field 'id_fou' doesn't have a default value] [insert into article (actif,designation,prix,ref) values (?,?,?,?)]
Hivernate avec validate vérifie uniquement si les valeurs répondent aux propriétés mais ne regarde pas si c'est null ou non

Question 6 :
DEBUG org.hibernate.SQL - select b1_0.id,b1_0.date_cmde,b1_0.delai,b1_0.numero,b1_0.statut from bon b1_0 order by b1_0.numero
Bon n 1 - Statut : LIVRE - Date : 2026-02-09T09:30
Bon n 2 - Statut : LIVRE - Date : 2026-03-02T09:30
Bon n 3 - Statut : LIVRE - Date : 2026-04-03T17:30
Bon n 4 - Statut : LIVRE - Date : 2026-04-05T11:40
Bon n 5 - Statut : LIVRE - Date : 2026-05-15T14:45
Bon n 6 - Statut : VALIDE - Date : 2026-06-24T18:55
Bon n 7 - Statut : BROUILLON - Date : 2026-07-02T10:15

Question 7 :
DEBUG org.hibernate.SQL - select b1_0.id,b1_0.date_cmde,b1_0.delai,b1_0.numero,b1_0.statut from bon b1_0 order by b1_0.numero
Échec de l'insertion. Message d'erreur : Null value was assigned to a property [class org.sebsy.compta.domain.Bon.delai] of primitive type: 'org.sebsy.compta.domain.Bon.delai' (setter)
-> car int != Integer, int est un type de données primitif alors que Integer est une classe qui représente un objet, dans la lecture de données on utilise la classe et pas le type primitif

Question 8 :

`Schema validation: wrong column type encountered in column [statut] in table [bon]; found [varchar (Types#VARCHAR)], but expecting [tinyint (Types#TINYINT)]`

Avec `ORDINAL`, Hibernate attend un nombre alors que la base contient le nom du statut.

Quand j’ai déplacé `ANNULE` juste avant `LIVRE`, la position de `LIVRE` est passée de 2 à 3. J’ai relancé le programme et les bons 1 à 5 affichaient toujours `LIVRE`, parce qu’avec `STRING`, Hibernate lit le nom du statut. Si la base avait gardé le nombre 2, ces cinq bons auraient affiché `ANNULE`, puisque c’est lui qui se retrouve à la position 2.


Question 9 :

Deux adresses qui ont le même numéro, la même rue, le même code postal et la même ville représentent la même adresse, donc elles n’ont pas besoin d’un identifiant à part.
Je pourrais aussi utiliser `@Embeddable` pour le prix d’un article, parce que ça permettrait de garder le montant et sa devise ensemble.

Question 12 :

    [L'article 1 doit être égal à son proxy]
    Expecting value to be true but was false

Avec `autre.ref`, je lis directement le champ du proxy et la comparaison renvoie `false`. Avec `autre.getRef()`, Hibernate peut charger la référence de l’article et la comparaison renvoie `true`.

## Relations — Partie 1

### Question 2

    Schema validation: missing column [fournisseur_id] in table [article]

Quand j’ai enlevé `@JoinColumn`, Hibernate a cherché `fournisseur_id`. Il a pris le nom du champ Java (`fournisseur`) et celui de la clé primaire du fournisseur (`id`), avec un tiret du bas entre les deux. Dans ma base, la colonne s’appelle `id_fou`, donc j’ai remis l’annotation.

### Question 3 — Ma prédiction du 18/12/2026 à 11:10

- Avec LAZY, je pense qu’il faudra 1 requête pour charger l’article 1.
- Avec LAZY, je pense qu’une seule requête suffira aussi pour toute la liste, puisque je ne consulte aucun fournisseur.
- Avec le chargement par défaut, je prévois 2 requêtes pour l’article 1 : une pour l’article et une pour son fournisseur.
- Avec le chargement par défaut, je prévois 1 seule requête pour toute la liste, car j’imagine qu’Hibernate fera une jointure pour récupérer les fournisseurs en même temps.


### Question 3 — Mes résultats

| Chargement | Article 1 | Liste des 12 articles |
|---|---:|---:|
| LAZY | 1 requête | 1 requête |
| Par défaut (EAGER) | 1 requête | 4 requêtes |

Avec LAZY, j’avais vu juste : je ne demande aucune info sur les fournisseurs, donc une seule requête suffit dans les deux cas.
Avec le chargement par défaut, je pensais que charger l’article 1 prendrait deux requêtes. En fait, Hibernate récupère aussi son fournisseur avec une jointure.
Pour la liste, je pensais qu’il ferait la même jointure. Il charge d’abord les 12 articles, puis lance une requête pour chacun des 3 fournisseurs différents. Ça fait 4 requêtes en tout.

SQL obtenu pour la liste avec le chargement par défaut :

    select a1_0.id,a1_0.actif,a1_0.designation,a1_0.id_fou,a1_0.prix,a1_0.ref from article a1_0
    select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
    select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
    select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?

### Question 4 — Le proxy du fournisseur

Pour l’article 1, `getFournisseur().getClass().getName()` affiche `org.sebsy.compta.domain.Fournisseur$HibernateProxy`.
`getId()` me donne 1 sans lancer de requête : Hibernate connaît déjà cet identifiant grâce à `id_fou`. Quand j’appelle `getNom()`, une requête part et j’obtiens « Française d'Imports ».

J’ai ensuite rechargé l’article dans un autre gestionnaire. J’ai terminé la transaction et fermé le gestionnaire avant de lire le nom. Le fournisseur était encore à charger, et j’ai obtenu ce message :

    org.hibernate.LazyInitializationException: Could not initialize proxy [org.sebsy.compta.domain.Fournisseur#1] - no session

## Relations — Partie 2

### Question 6

    Caused by: org.hibernate.AnnotationException: Collection 'org.sebsy.compta.domain.Fournisseur.articles' is 'mappedBy' a property named 'id_fou' which does not exist in the target entity 'org.sebsy.compta.domain.Article'

Quand j’ai mis `id_fou` dans `mappedBy`, Hibernate a cherché ce champ dans `Article`. En fait, `id_fou` est le nom de la colonne dans la base. Dans ma classe Java, le champ s’appelle `fournisseur`, donc j’ai remis `mappedBy = "fournisseur"`.

### Question 7

Je n’ai pas ajouté de méthode `retirerArticle`, car chaque article doit garder un fournisseur : la colonne `id_fou` est obligatoire.

## Relations — Partie 3

### Question 8

J’ai ajouté l’article dans la liste du fournisseur, mais son champ `fournisseur` est resté à `null`. Avec `optional = false` et `nullable = false`, Hibernate a levé une `PropertyValueException` avant l’insertion. Le compteur affichait 1 : seule la lecture du fournisseur 3 avait atteint la base.

En retirant les deux attributs, j’ai vu le compteur passer à 2. Cette fois, MariaDB a reçu l’INSERT et l’a refusé avec le message `Column 'id_fou' cannot be null`. Hibernate a remonté cette erreur sous forme de `ConstraintViolationException`.

## Relations — Partie 4

### Question 11

J’ai essayé de supprimer le fournisseur 1. MariaDB a refusé avec l’erreur 1451 sur `fk_article_fournisseur`, car ses quatre articles pointent encore vers lui.

J’ai refait l’essai avec un fournisseur de test et deux articles. Même résultat : sans cascade, Hibernate envoie seulement le `DELETE` du fournisseur, alors que les deux articles le référencent encore. Le rollback annule la création des données de test.

### Question 12

Avec la cascade, Hibernate essaie d’abord de supprimer les articles du fournisseur 1. MariaDB bloque dès le premier DELETE : une ligne de commande utilise encore cet article. Le message cite `fk_compo_article`, qui relie `compo.id_art` à `article.id`.

Pour le fournisseur de test, j’ai compté 3 DELETE : un pour chacun des deux articles, puis un pour le fournisseur. Les trois passent et le rollback annule ensuite l’essai.

Je ne garderais pas cette cascade pour le catalogue. Si on arrête de travailler avec un fournisseur, on veut pouvoir passer ses articles en inactif et garder leur historique.

### Question 13

Pour choisir, je me pose une question : si je supprime le parent, est-ce que l’enfant doit aussi disparaître selon les règles du métier ?

- Fournisseur et article : c’est une agrégation. On garde l’article dans le catalogue et dans l’historique des commandes, même quand on arrête de travailler avec son fournisseur.
- Bon et ligne de commande (`compo`) : c’est une composition. Une ligne appartient à un bon précis et n’a plus de raison d’exister si ce bon est supprimé.
