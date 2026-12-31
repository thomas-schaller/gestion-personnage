import { Component, computed, effect, inject, input, linkedSignal, signal } from '@angular/core';
import { libelleChamp, messageErreur } from './gestion-personnage-api';
import {
  CatalogueTestsPersonnage,
  DefinitionTest,
  donneesConfigurables,
  PERSONNAGE_API,
  TestsPersonnageApi,
  TIRAGE_TEST,
} from '@thomas-schaller/personnage-core';
import { defer, take } from 'rxjs';
import { TestPersonnagePanel } from './test-personnage';
import { ValeurFiche } from './valeur-fiche';

const objet = (v: unknown): Record<string, unknown> =>
  v && typeof v === 'object' && !Array.isArray(v) ? (v as Record<string, unknown>) : {};
const liste = (v: unknown): unknown[] => (Array.isArray(v) ? v : []);

const DND = [
  ['FORCE', 'ATHLETISME'],
  ['DEXTERITE', 'ACROBATIES', 'ESCAMOTAGE', 'DISCRETION'],
  ['CONSTITUTION'],
  ['INTELLIGENCE', 'ARCANES', 'HISTOIRE', 'INVESTIGATION', 'NATURE', 'RELIGION'],
  ['SAGESSE', 'DRESSAGE', 'INTUITION', 'MEDECINE', 'PERCEPTION', 'SURVIE'],
  ['CHARISME', 'TROMPERIE', 'INTIMIDATION', 'REPRESENTATION', 'PERSUASION'],
];
const ANNEAU = [
  ['corps', 'PRESENCE', 'ATHLETISME', 'VIGILANCE', 'CHASSE', 'CHANT', 'ARTISANAT'],
  ['coeur', 'INSPIRATION', 'VOYAGE', 'INTUITION', 'SOINS', 'COURTOISIE', 'ART_GUERRE'],
  ['esprit', 'PERSUASION', 'DISCRETION', 'INSPECTION', 'EXPLORATION', 'ENIGMES', 'CONNAISSANCES'],
];

