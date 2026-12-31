"""Vérification HTTP des deux parcours ; crée deux créations dans la base cible."""

import json
import sys
import urllib.error
import urllib.request


base = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080").rstrip("/")


def call(method, path, body=None, expected=200):
    data = None if body is None else json.dumps(body).encode()
    request = urllib.request.Request(base + "/api/v1" + path, data=data, method=method,
                                     headers={"Content-Type": "application/json"})
    try:
        response = urllib.request.urlopen(request, timeout=15)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        result = json.load(response)
        if response.status != expected:
            raise RuntimeError(f"{method} {path}: {response.status}, attendu {expected}: {result}")
        return result


def change(sheet, suffix, payload, method="PUT"):
    return call(method, f"/character-creations/{sheet['id']}/{suffix}", {"version": sheet["version"], **payload})


def historical_creations():
    guides = call("GET", "/rule-systems")
    assert {"DND_2024", "THE_ONE_RING_2E"} <= {guide["system"] for guide in guides}
    dnd = call("POST", "/character-creations", {"name": "Aria (smoke)", "system": "DND_2024"}, 201)
    dnd = change(dnd, "origin", {"dnd": {"characterClass": "FIGHTER", "species": "HUMAN", "background": "SOLDAT"}})
    dnd = change(dnd, "attributes", {"dnd": {
        "scores": {"FORCE": 15, "DEXTERITE": 14, "CONSTITUTION": 13,
                   "INTELLIGENCE": 12, "SAGESSE": 10, "CHARISME": 8},
        "bonuses": {"FORCE": 2, "CONSTITUTION": 1}}})
    assert dnd["dnd"]["calculated"]["baseHitPoints"] == 12
    dnd = change(dnd, "validate-core", {}, "POST")
    assert dnd["status"] == "CORE_VALIDATED"
    error = call("PUT", f"/character-creations/{dnd['id']}/identity", {"version": 0, "name": "Périmé"}, 409)
    assert error["code"] == "VERSION_CONFLICT"

    tor = call("POST", "/character-creations", {"name": "Bilbo (smoke)", "system": "THE_ONE_RING_2E"}, 201)
    tor = change(tor, "origin", {"oneRing": {"culture": "HOBBITS", "calling": "TREASURE_HUNTER"}})
    tor = change(tor, "attributes", {"oneRingAttributeSet": 1})
    assert tor["oneRing"]["calculated"]["endurance"] == 21
    tor = change(tor, "validate-core", {}, "POST")
    assert tor["status"] == "CORE_VALIDATED"

    for sheet in (dnd, tor):
        saved = call("GET", f"/character-creations/{sheet['id']}")
        assert saved == sheet
        # Étapes du parcours publié, conformément à TestApiPersonnages.
        expected_step = {"DND_2024": "MAITRISES_ORIGINES",
                         "THE_ONE_RING_2E": "RANGS_COMPETENCES"}[saved["system"]]
        assert saved["nextStep"] == expected_step, (saved["system"], saved["nextStep"], expected_step)
    return [dnd, tor]


def main():
    creations = historical_creations()
    print(json.dumps({"status": "OK", "ids": [c["id"] for c in creations]}, ensure_ascii=False))


if __name__ == "__main__":
    main()

