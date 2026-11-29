# TP 6 : Communications client-serveur avec CORBA – Service Banque

**Faculté des Sciences de Sfax** – Département d'informatique et des Communications
**Matière :** Développement d'applications réparties – LSI 3 – 2026-2027
**Étudiante :** Ghlissi Samar

## Structure du dépôt

```
├── TP6_CorbaBanque_Server/
│   └── src/
│       ├── Banque.idl
│       ├── jndi.properties
│       ├── corbaBanque/     (code généré par idlj)
│       ├── service/         BanqueImpl.java
│       └── corbaServer/     BanqueServer.java
├── TP6_CorbaBanque_Client/
│   └── src/
│       ├── Banque.idl
│       ├── jndi.properties
│       ├── corbaBanque/     (code généré par idlj)
│       └── corbaClient/     BanqueClient.java
├──                   captures d'écran
└── README.md
```


## Étape 1 : Préparation de l'espace de travail
Création du répertoire `GhlissiSamar_LSI3_DevAppReparties` et lancement d'Eclipse avec ce Workspace. Vérification du JDK 8 :

```
java -version
```


## Étape 2 : Développement du serveur

### 2.1 Interface IDL (`Banque.idl`)
```idl
module corbaBanque {
    struct Compte { long code; float solde; };
    typedef sequence<Compte> tabComptes;
    interface IBanqueRemote {
        void creerCompte(in Compte cpte);
        void verser(in float mt, in long code);
        void retirer(in float mt, in long code);
        Compte getCompte(in long code);
        tabComptes getComptes();
        double conversion(in float mt);
    };
};
```

### 2.2 Compilation IDL
Commande exécutée dans le dossier `src` :
```
idlj -fall -v Banque.idl
```
Le compilateur génère le package `corbaBanque` : `Compte`, `CompteHelper`, `CompteHolder`, `tabComptesHelper`, `tabComptesHolder`, `IBanqueRemote`, `IBanqueRemoteOperations`, `IBanqueRemoteHelper`, `IBanqueRemoteHolder`, `IBanqueRemotePOA` et `_IBanqueRemoteStub`.


### 2.3 Servant `service.BanqueImpl`
Hérite de `IBanqueRemotePOA` et implémente les méthodes de `IBanqueRemoteOperations`. Les comptes sont stockés dans une `LinkedHashMap<Integer, Compte>`, les méthodes sont `synchronized`. Les erreurs métier (compte existant, compte inexistant, solde insuffisant, montant invalide) lèvent une exception CORBA `BAD_PARAM`. La conversion applique un taux fixe : **1 EUR = 3,4 DT**.


### 2.4 Configuration JNDI (`jndi.properties`)
```properties
java.naming.factory.initial=com.sun.jndi.cosnaming.CNCtxFactory
java.naming.provider.url=iiop://localhost:900
```

### 2.5 Serveur `corbaServer.BanqueServer`
1. initialise l'ORB (`ORB.init`) ;
2. récupère le `RootPOA` et active le `POAManager` ;
3. configure l'annuaire JNDI (`new InitialContext()`) ;
4. crée le servant `BanqueImpl` ;
5. enregistre sa référence dans l'annuaire (`ctx.rebind("BK", ref)`) ;
6. met l'ORB en attente des requêtes (`orb.run()`).

---

## Étape 3 : Développement du client

1. Création du projet `TP6_CorbaBanque_Client` (JRE 1.8).
2. Copie de `Banque.idl` et `jndi.properties` dans `src`.
3. Compilation IDL du client : `idlj -fall -v Banque.idl`.
4. Classe `corbaClient.BanqueClient` :
   - récupère les propriétés JNDI ;
   - `ctx.lookup("BK")` pour obtenir la référence distante ;
   - `IBanqueRemoteHelper.narrow(ref)` pour créer le Stub ;
   - appelle chaque méthode distante : `creerCompte`, `verser`, `retirer`, `getCompte`, `getComptes`, `conversion`, ainsi que des cas d'erreur.
---

## Étape 4 : Exécution
L'ordre d'initialisation doit être respecté.

 **Annuaire de noms** : `tnameserv` (Run > External Tools, ou ligne de commande).

 **Résultat attendue**:
![Capture 1](images/Capture-1.png)

![Capture 2](images/Capture-2.png)

---

## Synthèse
- **CORBA** est un middleware qui permet à des applications écrites dans des langages différents de communiquer à travers un bus, l'**ORB** (Object Request Broker). Le client invoque l'objet distant comme un objet local.
- Le contrat du service est décrit en **IDL**, indépendant du langage. Le compilateur `idlj` génère le code Java : interfaces, **Stub** côté client, **Skeleton/POA** côté serveur, classes **Helper** et **Holder**.
- Côté serveur, le **POA** (Portable Object Adapter) gère le cycle de vie du servant. On active le `POAManager` pour qu'il traite les requêtes, et `orb.run()` met le serveur en écoute.
- Le **Naming Service** (`tnameserv`) est l'annuaire où le serveur publie la référence de l'objet (`rebind`) et où le client la retrouve (`lookup`). Ici l'accès se fait via **JNDI** (`CNCtxFactory`). La référence récupérée est convertie en Stub avec `narrow`.
- Le type `Compte` est un `struct` IDL, transmis **par valeur**. L'objet `IBanqueRemote` est transmis **par référence**.
- Comparaison avec RMI : RMI est limité à Java, alors que CORBA est multi-langages ; en contrepartie CORBA nécessite l'écriture de l'IDL et l'étape de génération de code.
- **Difficultés rencontrées :** CORBA n'existe plus à partir de Java 11, il faut donc utiliser le **JDK 8** pour les projets, `idlj` et `tnameserv`. L'annuaire doit être démarré avant le serveur, et le serveur avant le client.
