# ArXiv Information Retrieval System

## TP5 - Recherche d'Information

### Description
Ce projet implémente un système de recherche d'information permettant d'indexer et de rechercher des articles scientifiques provenant d'ArXiv (https://arxiv.org).

### Activités Réalisées

#### Activité 1 : Récupération de contenus à partir du Web
- **Classe `ArxivScraper`** : Extraction des données des articles depuis ArXiv
- **Classe `ArxivPaper`** : Représentation d'un article avec ses propriétés
- **Méthode `extractAllPapersData()`** : Récupère tous les articles d'une page ArXiv
- **Méthode `downloadPDF()`** : Télécharge le fichier PDF d'un article
- **Méthode `extractContentfromPDF()`** : Extrait le contenu textuel d'un PDF
- **Méthode `processNPapers()`** : Traite les N premiers articles

#### Activité 2 : Indexation du contenu
- **Classe `InvertedIndex`** : Implémentation de l'index inversé (Lexicon, DocIndex, PostingList)
- **Classe `Indexer`** : Gestion de quatre index séparés :
  - Index pour le titre (title)
  - Index pour les auteurs (authors)
  - Index pour le résumé (abstract)
  - Index pour le contenu (paperContent)
- Indexation en mémoire avec tokenisation et normalisation

#### Activité 3 : Recherche dans des champs (field retrieval)
- **Méthode `retrieve_from_field()`** : Recherche dans un champ spécifique
- Calcul de scores TF-IDF pour chaque terme dans chaque champ
- Retourne les documents pertinents avec leurs scores

#### Activité 4 : Recherche simple avec pondération des champs
- **Méthode `simpleSearch()`** : Recherche globale avec pondération
- Coefficients de pondération :
  - title : 1.0
  - authors : 1.0
  - abstract : 0.5
  - paperContent : 0.2
- Agrégation des scores de tous les champs
- Tri des résultats par pertinence

### Bibliothèques Utilisées

1. **Jsoup 1.17.1** : Web scraping et extraction de données HTML
2. **Apache Tika 2.9.1** : Extraction de contenu PDF
3. **Apache PDFBox 2.0.29** : Manipulation de fichiers PDF

### Structure du Projet

```
src/main/java/org/tpOne/
├── Main.java                  # Point d'entrée principal
├── ArxivPaper.java           # Modèle de données pour un article
├── ArxivScraper.java         # Extraction de données depuis ArXiv
├── InvertedIndex.java        # Index inversé pour un champ
├── Indexer.java              # Gestionnaire d'index multiples
├── SearchResult.java         # Résultat de recherche
└── PdfReader.java            # Utilitaire pour lire les PDFs
```

### Utilisation

#### Compilation
```bash
mvn clean compile
```

#### Exécution
```bash
mvn exec:java -Dexec.mainClass="org.tpOne.Main"
```

ou

```bash
java -cp target/classes org.tpOne.Main
```

### Fonctionnalités

1. **Extraction automatique** : Récupère les métadonnées de tous les articles d'ArXiv
2. **Téléchargement intelligent** : Télécharge uniquement N articles pour les tests
3. **Indexation multi-champs** : Crée des index séparés pour chaque champ
4. **Recherche flexible** : 
   - Recherche dans un champ spécifique
   - Recherche globale avec pondération
5. **Interface interactive** : Permet de tester les recherches en temps réel
6. **Statistiques** : Affiche des informations sur les index créés

### Exemples de Recherche

#### Recherche simple
```java
String[] query = {"machine", "learning"};
List<SearchResult> results = indexer.simpleSearch(query);
```

#### Recherche par champ
```java
String[] query = {"neural", "network"};
Map<Integer, Double> results = indexer.retrieve_from_field(query, "title");
```

### Notes Importantes

- Le système traite un nombre limité d'articles par défaut (5) pour les tests
- Les PDFs sont téléchargés dans le dossier `downloaded_pdfs/`
- La tokenisation filtre les mots de moins de 3 caractères
- Le calcul TF-IDF utilise la formule : TF * log(N/DF)

### Auteur
Développé dans le cadre du TP5 - Recherche d'Information
École Militaire Polytechnique - Département Informatique

### Date
Décembre 2024

