"""Recette sur une pile Compose jetable (PostgreSQL, Angular et Dice Roller).

Usage : python scripts/recette_configurable.py URL before|after fichier-etat.json
Le fichier d'état est externe au conteneur ; aucun accès direct à la base.
"""
import json
import sys
from pathlib import Path

from playwright.sync_api import expect, sync_playwright
from smoke_api import call, change, historical_creations

ADMIN = "/admin/rule-systems/DEMO"
RULES = "/admin/rules"
CREATIONS = "/character-creations"
SYSTEMS = "/rule-systems"
BASE = sys.argv[1].rstrip("/")


def public_ids():
    return {system["system"] for system in call("GET", SYSTEMS)}


def creation_path(creation):
    return f"{CREATIONS}/{creation['id']}"


def reread(creation):
    return call("GET", creation_path(creation))


def ui_rule(page, ident, mechanic, parameters):
    page.get_by_role("button", name="Ajouter une règle").click()
    editor = page.locator("app-catalogue-regles form")
    editor.get_by_label("Identifiant").fill(ident)
    editor.get_by_label("Nom", exact=True).fill(ident)
    editor.get_by_label("Mécanique").select_option(mechanic)
    for label, value in parameters.items():
        # Les options d’un select imbriqué font aussi partie du texte de son label.
        field = editor.locator(
            f"xpath=.//label[normalize-space(text()[1]) = '{label}']/*[self::input or self::select]"
        )
        if field.evaluate("(element) => element.tagName") == "SELECT":
            field.select_option(str(value))
        else:
            field.fill(str(value))
    editor.get_by_role("button", name="Enregistrer", exact=True).click()
    expect(page.get_by_text("Règle enregistrée.", exact=True)).to_be_visible()


def ui_field(section, ident, label, minimum, maximum, creation, test):
    section.get_by_role("button", name="Ajouter une", exact=False).click()
    field = section.locator(".champ")
    for caption, value in (
        ("Identifiant", ident), ("Libellé", label),
        ("Minimum", minimum), ("Maximum", maximum),
    ):
        field.get_by_label(caption, exact=True).fill(str(value))
    field.get_by_label("Règle de création").select_option(creation)
    field.get_by_label("Règle de test").select_option(test)


