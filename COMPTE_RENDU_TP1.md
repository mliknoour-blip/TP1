# Compte Rendu — TP1 : Inversion de Contrôle et Injection de Dépendances

- **Établissement :** Faculté des Sciences de Sfax — Département d'informatique et des Communications
- **Année Universitaire :** 2026–2027
- **Matière :** Architecture MicroServices
- **Filière :** MPSRCC1
- **Enseignantes :** Corinne Amel ZAYANI, Amal ABID
- **Projet Maven :** `TP1` (Java `17.0.20.1`, Spring Framework `7.0.10`)

---

## 1. Vérification de l'environnement et structure du projet

### Environnement vérifié
- **JDK 17 :** `openjdk version "17.0.20.1"` (OpenJDK Runtime Environment Temurin-17.0.20.1+1)
- **IDE :** IntelliJ IDEA (`2026.2.3`) avec Maven intégré

### Architecture du projet Maven `TP1` (pattern MVC)

```text
TP1/
├── pom.xml
├── config.txt
├── COMPTE_RENDU_TP1.md
└── src/
    └── main/
        ├── java/
        │   ├── dao/
        │   │   ├── IDao.java
        │   │   └── DaoIMP.java
        │   ├── metier/
        │   │   ├── IMetier.java
        │   │   └── MetierIMP.java
        │   └── presentation/
        │       ├── PresentationStatique.java
        │       ├── PresentationDynamique.java
        │       ├── PresentationAvecSpring.java
        │       └── PresentationAvecAnnotation.java
        └── resources/
            └── config.xml
```

- **Couche DAO (`dao`) :** `IDao` définit le contrat `double getValue()` ; `DaoIMP` l'implémente en retournant `25.0`.
- **Couche Métier (`metier`) :** `IMetier` définit le contrat `double calcul()` ; `MetierIMP` dépend de l'interface `IDao` et calcule `dao.getValue() * 2` (soit `50.0`).
- **Couche Présentation (`presentation`) :** quatre classes de test illustrant chacune une approche d'instanciation et d'injection de dépendances.

---

## 2. Activité 1-1 : Injection de dépendances par instanciation statique

### Implémentation réalisée
- Création des interfaces et implémentations : [IDao.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/dao/IDao.java), [DaoIMP.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/dao/DaoIMP.java), [IMetier.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/metier/IMetier.java), [MetierIMP.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/metier/MetierIMP.java).
- Création et exécution de [PresentationStatique.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/presentation/PresentationStatique.java) qui instancie statiquement `DaoIMP` et `MetierIMP` puis injecte `dao` via `metier.setDao(dao)`.

**Sortie d'exécution :**
```text
Version Base de Données (DaoIMP)
Résultat (PresentationStatique) = 50.0
```

### Réponses aux questions (Activité 1-1)

**9. Expliquez comment cela illustre le couplage faible.**
Dans `MetierIMP`, la dépendance vers la couche d'accès aux données est déclarée via l'interface `IDao` (`private IDao dao;`) et non via la classe concrète `DaoIMP`. L'objet `MetierIMP` ne crée pas lui-même son `IDao` (aucun `new DaoIMP()` dans `MetierIMP`) : il reçoit l'instance depuis l'extérieur via la méthode `setDao(IDao dao)` (ou son constructeur). Ainsi, `MetierIMP` est totalement indépendante de l'implémentation utilisée : on peut substituer `DaoIMP` par une autre implémentation de `IDao` (par exemple un web service ou un capteur) sans modifier le code source de `MetierIMP` (respect du principe Ouvert/Fermé).

**10. Le principe d'Inversion de Contrôle est-il respecté ? Justifier.**
**Non, pas véritablement.** Bien que `MetierIMP` délègue la création de sa dépendance `IDao` à l'extérieur, le contrôle global de l'instanciation et de l'assemblage reste entièrement codé en dur dans le code applicatif (`PresentationStatique`). C'est la classe de présentation qui décide explicitement quelles classes concrètes créer (`new DaoIMP()` et `new MetierIMP()`) et comment les lier (`metier.setDao(dao)`). Si l'on souhaite changer d'implémentation de `IDao` ou de `IMetier`, il faut modifier le code Java de `PresentationStatique` et recompiler l'application.

**11. Que faudrait-il modifier pour éviter que la classe de présentation contrôle directement la création des objets ?**
Il faut **externaliser** le choix des classes concrètes hors du code Java (dans un fichier de configuration tel que `config.txt` ou `config.xml`, ou via des annotations) et **déléguer** leur instanciation ainsi que l'injection des dépendances soit :
- à un mécanisme d'**instanciation dynamique par réflexion** (`Class.forName(...)`) ;
- soit à un **conteneur IoC / framework** comme **Spring**, de sorte que la classe de présentation se contente de manipuler des interfaces (`IDao`, `IMetier`) sans jamais connaître ni instancier les classes concrètes.

---

