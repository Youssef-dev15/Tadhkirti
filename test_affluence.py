"""Test d'affluence : 100 acheteurs simultanés pour 20 places. Usage : python test_affluence.py"""
import json, time, urllib.request, urllib.error
from concurrent.futures import ThreadPoolExecutor


def appel(methode, url, corps=None, jeton=None):
    entetes = {"Content-Type": "application/json"}
    if jeton:
        entetes["Authorization"] = "Bearer " + jeton
    data = json.dumps(corps).encode() if corps else None
    requete = urllib.request.Request(url, data=data, headers=entetes, method=methode)
    try:
        with urllib.request.urlopen(requete, timeout=60) as r:
            return r.status, json.load(r)
    except urllib.error.HTTPError as e:
        return e.code, json.load(e)


_, admin = appel("POST", "http://localhost:8081/auth/login",
                 {"email": "admin@billetterie.tn", "motDePasse": "admin123"})
code, evt = appel("POST", "http://localhost:8082/evenements",
                  {"titre": "Finale", "categorie": "sport", "lieu": "Sousse",
                   "dateEvenement": "2027-06-01", "prix": 30, "capacite": 20}, admin["token"])
assert code == 201, evt


def acheter(_):
    for _essai in range(30):
        code, _r = appel("POST", "http://localhost:8084/reservations",
                         {"evenementId": evt["id"], "quantite": 1,
                          "numeroCarte": "4242424242424242"}, admin["token"])
        if code != 503:          # 503 = forte affluence, on réessaie
            return code
        time.sleep(1)
    return 503


with ThreadPoolExecutor(100) as groupe:
    codes = list(groupe.map(acheter, range(100)))

_, stock = appel("GET", f"http://localhost:8083/stocks/{evt['id']}")
print("Réponses :", {c: codes.count(c) for c in sorted(set(codes))})
print("Stock final :", stock)
ok = codes.count(201) == 20 and stock["vendues"] == 20 and stock["disponibles"] == 0
print("SUCCÈS : aucune survente" if ok else "ÉCHEC : résultat inattendu")