@Component({
  selector: 'app-fiche-finalisee',
  imports: [ValeurFiche, TestPersonnagePanel],
  styleUrl: './fiche-finalisee.scss',
  template: `
    @if (configurable(); as fiche) {
      <article class="fiche" aria-label="Fiche configurable">
        <header>
          <strong class="nom">{{ fiche.name }}</strong>
          <p>Version du système : {{ fiche.publication }}</p>
        </header>
        @if (erreurCatalogue()) {
          <p role="alert">{{ erreurCatalogue() }}</p>
          <button type="button" (click)="rechargerTests()">Recharger les tests</button>
        }
        <div class="rubriques">
          @for (groupe of groupesConfigurables(); track groupe.id) {
            <section class="rubrique">
              <h4>{{ groupe.label }}</h4>
              <dl class="competences">
                @for (champ of groupe.champs; track champ.id) {
                  <div>
                    <dt>{{ champ.label }}</dt>
                    <dd>
                      @if (definitionTest(groupe.id + ':' + champ.id); as test) {
                        <button
                          class="bouton-jet"
                          type="button"
                          [attr.aria-label]="groupe.action + champ.label"
                          (click)="ouvrirTest(groupe.id, test.id, 'Test de ' + champ.label, test)"
                        >
                          {{ champ.value }}
                        </button>
                      } @else {
                        {{ champ.value }}
                      }
                    </dd>
                  </div>
                }
              </dl>
              @if (selection(); as jet) {
                @if (jet.groupe === groupe.id) {
                  @for (actif of [jet]; track actif.id) {
                    <app-test-personnage
                      [creationId]="referenceId()!"
                      [version]="catalogue()!.version"
                      [test]="actif.test"
                      [label]="actif.label"
                      (fermer)="selection.set(null)"
                    />
                  }
                }
              }
            </section>
          }
        </div>
      </article>
    } @else if (systeme() === 'DND_2024' || systeme() === 'THE_ONE_RING_2E') {
      <article class="fiche" [attr.aria-label]="dnd() ? 'Fiche D&D' : 'Fiche Anneau Unique'">
        <header>
          <strong class="nom">{{ texte(f()['nom']) }}</strong>
          <dl class="identite">
            @for (ligne of identite(); track ligne[0]) {
              <div>
                <dt>{{ ligne[0] }}</dt>
                <dd>{{ texte(ligne[1]) }}</dd>
              </div>
            }
          </dl>
        </header>
        <dl class="statistiques">
          @for (ligne of statistiques(); track ligne[0]) {
            <div>
              <dt>{{ ligne[0] }}</dt>
              <dd>{{ texte(ligne[1]) }}</dd>
            </div>
          }
        </dl>
        @if (dnd()) {
          <p class="legende-maitrise">
            <span>○ Non maîtrisée</span>
            <span>● Maîtrisée</span>
            <span>★ Expertise</span>
          </p>
        }
        @if (erreurCatalogue()) {
          <p role="alert">{{ erreurCatalogue() }}</p>
          <button type="button" (click)="rechargerTests()">Recharger les tests</button>
        }
        <div class="caracteristiques">
          @for (groupe of groupes(); track groupe[0]) {
            <section class="caracteristique">
              <h4>{{ libelle(groupe[0]) }}</h4>
              <div class="score">
                <strong>{{ texte(scores()[groupe[0]]) }}</strong>
                @if (dnd()) {
                  @if (definitionTest('caracteristique:' + groupe[0]); as test) {
                    <button
                      class="bouton-jet"
                      type="button"
                      [attr.aria-label]="'Test de caractéristique : ' + libelle(groupe[0])"
                      (click)="
                        ouvrirTest(
                          groupe[0],
                          'caracteristique',
                          'Test de ' + libelle(groupe[0]),
                          test
                        )
                      "
                    >
                      Mod. {{ modificateur(scores()[groupe[0]]) }}
                    </button>
                  } @else {
                    <span>Mod. {{ modificateur(scores()[groupe[0]]) }}</span>
                  }
                  <span
                    class="sauvegarde"
                    [class.competence-maitrisee]="sauvegardesMaitrisees().has(groupe[0])"
                  >
                    <span
                      class="marque-maitrise"
                      role="img"
                      [attr.aria-label]="
                        sauvegardesMaitrisees().has(groupe[0]) ? 'Maîtrisée' : 'Non maîtrisée'
                      "
                      >{{ sauvegardesMaitrisees().has(groupe[0]) ? '●' : '○' }}</span
                    >
                    @if (definitionTest('sauvegarde:' + groupe[0]); as test) {
                      <button
                        class="bouton-jet"
                        type="button"
                        [attr.aria-label]="'Jet de sauvegarde : ' + libelle(groupe[0])"
                        (click)="
                          ouvrirTest(
                            groupe[0],
                            'sauvegarde',
                            'Sauvegarde de ' + libelle(groupe[0]),
                            test
                          )
                        "
                      >
                        JS {{ signe(sauvegardes()[groupe[0]]) }}
                      </button>
                    } @else {
                      JS {{ signe(sauvegardes()[groupe[0]]) }}
                    }
                  </span>
                } @else {
                  <span>SR {{ texte(seuils()[groupe[0]]) }}</span>
                }
              </div>
              <dl class="competences">
                @for (competence of groupe.slice(1); track competence) {
                  <div
                    [class.competence-maitrisee]="dnd() && maitrises().has(competence)"
                    [class.competence-expertise]="dnd() && expertises().has(competence)"
                  >
                    <dt>
                      @if (dnd()) {
                        <span
                          class="marque-maitrise"
                          role="img"
                          [attr.aria-label]="
                            expertises().has(competence)
                              ? 'Expertise'
                              : maitrises().has(competence)
                                ? 'Maîtrisée'
                                : 'Non maîtrisée'
                          "
                          >{{
                            expertises().has(competence)
                              ? '★'
                              : maitrises().has(competence)
                                ? '●'
                                : '○'
                          }}</span
                        >
                      }
                      {{ libelle(competence) }}
                      @if (!dnd() && favorites().includes(competence)) {
                        <span aria-label="Favorite">★</span>
                      }
                    </dt>
                    <dd>
                      @if (definitionTest('competence:' + competence); as test) {
                        <button
                          class="bouton-jet"
                          type="button"
                          [attr.aria-label]="'Test de compétence : ' + libelle(competence)"
                          (click)="
                            ouvrirTest(
                              groupe[0],
                              competence,
                              'Test de ' + libelle(competence),
                              test
                            )
                          "
                        >
                          {{
                            dnd()
                              ? signe(competences()[competence])
                              : rang(competences()[competence])
                          }}
                        </button>
                      } @else {
                        {{
                          dnd() ? signe(competences()[competence]) : rang(competences()[competence])
                        }}
                      }
                    </dd>
                  </div>
                }
              </dl>
              @if (selection(); as jet) {
                @if (jet.groupe === groupe[0]) {
                  @for (actif of [jet]; track actif.id) {
                    <app-test-personnage
                      [creationId]="referenceId()!"
                      [version]="catalogue()!.version"
                      [test]="actif.test"
                      [label]="actif.label"
                      (fermer)="selection.set(null)"
                    />
                  }
                }
              }
            </section>
          }
        </div>
        <div class="rubriques">
          @if (dnd()) {
            <section class="rubrique">
              <h4>Attaques</h4>
              @for (attaque of attaques(); track $index) {
                <div class="ligne">
                  <span>{{ texte(attaque['arme']) }}</span
                  ><strong
                    >{{ signe(attaque['bonusAttaque']) }} / {{ texte(attaque['desDegats']) }}
                    {{ signe(attaque['bonusDegats']) }}</strong
                  >
                </div>
              } @empty {
                <p>{{ texte(f()['armes']) }}</p>
              }
            </section>
          } @else {
            <section class="rubrique">
              <h4>Compétences de combat</h4>
              <dl class="competences">
                @for (competence of combats; track competence) {
                  <div>
                    <dt>{{ libelle(competence) }}</dt>
                    <dd>{{ rang(competences()[competence]) }}</dd>
                  </div>
                }
              </dl>
            </section>
          }
          @for (rubrique of rubriques(); track rubrique[0]) {
            <section class="rubrique">
              <h4>{{ rubrique[0] }}</h4>
              @if (items(rubrique[1]); as elements) {
                @for (element of elements; track $index) {
                  <p class="item-rubrique">{{ texte(element) }}</p>
                } @empty {
                  <p>—</p>
                }
              } @else {
                <p>{{ texte(rubrique[1]) }}</p>
              }
            </section>
          }
          @if (!dnd() && f()['combat']) {
            <section class="rubrique">
              <h4>Attirail de guerre</h4>
              @for (item of equipementCombat(); track $index) {
                <div class="ligne">
                  <span>{{ item.nom }}</span
                  ><strong>{{ item.valeurs }}</strong>
                </div>
              } @empty {
                <p>—</p>
              }
            </section>
          }
        </div>
        <section class="rubrique inventaire">
          <h4>Inventaire</h4>
          @for (element of equipement(); track $index) {
            <p class="item-rubrique">{{ texte(element) }}</p>
          }
          <ng-content select="[inventaire-complement]" />
        </section>
      </article>
    } @else {
      <app-valeur-fiche [value]="value()" [labels]="labels()" />
    }
  `,
})
export class FicheFinalisee {
  readonly referenceId = input<string | null>(null);
  readonly testsActifs = input(true);
  private readonly port = inject(TIRAGE_TEST, { optional: true });
  private readonly api = inject(PERSONNAGE_API, { optional: true });
  private readonly actualisation = signal(0);
  readonly catalogue = signal<CatalogueTestsPersonnage | null>(null);
  readonly erreurCatalogue = signal('');
  readonly selection = linkedSignal<{
    groupe: string;
    id: string;
    label: string;
    test: DefinitionTest;
  } | null>(() => {
    this.value();
    this.systeme();
    this.referenceId();
    this.catalogue();
    this.testsActifs();
    return null;
  });