## 3. Activité 1-2 : Injection de dépendances par instanciation dynamique

### Implémentation réalisée
- Création du fichier [config.txt](file:///c:/Users/nourm/IdeaProjects/TP1/config.txt) contenant :
  ```text
  dao.DaoIMP
  metier.MetierIMP
  ```
- Création et exécution de [PresentationDynamique.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/presentation/PresentationDynamique.java) qui lit `config.txt`, charge les classes via `Class.forName(...)`, les instancie par réflexion (`getDeclaredConstructor().newInstance()`), puis invoque dynamiquement `setDao(IDao)` via `Method.invoke(...)`.

**Sortie d'exécution :**
```text
Version Base de Données (DaoIMP)
Résultat (PresentationDynamique) = 50.0
```

### Réponses aux questions (Activité 1-2)

**7. Expliquez comment cela illustre l'injection de dépendances par instanciation dynamique.**
`PresentationDynamique` ne comporte aucune référence statique aux classes `DaoIMP` et `MetierIMP` : elle ne connaît que les interfaces `IDao` et `IMetier`. À l'exécution, elle lit les noms complets des classes dans `config.txt`, charge dynamiquement le bytecode de ces classes en mémoire grâce à `Class.forName(...)`, crée leurs instances à l'aide de la réflexion (`getDeclaredConstructor().newInstance()`), puis injecte la dépendance en recherchant la méthode `setDao(IDao.class)` (`getMethod`) et en l'appelant dynamiquement (`invoke`). L'association entre `MetierIMP` et `DaoIMP` se fait donc entièrement à l'exécution (*runtime*).

**8. En quoi cette approche se rapproche-t-elle davantage du principe IoC que l'activité 1-1 ?**
Contrairement à l'activité 1-1 où les classes concrètes étaient figées dans le code source avec `new`, la décision d'instanciation est ici déportée vers un fichier de configuration externe (`config.txt`). `PresentationDynamique` ne choisit plus les implémentations : elle se contente d'exécuter ce que la configuration lui dicte. On peut désormais changer d'implémentation de `IDao` ou de `IMetier` simplement en modifiant `config.txt`, **sans modifier ni recompiler** le code Java.

**9. Quels sont les avantages et les limites de cette solution ?**
- **Avantages :**
  - **Couplage faible complet :** aucune dépendance à la compilation envers les classes d'implémentation.
  - **Évolutivité :** changement d'implémentation possible sans recompilation ni redéploiement du code compilé (simple modification de `config.txt`).
  - **Légèreté :** utilise uniquement l'API standard Java (aucune bibliothèque externe requise).
- **Limites :**
  - **Code technique complexe et verbeux :** l'usage direct de l'API Reflection oblige à gérer de nombreuses exceptions (`ClassNotFoundException`, `NoSuchMethodException`, `InvocationTargetException`, etc.) et reste fragile (ordre strict des lignes dans `config.txt`, signature exacte du setter ou du constructeur sans argument).
  - **Détection tardive des erreurs :** une faute de frappe dans `config.txt` n'est détectée qu'à l'exécution.
  - **Absence de gestion avancée du cycle de vie et du graphe de dépendances :** difficile à maintenir dès que l'application comporte des dizaines de composants avec des dépendances multiples, des portées (*singleton* / *prototype*), ou des besoins transverses (transactions, sécurité, AOP).

---

## 4. Activité 1-3 : Injection de dépendances avec Spring (XML)

### Implémentation réalisée
- Ajout des dépendances Maven `spring-core`, `spring-context` et `spring-beans` (version `7.0.10`) dans [pom.xml](file:///c:/Users/nourm/IdeaProjects/TP1/pom.xml).
- Configuration des beans `dao` (`dao.DaoIMP`) et `metier` (`metier.MetierIMP`) avec `<property name="dao" ref="dao"/>` dans [config.xml](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/resources/config.xml).
- Création et exécution de [PresentationAvecSpring.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/presentation/PresentationAvecSpring.java) utilisant `ClassPathXmlApplicationContext("config.xml")`.

**Sortie d'exécution :**
```text
Bean dao chargé : dao.DaoIMP
Bean metier chargé : metier.MetierIMP
Version Base de Données (DaoIMP)
Résultat (PresentationAvecSpring - XML) = 50.0
```

### Réponses aux questions (Activité 1-3)

**6. Comparer cette solution avec l'activité 1-2 en termes de gestion des dépendances.**
- Dans l'**activité 1-2**, le développeur devait coder manuellement la lecture du fichier texte, la réflexion (`Class.forName`, `getMethod`, `invoke`), et la gestion de toutes les exceptions associées. Le format `config.txt` était rudimentaire et incapable d'exprimer proprement des graphes de dépendances complexes.
- Dans l'**activité 1-3**, toute cette mécanique technique disparaît du code applicatif. La déclaration des objets et de leurs relations est exprimée de façon structurée et normalisée dans `config.xml` (`<bean>`, `<property ... ref="..."/>`). Le conteneur Spring (`ApplicationContext`) se charge de parser la configuration, de valider la cohérence du câblage au démarrage, d'instancier les beans dans le bon ordre et d'injecter automatiquement leurs dépendances. `PresentationAvecSpring` se limite à demander les beans au contexte (`context.getBean(...)`).

**7. Expliquer la différence entre : création manuelle des objets / création par réflexion (`Class.forName`) / création par le conteneur Spring.**
- **Création manuelle (`new`) :** le développeur instancie explicitement les classes concrètes dans le code source. C'est direct et vérifié par le compilateur, mais cela crée un **couplage fort** et oblige à modifier/recompiler le code à chaque changement d'implémentation.
- **Création par réflexion (`Class.forName`) :** le code lit le nom des classes depuis l'extérieur et les instancie dynamiquement à l'exécution. Cela supprime le couplage fort, mais laisse au développeur toute la charge d'écrire, maintenir et sécuriser le code d'instanciation dynamique et de câblage.
- **Création par le conteneur Spring :** le développeur délègue intégralement la création, la configuration, le câblage et la gestion du cycle de vie des objets (*beans*) au conteneur IoC de Spring. Spring utilise lui-même la réflexion/génération de proxies en interne, mais y ajoute la résolution automatique de graphes complexes de dépendances, la gestion des portées (*singleton* par défaut, *prototype*, etc.), l'injection par constructeur/setter/champ, ainsi que des services transverses (AOP, transactions, gestion d'événements).

---

## 5. Activité 1-4 : Annotations Spring pour l'injection de dépendances

### Implémentation réalisée
- Annotation de `DaoIMP` avec `@Repository("dao")` dans [DaoIMP.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/dao/DaoIMP.java).
- Annotation de `MetierIMP` avec `@Service("metier")` et de son setter `setDao(IDao dao)` avec `@Autowired` dans [MetierIMP.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/metier/MetierIMP.java).
- Création et exécution de [PresentationAvecAnnotation.java](file:///c:/Users/nourm/IdeaProjects/TP1/src/main/java/presentation/PresentationAvecAnnotation.java) via `AnnotationConfigApplicationContext("dao", "metier")`.

**Sortie d'exécution :**
```text
Bean dao scanné : dao.DaoIMP
Bean metier scanné : metier.MetierIMP
Version Base de Données (DaoIMP)
Résultat (PresentationAvecAnnotation) = 50.0
```

### Réponses aux questions (Activité 1-4)

**5. Expliquez comment Spring gère l'injection de dépendances à l'aide des annotations.**
Lors de l'initialisation de `AnnotationConfigApplicationContext("dao", "metier")`, Spring réalise un **balayage des packages** (*component scanning*) indiqués :
1. Il repère toutes les classes marquées par des annotations stéréotypes Spring (`@Component`, `@Repository` pour la couche d'accès aux données, `@Service` pour la couche métier) et les enregistre comme beans dans le conteneur IoC.
2. Il instancie ces beans puis, grâce à un `BeanPostProcessor` dédié (`AutowiredAnnotationBeanPostProcessor`), il analyse les points marqués par `@Autowired` (constructeur, setter ou attribut).
3. Il recherche dans son registre un bean dont le type correspond au type attendu (`IDao`, satisfait ici par `DaoIMP`) — ou utilise un qualificateur (`@Qualifier`) en cas de multiples candidats — et l'injecte automatiquement dans `MetierIMP`.

**6. Pourquoi cette solution est-elle plus maintenable que la configuration XML ? En quoi cette activité représente-t-elle une application complète du principe IoC ?**
- **Pourquoi elle est plus maintenable que la configuration XML :**
  - **Proximité configuration/code :** les métadonnées (`@Repository`, `@Service`, `@Autowired`) sont placées directement sur les classes et dépendances concernées, ce qui rend la lecture immédiate sans avoir à naviguer entre le code Java et un fichier XML séparé.
  - **Réduction de la verbosité et des erreurs :** on évite de déclarer manuellement des dizaines de balises `<bean>` et `<property>` contenant des noms de classes sous forme de chaînes de caractères vulnérables aux fautes de frappe.
  - **Facilité de refactoring :** si une classe ou un package est renommé dans l'IDE, les annotations restent directement attachées à la classe, sans risque de désynchronisation avec un fichier XML.
- **Pourquoi elle représente une application complète du principe IoC :**
  - Le contrôle est **totalement inversé** (*Principe d'Hollywood : « Don't call us, we'll call you »*) : aucune classe métier ou de présentation n'instancie les composants, ne gère les réflexions ni ne décrit explicitement le câblage manuel objet par objet.
  - Le conteneur Spring prend entièrement l'initiative : il découvre automatiquement les composants annotés, orchestre l'ordre de création, gère leur cycle de vie et résout puis injecte les dépendances appropriées, permettant à l'application de se concentrer exclusivement sur la logique métier.