def configure_and_create(page):
    page.goto(BASE)
    page.get_by_role("button", name="Catalogue de règles").click()
    ui_rule(page, "GEN", "GENERATE_DICE", {
        "Faces du dé": 6, "Nombre de dés": 4, "Nombre de dés à conserver": 3,
    })
    ui_rule(page, "FIXE", "FIXED_VALUE", {"Valeur": 40})
    ui_rule(page, "D20", "ROLL_AGAINST_DIFFICULTY", {
        "Faces du dé": 20, "Difficulté par défaut": 15,
    })
    ui_rule(page, "D100", "ROLL_UNDER", {"Faces du dé": 100})

    page.get_by_role("button", name="Systèmes de jeu").click()
    page.get_by_role("button", name="Ajouter un système").click()
    editor = page.locator("app-configuration-systemes form")
    editor.get_by_label("Identifiant").fill("DEMO")
    editor.get_by_label("Nom", exact=True).fill("Démo")
    ui_field(editor.locator(".groupe").filter(has_text="Caractéristiques"),
             "FORCE", "Force", 3, 18, "GEN", "D20")
    ui_field(editor.locator(".groupe").filter(has_text="Compétences"),
             "EXPLORATION", "Exploration", 0, 100, "FIXE", "D100")
    editor.get_by_role("button", name="Enregistrer le brouillon").click()
    expect(page.get_by_text("Brouillon", exact=True).first).to_be_visible()
    assert call("GET", ADMIN)["publishedVersion"] == 0
    assert "DEMO" not in public_ids()
    call("POST", CREATIONS, {"system": "DEMO", "name": "Refusé"}, 422)
    page.get_by_role("button", name="Publier une version").click()
    page.get_by_role("button", name="Confirmer la publication").click()
    expect(page.get_by_text("Version 1 publiée.", exact=True)).to_be_visible()
    assert "DEMO" in public_ids()

    page.get_by_role("button", name="Personnages", exact=True).click()
    form = page.locator("main > form")
    expect(form).to_be_visible()
    form.get_by_label("Nom", exact=True).fill("Arthur UI")
    form.locator("select").select_option("DEMO")
    form.get_by_role("button", name="Ouvrir", exact=True).click()
    with page.expect_response(lambda r: r.request.method == "POST"
                              and r.url.endswith("/api/v1" + CREATIONS)) as created:
        page.get_by_role("button", name="Commencer la création").click()
    assert created.value.status == 201
    initial = created.value.json()
    expect(page.get_by_text("Exploration : 40", exact=True)).to_be_visible()
    expect(page.get_by_role("button", name="Finaliser le personnage")).to_be_disabled()
    with page.expect_response(lambda r: r.url.endswith("/api/v1/rolls")) as roller:
        with page.expect_response(lambda r: r.request.method == "PUT"
                                  and r.url.endswith("/configurable/roll")) as rolled:
            page.get_by_role("button", name="Lancer les dés (4d6)").click()
    assert roller.value.ok and rolled.value.ok
    raw = roller.value.json()["groups"][0]["values"]
    result = rolled.value.json()
    assert result["data"]["attributes"][0]["dice"] == raw
    assert result["data"]["attributes"][0]["value"] == sum(sorted(raw)[-3:])
    assert result["id"] == initial["id"]
    page.get_by_role("button", name="Finaliser le personnage").click()
    expect(page.get_by_label("Fiche configurable")).to_be_visible()
    for label, faces in (("Test de caractéristique : Force", 20),
                         ("Test de compétence : Exploration", 100)):
        page.get_by_role("button", name=label, exact=True).click()
        panel = page.locator("app-test-personnage")
        with page.expect_response(lambda r: r.url.endswith("/tests/resolve")) as resolved:
            with page.expect_response(lambda r: r.url.endswith("/api/v1/rolls")) as dice:
                panel.get_by_role("button", name="Lancer les dés").click()
        assert dice.value.ok and resolved.value.ok
        assert dice.value.json()["groups"][0]["faces"] == faces
        expect(panel.get_by_role("status")).to_be_visible()
        panel.get_by_role("button", name="Fermer").click()
    return reread(initial)


def deterministic_sheet(name):
    draft = call("POST", CREATIONS, {"system": "DEMO", "name": name}, 201)
    call("POST", creation_path(draft) + "/configurable/finalize",
         {"version": draft["version"]}, 422)
    draft = change(draft, "configurable/roll",
                   {"group": "CARACTERISTIQUES", "field": "FORCE", "dice": [1, 4, 5, 6]})
    assert draft["data"]["attributes"][0]["value"] == 15
    return draft


def assert_tests(sheet, faces, difficulty, skill):
    path = creation_path(sheet) + "/tests"
    catalogue = call("GET", path)
    assert catalogue["version"] == sheet["version"]
    assert {t["id"] for t in catalogue["tests"]} == {
        "caracteristique:FORCE", "competence:EXPLORATION",
    }
    attribute = next(t for t in catalogue["tests"] if t["id"].startswith("caracteristique:"))
    assert attribute["options"][0]["defaut"] == str(difficulty)
    for test, die_faces, boundary, bonus, under in (
        ("caracteristique:FORCE", faces, difficulty - 15, 15, False),
        ("competence:EXPLORATION", 100, skill, 0, True),
    ):
        # Pour la v1, choisir explicitement 21 afin de tester les deux côtés du seuil.
        options = {"difficulte": "21"} if test.startswith("caracteristique:") and faces == 20 else {}
        if options:
            boundary = 6
        demand = {"version": sheet["version"], "test": test, "options": options}
        assert call("POST", path + "/prepare", demand)["groupes"] == [
            {"faces": die_faces, "quantity": 1}
        ]
        for roll, success in ((boundary, True), (boundary + (1 if under else -1), False)):
            response = call("POST", path + "/resolve", {"demande": demand, "des": [[roll]]})
            assert response["total"] == roll + bonus
            assert response["reussite"] is success
        call("POST", path + "/resolve", {"demande": demand, "des": [[die_faces + 1]]}, 422)
        stale = {**demand, "version": sheet["version"] - 1}
        call("POST", path + "/prepare", stale, 409)
    assert reread(sheet) == sheet