  constructor() {
    effect((onCleanup) => {
      const id = this.referenceId();
      this.value();
      this.actualisation();
      this.catalogue.set(null);
      this.erreurCatalogue.set('');
      if (!this.testsActifs() || !id || !this.port || !this.api) return;
      const api = new TestsPersonnageApi(this.api, id);
      const abonnement = defer(() => api.consulter())
        .pipe(take(1))
        .subscribe({
          next: (catalogue) => this.catalogue.set(catalogue),
          error: (e: unknown) => this.erreurCatalogue.set(messageErreur(e)),
        });
      onCleanup(() => abonnement.unsubscribe());
    });
  }

  rechargerTests() {
    this.actualisation.update((n) => n + 1);
  }

  definitionTest(id: string): DefinitionTest | undefined {
    return this.catalogue()?.tests.find((test) => test.id === id);
  }

  ouvrirTest(groupe: string, id: string, label: string, test: DefinitionTest) {
    this.selection.set({ groupe, id, label, test });
  }
  value = input.required<unknown>();
  systeme = input.required<string>();
  labels = input<Record<string, string>>({});
  f = computed(() => objet(this.value()));
  configurable = computed(() => donneesConfigurables(this.value()));
  groupesConfigurables = computed(() => {
    const fiche = this.configurable();
    return [
      {
        id: 'caracteristique',
        label: 'Caractéristiques',
        action: 'Test de caractéristique : ',
        champs: fiche?.attributes ?? [],
      },
      {
        id: 'competence',
        label: 'Compétences',
        action: 'Test de compétence : ',
        champs: fiche?.skills ?? [],
      },
    ];
  });
  dnd = computed(() => this.systeme() === 'DND_2024');
  groupes = computed(() => (this.dnd() ? DND : ANNEAU));
  mecanique = computed(() => objet(this.f()['mecanique']));
  scores = computed(() => objet(this.f()[this.dnd() ? 'caracteristiques' : 'attributs']));
  sauvegardes = computed(() => objet(this.f()['jetsSauvegarde']));
  sauvegardesMaitrisees = computed(() => {
    const configuration = objet(objet(this.f()['classe'])['configuration']);
    if (Array.isArray(configuration['sauvegardesMaitrisees'])) {
      return new Set(liste(configuration['sauvegardesMaitrisees']));
    }
    // Les anciennes fiches ne contiennent pas toujours la configuration de classe.
    const bonus = this.mecanique()['bonusMaitrise'];
    return new Set(
      DND.map((groupe) => groupe[0]).filter((caracteristique) => {
        const score = this.scores()[caracteristique];
        const sauvegarde = this.sauvegardes()[caracteristique];
        return (
          typeof score === 'number' &&
          typeof sauvegarde === 'number' &&
          typeof bonus === 'number' &&
          bonus > 0 &&
          sauvegarde === Math.floor((score - 10) / 2) + bonus
        );
      }),
    );
  });
  autresMaitrises = computed(() => {
    const competences = new Set(DND.flatMap((groupe) => groupe.slice(1)));
    const armures = new Set(liste(this.f()['formationsArmures']));
    return [...this.maitrises()].filter(
      (valeur) => !competences.has(String(valeur)) && !armures.has(valeur),
    );
  });
  equipement = computed(() => liste(this.f()['equipement']));
  seuils = computed(() => objet(this.f()['seuilsReussite']));
  competences = computed(() => objet(this.f()[this.dnd() ? 'bonusCompetences' : 'competences']));
  maitrises = computed(() => new Set(liste(this.f()['maitrises'])));
  expertises = computed(() => new Set(liste(this.mecanique()['expertises'])));
  favorites = computed(() => liste(this.f()['favorites']));
  attaques = computed(() => liste(this.mecanique()['attaques']).map(objet));
  equipementCombat = computed(() => {
    const combat = objet(this.f()['combat']);
    return [...liste(combat['armes']), combat['armure'], combat['casque'], combat['bouclier']]
      .filter((v) => !!v)
      .map((v) => {
        const o = objet(v);
        const valeurs = [
          ['Dégâts', o['degats']],
          ['Blessure', o['blessure']],
          ['Protection', o['protection']],
          ['Parade', o['bonusParade']],
          ['Charge', o['charge']],
        ]
          .filter(([, valeur]) => valeur != null)
          .map(([label, valeur]) => label + ' ' + this.texte(valeur))
          .join(' · ');
        return { nom: this.texte(v), valeurs };
      });
  });
  combats = ['ARCS', 'EPEES', 'HACHES', 'LANCES'];
  identite = computed<[string, unknown][]>(() => {
    const f = this.f();
    return this.dnd()
      ? [
          ['Classe', f['classe']],
          ['Niveau', f['niveau']],
          ['Historique', f['historique']],
          ['Espèce', f['espece']],
          ['Alignement', f['alignement']],
          ['Expérience', f['experience']],
          ['Âge', f['age']],
          ['Genre', f['genre']],
        ]
      : [
          ['Culture', f['culture']],
          ['Vocation', f['vocation']],
          ['Âge', f['age']],
          ['Niveau de vie', f['niveauDeVie']],
          ['Avantage culturel', f['avantageCulturel']],
          ['Particularités', f['particularites']],
        ];
  });
  statistiques = computed<[string, unknown][]>(() => {
    const f = this.f(),
      m = this.mecanique(),
      d = objet(f['derivees']);
    return this.dnd()
      ? [
          ['CA', f['classeArmure']],
          ['PV', this.ressource(f['pointsVie'], m['pointsVieMaximum'])],
          ['Dé de vie', f['deVie']],
          ['Initiative', this.signe(f['initiative'])],
          ['Maîtrise', this.signe(m['bonusMaitrise'])],
          ['Vitesse (pieds)', m['vitessePieds']],
          ['Perception passive', f['perceptionPassive']],
        ]
      : [
          ['Endurance', this.ressource(f['endurance'], d['enduranceMax'])],
          ['Espoir', this.ressource(f['espoir'], d['espoirMax'])],
          ['Parade', f['parade']],
          ['Charge', f['charge']],
          ['Protection', f['protection']],
          ['Vaillance', f['vaillance']],
          ['Sagesse', f['sagesse']],
        ];
  });
  rubriques = computed<[string, unknown][]>(() => {
    const f = this.f(),
      m = this.mecanique();
    return this.dnd()
      ? [
          ['Capacités de classe', f['aptitudesClasse']],
          ['Dons', f['dons']],
          ['Maîtrises', this.autresMaitrises()],
          ['Formations en armures', f['formationsArmures']],
          ['Sorts', f['sorts']],
          ['Langues', f['langues']],
          ['Pièces d’or', m['piecesOr']],
          ['Apparence', f['apparence']],
          ['Personnalité', f['personnalite']],
          ['Passé', f['passe']],
          ['Présent', f['present']],
        ]
      : [
          ['Récompenses', f['recompenses']],
          ['Vertus', f['vertus']],
          ['Langues', f['langues']],
          ['Expérience acquise', f['experienceAcquise']],
        ];
  });
  libelle(nom: string): string {
    const special: Record<string, string> = {
      DEXTERITE: 'Dextérité',
      ATHLETISME: 'Athlétisme',
      DISCRETION: 'Discrétion',
      MEDECINE: 'Médecine',
      ENIGMES: 'Énigmes',
      EPEES: 'Épées',
      ART_GUERRE: 'Art de la guerre',
      coeur: 'Cœur',
    };
    const t = this.labels()[nom] ?? special[nom] ?? libelleChamp(nom);
    return t.charAt(0).toUpperCase() + t.slice(1);
  }
  items(v: unknown): unknown[] | null {
    return Array.isArray(v) ? v : null;
  }
  texte(v: unknown): string {
    if (v == null || v === '') return '—';
    if (Array.isArray(v)) return v.map((x) => this.texte(x)).join(', ') || '—';
    if (typeof v === 'object') {
      const o = objet(v);
      return this.texte(o['nom'] ?? o['libelle'] ?? o['identifiant'] ?? o['id']);
    }
    return typeof v === 'string' && /^[A-Z_]+$/.test(v) ? this.libelle(v) : String(v);
  }
  signe(v: unknown): string {
    return typeof v === 'number' ? (v >= 0 ? '+' : '') + v : '—';
  }
  modificateur(v: unknown): string {
    return this.signe(typeof v === 'number' ? Math.floor((v - 10) / 2) : null);
  }
  ressource(v: unknown, max: unknown): string {
    return max == null ? this.texte(v) : this.texte(v) + ' / ' + this.texte(max);
  }
  rang(v: unknown): string {
    const rangs = ['AUCUNE', 'NOVICE', 'APPRENTI', 'ADEPTE', 'EXPERT', 'MAITRE', 'LEGENDAIRE'];
    const n = typeof v === 'number' ? v : rangs.indexOf(String(v));
    return n >= 0 ? String(n) : this.texte(v);
  }
}
