# Guide d'Utilisation - ArXiv Information Retrieval System

## Démarrage Rapide

### 1. Démonstration Rapide (Recommandé pour les tests)
```bash
# Compiler le projet
mvn compile

# Exécuter la démo avec des données de test
java -cp target/classes org.tpOne.Demo
```

Cette démonstration crée 4 articles de test et montre toutes les fonctionnalités sans télécharger de vrais PDFs.

### 2. Utilisation Complète avec ArXiv
```bash
# Compiler le projet
mvn compile

# Exécuter le système complet
java -cp target/classes org.tpOne.Main
```

⚠️ **Attention**: Le système demandera combien d'articles traiter. Commencez avec 3-5 articles car le téléchargement de PDFs prend du temps.

## Fonctionnalités Détaillées

### Mode Interactif

Après l'indexation, le système propose un mode interactif :

```
--- Search Options ---
1. Simple search (all fields with weights)
2. Field-specific search
3. Exit
Choose an option:
```

#### Option 1 : Recherche Simple
- Recherche dans tous les champs avec pondération
- Exemple : "neural network", "machine learning"
- Les résultats sont triés par pertinence

#### Option 2 : Recherche par Champ
- Permet de choisir un champ spécifique : title, authors, abstract, paperContent
- Plus précis mais moins exhaustif

### Exemples de Requêtes

#### Recherche Simple
```
Enter search query: deep learning neural network
```

#### Recherche par Champ
```
Available fields: title, authors, abstract, paperContent
Enter field name: title
Enter search query: neural network optimization
```

## Structure des Résultats

### Format d'Affichage
```
[Score: 2.7726] Doc 1: Deep Learning for Natural Language Processing
  Authors: John Smith, Jane Doe
  URL: https://arxiv.org/abs/2024.12345
  Abstract: This paper presents a novel approach...
```

### Interprétation des Scores
- **Score > 2.0** : Très pertinent
- **Score 1.0-2.0** : Pertinent
- **Score 0.5-1.0** : Peu pertinent
- **Score < 0.5** : Faiblement pertinent

## Configuration

### Modifier le Nombre d'Articles à Traiter

Dans `Main.java`, ligne 29-34 :
```java
System.out.print("How many papers do you want to process? (recommended: 3-5): ");
int n = 5; // Valeur par défaut
```

### Modifier les Coefficients de Pondération

Dans `Indexer.java`, méthode `simpleSearch()` :
```java
fieldWeights.put("title", 1.0);      // Poids du titre
fieldWeights.put("authors", 1.0);    // Poids des auteurs
fieldWeights.put("abstract", 0.5);   // Poids du résumé
fieldWeights.put("paperContent", 0.2); // Poids du contenu
```

### Modifier l'URL ArXiv

Dans `Main.java` :
```java
private static final String ARXIV_URL = "https://arxiv.org/list/cs/new";
```

Autres URLs possibles :
- `https://arxiv.org/list/cs.AI/new` - Intelligence Artificielle
- `https://arxiv.org/list/cs.LG/new` - Machine Learning
- `https://arxiv.org/list/cs.CV/new` - Computer Vision

## Dépannage

### Problème : "No papers were extracted"
**Solution** : Vérifiez votre connexion internet et que l'URL ArXiv est accessible.

### Problème : "Failed to download PDF"
**Causes possibles** :
- Connexion internet instable
- ArXiv bloque les téléchargements trop rapides
**Solution** : Réduire le nombre d'articles ou réessayer plus tard

### Problème : "Error extracting content from PDF"
**Causes possibles** :
- PDF corrompu
- Format PDF non standard
**Solution** : Le système continuera avec les autres PDFs

### Problème : Maven ne trouve pas les dépendances
**Solution** :
```bash
mvn clean install -U
```

## Optimisation des Performances

### Pour Traiter Plus d'Articles
1. Augmentez la mémoire JVM :
```bash
java -Xmx2G -cp target/classes org.tpOne.Main
```

2. Désactivez temporairement l'extraction de contenu pour tester l'indexation uniquement

### Pour des Recherches Plus Rapides
- Les index sont en mémoire : très rapide
- Pas besoin d'optimisation pour < 1000 articles

## Exportation des Résultats

### Sauvegarder les Résultats dans un Fichier

Ajoutez cette redirection lors de l'exécution :
```bash
java -cp target/classes org.tpOne.Main > results.txt
```

### Format JSON (à implémenter)
Modifiez `SearchResult.java` pour ajouter une méthode `toJSON()`.

## Tests Unitaires

Pour ajouter des tests (optionnel) :
```bash
# Créer un fichier de test
src/test/java/org/tpOne/IndexerTest.java
```

## Bonnes Pratiques

1. **Commencez petit** : Testez avec 3-5 articles
2. **Vérifiez la connexion** : Assurez-vous d'avoir accès à internet
3. **Lisez les erreurs** : Le système affiche des messages détaillés
4. **Utilisez le Demo** : Pour tester sans téléchargement

## Support et Documentation

### Fichiers de Documentation
- `README.md` - Vue d'ensemble
- `RAPPORT.md` - Rapport détaillé
- `USAGE.md` - Ce guide

### Code Source
- Tous les fichiers sont commentés en anglais
- Javadoc disponible pour les méthodes principales

## Exemples de Scénarios d'Utilisation

### Scénario 1 : Recherche d'Articles sur un Sujet
```
1. Lancer Main.java
2. Traiter 10 articles
3. Choisir "Simple search"
4. Entrer : "deep learning neural network"
5. Analyser les résultats triés par pertinence
```

### Scénario 2 : Trouver les Articles d'un Auteur
```
1. Lancer Main.java
2. Traiter les articles
3. Choisir "Field-specific search"
4. Champ : authors
5. Requête : nom de l'auteur
```

### Scénario 3 : Test Rapide sans Internet
```
1. Lancer Demo.java
2. Observer les résultats sur les données de test
3. Comprendre le fonctionnement du système
```

## Contacts et Contribution

Pour toute question ou amélioration :
- Consultez le code source
- Lisez les commentaires dans les classes
- Expérimentez avec les paramètres

## Licence

Projet académique - École Militaire Polytechnique
Département Informatique - 2024

