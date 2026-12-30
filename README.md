# Billetterie d'événements : SOA et Services Web

Vente de places avec forte affluence. Réalisé par **Ramez Ghali** et **Youssef Ben Othmen** (3ème année LI, 2026-2027).

## Prérequis
- JDK 17 ou plus, Maven 3.8 ou plus (accès Internet au premier lancement pour télécharger les bibliothèques)
- Ports libres : 8081 à 8087 et 61616

## Installation et lancement
| Système | Commande (à la racine du projet) |
|---|---|
| Windows | `demarrer.bat` |
| Linux / macOS | `./demarrer.sh` |
| Docker | `docker compose up --build` |

Pour repartir de zéro : arrêter les services puis supprimer le dossier `data/`.

## URL des services
| Service | Type | URL |
|---|---|---|
| client-service | REST | http://localhost:8081/clients, /auth/login |
| evenement-service | REST | http://localhost:8082/evenements |
| place-service | REST | http://localhost:8083/stocks, /blocages |
| reservation-service | REST (orchestrateur) | http://localhost:8084/reservations |
| paiement-service | SOAP | http://localhost:8085/paiement?wsdl |
| facturation-service | SOAP | http://localhost:8086/facturation?wsdl |
| notification-service | Consommateur d'événements | http://localhost:8087/notifications |
| broker | ActiveMQ | tcp://localhost:61616 |

## Exemples
Compte administrateur : `admin@billetterie.tn` / `admin123`

```bash
# Connexion (renvoie un jeton JWT)
curl -X POST http://localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@billetterie.tn","motDePasse":"admin123"}'

# Créer un événement
curl -X POST http://localhost:8082/evenements -H "Authorization: Bearer $TOKEN" \
  -d '{"titre":"Festival","categorie":"concert","lieu":"Carthage","dateEvenement":"2027-07-15","prix":50,"capacite":100}'

# Réserver 2 places
curl -X POST http://localhost:8084/reservations -H "Authorization: Bearer $TOKEN" \
  -H "Idempotency-Key: abc123" -d '{"evenementId":1,"quantite":2,"numeroCarte":"4242424242424242"}'
```

## Cartes de test et pannes simulées
| Valeur | Effet |
|---|---|
| `4242424242424242` | Paiement accepté |
| `4000000000000002` (ou montant > 5000 DT) | `FondsInsuffisantFault` |
| `1234567812345678` | `CarteInvalideFault` |
| `"simulerPanne":"CONFIRMATION"` | Confirmation impossible, paiement annulé |
| `"simulerPanne":"PAIEMENT_TIMEOUT"` | Réponse bancaire perdue, statut consulté |
| `"simulerPanne":"FACTURATION"` | 3 essais puis traitement manuel |

`simulerPanne` sert à la démonstration ; `MODE_DEMO=false` le désactive.

## Tests
1. Importer `postman/Billetterie.postman_collection.json` dans Postman et lancer **Run collection** (ordre des dossiers).
2. Forte affluence : `python test_affluence.py` (100 acheteurs, 20 places).

## Organisation du code
Chaque service suit les couches `model` / `service` / `resource` (`RestRouter`, ou `Endpoint` pour SOAP).
Le module `commun` contient le routeur, l'accès JPA, le JWT et les appels REST. Chaque service a son `persistence.xml` et sa base H2.

Les secrets (`JWT_SECRET`, `SERVICE_KEY`) ont des valeurs de démonstration, à changer par variables d'environnement.