def finalize(draft):
    return call("POST", creation_path(draft) + "/configurable/finalize",
                {"version": draft["version"]}, 201)


def before(page):
    historical = historical_creations()
    ui = configure_and_create(page)
    draft = deterministic_sheet("Brouillon v1")
    old = finalize(deterministic_sheet("Fiche v1"))
    assert_tests(old, 20, 15, 40)
    v1 = call("GET", ADMIN + "/versions/1")
    # Les sauvegardes du catalogue ne consomment aucune publication métier.
    for i in range(10):
        rule = call("GET", RULES + "/FIXE")
        call("PUT", RULES + "/FIXE", {"version": rule["version"], "name": "FIXE",
             "type": "FIXED_VALUE", "parameters": {"value": 51 + i}})
        assert call("GET", ADMIN)["publishedVersion"] == 1
    rule = call("GET", RULES + "/D20")
    call("PUT", RULES + "/D20", {"version": rule["version"], "name": "D20",
         "type": "ROLL_AGAINST_DIFFICULTY", "parameters": {"faces": 100, "defaultDifficulty": 50}})
    assert call("GET", ADMIN + "/versions/1") == v1
    publication = call("POST", ADMIN + "/publish", {"version": call("GET", ADMIN)["version"]}, 201)
    assert publication["number"] == 2
    new = finalize(deterministic_sheet("Fiche v2"))
    assert new["data"]["skills"][0]["value"] == 60
    assert_tests(new, 100, 50, 60)
    assert reread(draft) == draft
    assert reread(old) == old
    assert_tests(old, 20, 15, 40)
    records = historical + [ui, draft, old, new]
    sheets = {creation_path(c) + "/configurable/sheet":
              call("GET", creation_path(c) + "/configurable/sheet") for c in (ui, old, new)}
    print("IHM, Dice Roller, publications v1 et v2, seuils et parcours historiques : OK")
    return {"creations": records, "sheets": sheets, "versions": [v1, publication],
            "draft": draft, "old": old, "new": new}


def after(page, state):
    assert {"DND_2024", "THE_ONE_RING_2E", "DEMO"} <= public_ids()
    for creation in state["creations"]:
        assert reread(creation) == creation
    for path, sheet in state["sheets"].items():
        assert call("GET", path) == sheet
    for version in state["versions"]:
        assert call("GET", ADMIN + f"/versions/{version['number']}") == version
    # Une reprise par référence doit rester liée à sa publication originelle.
    page.goto(BASE)
    form = page.locator("main > form")
    expect(form).to_be_visible()
    form.get_by_label("Identifiant de création (facultatif)").fill(state["draft"]["id"])
    form.get_by_role("button", name="Ouvrir", exact=True).click()
    expect(page.get_by_text("Version du système : 1", exact=True)).to_be_visible()
    expect(page.get_by_text("Exploration : 40", exact=True)).to_be_visible()
    page.get_by_role("button", name="Finaliser le personnage").click()
    expect(page.get_by_label("Fiche configurable")).to_be_visible()
    resumed = reread(state["draft"])
    assert_tests(resumed, 20, 15, 40)
    call("POST", ADMIN + "/archive", {"version": call("GET", ADMIN)["version"]})
    assert "DEMO" not in public_ids()
    call("POST", CREATIONS, {"system": "DEMO", "name": "Refusé"}, 422)
    assert_tests(state["old"], 20, 15, 40)
    assert_tests(state["new"], 100, 50, 60)
    assert call("GET", ADMIN + "/versions/1") == state["versions"][0]
    print("Redémarrage PostgreSQL, reprise, archivage et snapshots historiques : OK")


if __name__ == "__main__":
    phase, state_path = sys.argv[2], Path(sys.argv[3])
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        page = browser.new_page()
        try:
            if phase == "before":
                state_path.write_text(json.dumps(before(page), ensure_ascii=False))
            elif phase == "after":
                after(page, json.loads(state_path.read_text()))
            else:
                raise ValueError(f"Phase inconnue : {phase}")
        except Exception:
            print("Écran au moment de l’échec :", page.locator("body").inner_text(timeout=5000), flush=True)
            raise
        finally:
            browser.close()
