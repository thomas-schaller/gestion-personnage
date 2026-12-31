import {
  afterRenderEffect,
  ElementRef,
  viewChild,
  Component,
  computed,
  effect,
  inject,
  input,
  output,
  signal,
  untracked,
} from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { Creation, Guide, Lien, messageErreur, Action } from './gestion-personnage-api';
import {
  definitionDnd,
  fusionnerSchemas,
  groupeOrigines,
  libellerChoix,
  operationsOrigines,
  organiserOrigines,
  partiesOrigines,
  prochaineOrigines,
  schemaAffichage,
  schemaFinitions,
  schemaModifiable,
  valeursOrigines,
} from './origines-dnd';
import { erreursChoix } from './validation-creation';
import {
  PERSONNAGE_API,
  TIRAGE_CARACTERISTIQUES,
  ReferenceCreation,
  TIRAGE_TEST,
  donneesConfigurables,
  GroupeCreationConfigurable,
  ChampCreationConfigurable,
} from '@thomas-schaller/personnage-core';
import { HttpErrorResponse } from '@angular/common/http';
import { depenseExperience } from './choix-anneau-unique';
import {
  nettoyerBonus,
  problemesBonus,
  problemesTirage,
  reprendreTirages,
  tiragesCaracteristiques,
  valeurTirage,
} from './caracteristiques-dnd';
import { nettoyerDons } from './catalogues-creation';
import { ChampFiche } from './champ-fiche';
import { FicheFinalisee } from './fiche-finalisee';
import {
  consigneEtape,
  etapeAvecChoix,
  regrouperEtapes,
  titreEtape,
} from './presentation-creation';
import { EtapierCreation } from './etapier-creation';
import {
  aplatirEtapes,
  actionsEtape,
  libellesGuide,
  objet,
  schemaEtape,
  valeursAction,
} from './creation-guidee';

@Component({
  selector: 'app-fiche-externe',
  imports: [ChampFiche, FicheFinalisee, EtapierCreation],
  styleUrl: './fiche-externe.scss',
  template: `<section class="flex flex-col gap-4" aria-label="Fiche de personnage">
    <h3 class="text-xl">
      {{
        creation()?.name || nom()
          ? 'Fiche de ' + (creation()?.name || nom())
          : 'Créer un personnage'
      }}
    </h3>
    @if (erreur() && !action()) {
      <div #erreurChargement class="retour-erreur" role="alert" tabindex="-1">
        <p>{{ erreur() }}</p>
        @if (rechargementUtile() && !tirageConfigurable()) {
          <button type="button" (click)="charger()" [disabled]="busy()">
            Réessayer le chargement
          </button>
        }
      </div>
    }
    @if (busy()) {
      <p role="status">Échange avec le gestionnaire de personnages…</p>
    }
    @if (creation(); as creation) {
      <p>
        {{ creation.name }} —
        {{ creation.status === 'FINALIZED' ? 'Fiche finalisée' : 'Création en cours' }}
      </p>
      @if (creation.status === 'FINALIZED') {
        <p>
          La fiche finalisée est consultable. La modification après finalisation n’est pas encore
          proposée par le gestionnaire.
        </p>
        @if (ficheConfigurable(); as configurable) {
          <p>Version du système : {{ configurable.publication }}</p>
          @for (groupe of groupesConfigurables(configurable); track groupe.id) {
            <section class="rounded-lg border border-theme p-3">
              <h4>{{ groupe.label }}</h4>
              <dl>
                @for (champ of groupe.champs; track champ.id) {
                  <div class="flex justify-between gap-2">
                    <dt>{{ champ.label }}</dt>
                    <dd>{{ champ.value }}</dd>
                  </div>
                }
              </dl>
            </section>
          }
        } @else if (fiche(); as fiche) {
          <app-fiche-finalisee
            [value]="fiche"
            [systeme]="creation.system"
            [labels]="libelles()"
            [referenceId]="creation.id"
          >
            <div inventaire-complement><ng-content select="[inventaire-complement]" /></div>
          </app-fiche-finalisee>
        }
      } @else if (configurable(); as configurable) {
        <p>Version du système : {{ configurable.publication }}</p>
        <form
          (submit)="$event.preventDefault(); renommerConfigurable()"
          class="flex flex-col gap-2"
        >
          <label
            >Nom du personnage
            <input
              class="block w-full rounded border border-theme p-2"
              maxlength="120"
              [value]="nomConfigurable()"
              (input)="nomConfigurable.set($any($event.target).value)"
              [disabled]="busy() || !!tirageConfigurable()"
            />
          </label>
          <button
            type="submit"
            [disabled]="
              busy() ||
              !!tirageConfigurable() ||
              !nomConfigurable().trim() ||
              nomConfigurable().trim() === creation.name
            "
          >
            Enregistrer le nom
          </button>
        </form>
        @for (groupe of groupesConfigurables(configurable); track groupe.id) {
          <section class="rounded-lg border border-theme p-3">
            <h4 class="font-semibold">{{ groupe.label }}</h4>
            @for (champ of groupe.champs; track champ.id) {
              <div class="flex flex-col gap-1 my-2">
                <strong>{{ champ.label }} : {{ champ.value ?? 'À déterminer' }}</strong>
                @if (champ.dice.length) {
                  <span>Dés enregistrés : {{ champ.dice.join(', ') }}</span>
                }
                @if (champ.roll; as roll) {
                  <button
                    type="button"
                    class="rounded border border-theme p-2"
                    [disabled]="
                      busy() ||
                      !!tirageConfigurable() ||
                      !tirageDisponible() ||
                      creation.actions['roll-field']?.available === false
                    "
                    (click)="lancerConfigurable(groupe.id, champ)"
                  >
                    {{ champ.dice.length ? 'Relancer les dés' : 'Lancer les dés' }} ({{
                      roll.quantity
                    }}d{{ roll.faces }})
                  </button>
                }
              </div>
            }
          </section>
        }
        @if (!tirageDisponible()) {
          <p>Le service de tirage n’est pas configuré dans cette application.</p>
        }
        @if (tirageConfigurable(); as tirage) {
          <div role="status">
            Dés non enregistrés : {{ tirage.dice.join(', ') }}.
            <button
              type="button"
              [disabled]="busy() || conflitConfigurable()"
              (click)="reessayerTirageConfigurable()"
            >
              Réessayer l’enregistrement
            </button>
            <button type="button" [disabled]="busy()" (click)="charger()">
              Recharger la fiche et abandonner ce tirage
            </button>
          </div>
        }
        <button
          type="button"
          class="rounded border border-theme p-2"
          [disabled]="
            busy() || !!tirageConfigurable() || creation.actions['finalize']?.available !== true
          "
          (click)="finaliserConfigurable()"
        >
          Finaliser le personnage
        </button>
      } @else {
        @if (guide(); as guide) {
          @if (creation.system === 'DND_2024') {
            <dl
              aria-label="Résumé du personnage"
              class="grid gap-2 rounded-lg border border-theme p-3 responsive-two-columns"
            >
              @for (ligne of resume(); track ligne.titre) {
                <div>
                  <dt class="text-sm text-muted">{{ ligne.titre }}</dt>
                  <dd class="font-semibold">{{ ligne.valeur }}</dd>
                </div>
              }
            </dl>
          }
          <app-etapier-creation
            [steps]="parcoursAffiche()"
            [current]="etapeId()"
            [actionable]="etapesAccessibles()"
            [disabled]="busy()"
            (selectStep)="choisirEtape($event)"
          />
          @if (etape(); as etape) {
            <h4 class="text-lg font-semibold">{{ titreEtape(etape) }}</h4>
            @if (consigne()) {
              <p class="rounded-lg bg-surface p-3 text-sm">{{ consigne() }}</p>
            }
          }
          @if (!groupeOrigines(etapeId()) && actionsEtape().length > 1) {
            <label
              >Choix à renseigner
              <select
                class="block w-full rounded border border-theme p-2"
                [value]="actionId()"
                (change)="choisirAction($any($event.target).value)"
                [disabled]="busy()"
              >
                @for (action of actionsEtape(); track action.id) {
                  <option [value]="action.id">
                    {{
                      action.id === 'save-preparation'
                        ? 'Compléter les choix de cette étape'
                        : action.label
                    }}
                  </option>
                }
              </select>
            </label>
          }
          @if (experience(); as e) {
            <p role="status">
              Points d’expérience dépensés : {{ e.depense }} / {{ e.budget }}. Sélectionnez les
              rangs finaux souhaités ; le coût de chaque augmentation est indiqué dans les listes.
            </p>
          }
          @if (information()) {
            <p role="status">{{ information() }}</p>
          }
          @if (action(); as action) {
            <form (submit)="$event.preventDefault(); executer()" class="flex flex-col gap-3">
              @if (tirageAuxDes()) {
                <section
                  aria-label="Tirage des caractéristiques"
                  class="rounded-lg border border-theme p-3"
                >
                  <p>
                    Le service lance six fois quatre dés à six faces et conserve les trois meilleurs
                    dés de chaque tirage. Aucun dé n’est à saisir à la main.
                  </p>
                  @if (resultatsTirage().length) {
                    <ol
                      class="my-2 grid gap-2 responsive-two-columns"
                      aria-label="Résultats des dés"
                    >
                      @for (tirage of resultatsTirage(); track $index) {
                        <li>
                          Tirage {{ $index + 1 }} : {{ tirage.des.join(' + ') }} →
                          <strong>{{ tirage.valeur }}</strong> (trois meilleurs dés)
                        </li>
                      }
                    </ol>
                    <p>
                      Répartissez ces résultats dans les listes des caractéristiques ci-dessous,
                      puis choisissez les bonus d’historique.
                    </p>
                  }
                  <button
                    type="button"
                    class="mt-2 rounded border border-theme p-2"
                    [disabled]="busy()"
                    (click)="lancerDes()"
                  >
                    {{ resultatsTirage().length ? 'Relancer les dés' : 'Lancer les dés' }}
                  </button>
                  @if (resultatsTirage().length) {
                    <p class="mt-1 text-sm text-muted">
                      Relancer remplace les dés du formulaire et efface leur répartition. Les bonus
                      sont conservés.
                    </p>
                  }
                  @if (tirageLocal()) {
                    <p class="mt-1 text-sm">
                      Ces dés seront sauvegardés avec la fiche en cliquant sur « Enregistrer et
                      continuer ». Quitter ou recharger avant cet enregistrement abandonne ce
                      tirage.
                    </p>
                  }
                </section>
              }
              @if (parties().length) {
                @for (partie of parties(); track partie.id) {
                  <section
                    class="rounded-lg border border-theme p-3"
                    [attr.aria-label]="partie.titre"
                  >
                    <h5 class="mb-2 font-semibold">{{ partie.titre }}</h5>
                    @for (rappel of partie.rappels; track $index) {
                      <p class="mb-1 text-sm">{{ rappel }}</p>
                    }
                    @if (schemaModifiable(partie.schema)) {
                      <app-champ-fiche
                        [schema]="partie.affichage"
                        [compact]="true"
                        [label]="partie.titre"
                        [labels]="libelles()"
                        [value]="saisie()"
                        [disabled]="busy()"
                        (valueChange)="modifierSaisie($any($event))"
                      />
                    }
                  </section>
                }
              } @else if (schema(); as schema) {
                <app-champ-fiche
                  [schema]="schema"
                  [compact]="true"
                  label="Choix de cette étape"
                  [labels]="libelles()"
                  [value]="saisie()"
                  [disabled]="busy()"
                  (valueChange)="modifierSaisie($any($event))"
                />
              }
              @if (action.id === 'choose-background' || action.id === 'choose-class') {
                @if (detailsChoix().length) {
                  <dl aria-label="Détails du choix" class="rounded-lg bg-surface p-3">
                    @for (ligne of detailsChoix(); track ligne.titre) {
                      <div class="mb-2">
                        <dt class="font-semibold">{{ ligne.titre }}</dt>
                        <dd>{{ ligne.valeur }}</dd>
                      </div>
                    }
                  </dl>
                }
              }
              @if (problemesChoix().length) {
                <div
                  class="rounded-lg border border-theme p-3"
                  role="status"
                  id="validation-creation"
                >
                  <p class="font-semibold">Pour continuer, corrigez les choix suivants :</p>
                  <ul class="ml-5 list-disc">
                    @for (message of problemesChoix(); track $index) {
                      <li>{{ message }}</li>
                    }
                  </ul>
                </div>
              }
              <div
                #erreurFormulaire
                [hidden]="!erreur()"
                class="retour-erreur"
                role="alert"
                tabindex="-1"
              >
                <p class="font-semibold">L’enregistrement n’a pas abouti</p>
                <p>{{ erreur() }}</p>
                <p class="mt-1 text-sm">Vos choix sont conservés dans le formulaire.</p>
                @if (rechargementUtile()) {
                  <button type="button" (click)="charger()" [disabled]="busy()">
                    Recharger la fiche depuis le service
                  </button>
                }
              </div>
              <button
                type="submit"
                [attr.aria-describedby]="problemesChoix().length ? 'validation-creation' : null"
                class="rounded border border-theme p-2"
                [disabled]="busy() || action.available === false || !choixValides()"
              >
                {{
                  action.id === 'finalize' ? 'Finaliser le personnage' : 'Enregistrer et continuer'
                }}
              </button>
            </form>
          }
        }
      }
    } @else if (guide()) {
      @if (nom().trim()) {
        <p>
          Nom du personnage : <strong>{{ nom() }}</strong>
        </p>
      } @else {
        <label>
          Nom du personnage
          <input
            class="block w-full rounded border border-theme p-2"
            [value]="nomSaisi()"
            (input)="nomSaisi.set($any($event.target).value)"
            [disabled]="busy()"
            maxlength="120"
          />
        </label>
      }
      <button
        type="button"
        class="rounded border border-theme p-2"
        (click)="creer()"
        [disabled]="
          busy() ||
          !nomCreation() ||
          nomCreation().length > 120 ||
          guide()?.actions?.['create']?.available === false
        "
      >
        Commencer la création
      </button>
      <h4>Ouvrir une création ou une fiche existante</h4>
      <label
        >Personnage du gestionnaire<select
          class="block w-full rounded border border-theme p-2"
          [value]="choixExistant"
          (change)="choixExistant = $any($event.target).value"
          [disabled]="busy()"
        >
          <option value="">Choisir…</option>
          @for (existante of existantes(); track existante.id) {
            <option [value]="existante.id">
              {{ existante.name }} —
              {{ existante.status === 'FINALIZED' ? 'Finalisée' : 'En création' }}
            </option>
          }
        </select></label
      >
      @if (suite()) {
        <button type="button" [disabled]="busy()" (click)="chargerSuite()">
          Charger les suivantes
        </button>
      }
      <button
        type="button"
        class="rounded border border-theme p-2"
        [disabled]="busy() || !choixExistant"
        (click)="ouvrirExistante(choixExistant)"
      >
        Ouvrir la fiche sélectionnée
      </button>
    }
    <button
      type="button"
      class="rounded border border-theme p-2"
      [disabled]="busy()"
      (click)="fermer()"
    >
      Retour aux personnages
    </button>
  </section>`,
})
export class FicheExterne {
  nom = input.required<string>();
  nomSaisi = signal('');
  nomCreation = computed(() => this.nom().trim() || this.nomSaisi().trim());
  systeme = input.required<string>();
  referenceId = input<string | null>(null);
  referenceChange = output<ReferenceCreation>();
  finalized = output<ReferenceCreation>();
  saved = output<void>();
  cancelled = output<void>();
  private api = inject(PERSONNAGE_API);
  private des = inject(TIRAGE_CARACTERISTIQUES, { optional: true });
  private desConfigurables = inject(TIRAGE_TEST, { optional: true });
  tirageDisponible = () => !!this.desConfigurables;
  configurable = computed(() => donneesConfigurables(this.creation()?.data));
  ficheConfigurable = computed(() => donneesConfigurables(this.fiche()));
  nomConfigurable = signal('');
  tirageConfigurable = signal<{
    group: GroupeCreationConfigurable;
    field: string;
    dice: number[];
    version: number;
  } | null>(null);
  conflitConfigurable = computed(() => this.statutErreur() === 409);
  groupesConfigurables = (d: NonNullable<ReturnType<typeof donneesConfigurables>>) => [
    { id: 'CARACTERISTIQUES' as const, label: 'Caractéristiques', champs: d.attributes },
    { id: 'COMPETENCES' as const, label: 'Compétences', champs: d.skills },
  ];
  busy = signal(false);
  erreur = signal('');
  creation = signal<Creation | null>(null);
  guide = signal<Guide | null>(null);
  tirageLocal = signal<number[][] | null>(null);
  private creationAvecTirages = computed(() => {
    const creation = this.creation(),
      tirages = this.tirageLocal();
    if (!creation || !tirages) return creation;
    const data = objet(creation.data);
    return {
      ...creation,
      data: { ...data, donnees: { ...objet(data['donnees']), tiragesCaracteristiques: tirages } },
    };
  });
  private origineErreur = signal<'chargement' | 'operation' | null>(null);
  private statutErreur = signal<number | null>(null);
  private erreurFormulaire = viewChild<ElementRef<HTMLElement>>('erreurFormulaire');
  private erreurChargement = viewChild<ElementRef<HTMLElement>>('erreurChargement');
  rechargementUtile = computed(
    () => this.origineErreur() === 'chargement' || this.statutErreur() === 409 || !this.action(),
  );
  etapeId = signal('');
  information = signal('');
  fiche = signal<unknown>(null);
  existantes = signal<Creation[]>([]);
  actionId = signal('');
  saisie = signal<Record<string, unknown>>({});
  suite = signal(false);
  choixExistant = '';
  private modifiee = false;
  private listeLien: Lien | null = null;
  private offset = 0;
  actions = computed(() => {
    const courantes = this.creation()?.actions ?? {};
    return Object.values(this.guide()?.actions ?? {})
      .filter(
        (a) => !['create', 'set-identity', 'roll-attributes'].includes(a.id) && courantes[a.id],
      )
      .map((a) => ({ ...a, ...courantes[a.id], requestSchema: a.requestSchema }));
  });
  parcours = computed(() => {
    const steps = organiserOrigines(this.guide()?.steps ?? [], this.guide());
    return aplatirEtapes(steps).some((e) => e.actionIds.includes('finalize'))
      ? steps
      : [...steps, { id: 'FINALISER', label: 'Finaliser le personnage', actionIds: ['finalize'] }];
  });
  titreEtape = titreEtape;
  groupeOrigines = groupeOrigines;
  schemaModifiable = schemaModifiable;
  private libeller(v: unknown) {
    return libellerChoix(v, this.libelles());
  }
  resume = computed(() => {
    const origine = objet(objet(this.creation()?.data)['origin']);
    const nom = (type: 'classe' | 'historique' | 'espece', champ: string) =>
      String(
        definitionDnd(type, this.guide(), this.creation(), this.saisie())['nom'] ??
          (origine[champ] ? this.libeller(origine[champ]) : 'Non choisi'),
      );
    const identite = objet(
      objet(objet(objet(this.creation()?.data)['donnees'])['preparation'])['identite'],
    );
    const alignement =
      objet(objet(this.saisie()['preparation'])['identite'])['alignement'] ??
      identite['alignement'];
    return [
      { titre: 'Classe', valeur: nom('classe', 'characterClass') },
      { titre: 'Historique', valeur: nom('historique', 'background') },
      { titre: 'Espèce', valeur: nom('espece', 'species') },
      { titre: 'Alignement', valeur: alignement ? this.libeller(alignement) : 'Non choisi' },
    ];
  });
  detailsChoix = computed(() => {
    if (this.creation()?.system !== 'DND_2024') return [];
    const type = this.actionId() === 'choose-class' ? 'classe' : 'historique';
    const definition = definitionDnd(type, this.guide(), this.creation(), this.saisie()),
      config = objet(definition['configuration']);
    if (!Object.keys(config).length) return [];
    const noms = (v: unknown) =>
      Array.isArray(v) && v.length ? v.map((n) => this.libeller(n)).join(', ') : 'Aucune';
    if (type === 'classe')
      return [
        { titre: 'Formations en armures', valeur: noms(config['formationsArmures']) },
        { titre: 'Maîtrises d’armes', valeur: noms(config['maitrisesArmes']) },
      ];
    const id =
      this.saisie()['background'] ?? objet(objet(this.creation()?.data)['origin'])['background'];
    return [
      {
        titre: 'Caractéristiques de l’historique',
        valeur: noms(
          definition['abilities'] ??
            objet(objet(this.guide()?.options)['backgroundBonuses'])[String(id)],
        ),
      },
      { titre: 'Compétences acquises', valeur: noms(config['competencesMaitrisees']) },
      { titre: 'Outils acquis', valeur: noms(config['outilsMaitrises']) },
      {
        titre: 'Don accordé',
        valeur: config['donOrigine'] ? this.libeller(config['donOrigine']) : 'Aucun',
      },
    ];
  });
  parcoursAffiche = computed(() => regrouperEtapes(this.parcours(), this.guide()?.system));
  consigne = computed(() =>
    consigneEtape(this.etapeId(), this.guide(), this.creation(), this.libelles()),
  );
  etapes = computed(() => aplatirEtapes(this.parcours()));
  etape = computed(() => this.etapes().find((e) => e.id === this.etapeId()));
  etapesAccessibles = computed(() =>
    this.etapes()
      .filter((e) => etapeAvecChoix(e, this.actions(), this.guide(), this.creation()))
      .map((e) => e.id),
  );
  actionsEtape = computed(() =>
    groupeOrigines(this.etapeId())
      ? [this.action()!].filter(Boolean)
      : this.etape()
        ? actionsEtape(this.etape()!, this.actions())
        : this.actions(),
  );
  action = computed<Action | undefined>(() =>
    groupeOrigines(this.actionId())
      ? {
          id: this.actionId(),
          label: 'Enregistrer et continuer',
          href: '',
          method: 'GROUP',
          defaults: {},
        }
      : this.actions().find((a) => a.id === this.actionId()),
  );
  parties = computed(() =>
    groupeOrigines(this.etapeId())
      ? partiesOrigines(
          this.etapeId(),
          this.actions(),
          this.guide(),
          this.creation(),
          this.saisie(),
          this.libelles(),
        ).map((p) => ({ ...p, affichage: schemaAffichage(p.schema) }))
      : [],
  );
  tirageAuxDes = computed(
    () =>
      this.creation()?.system === 'DND_2024' &&
      this.actionId() === 'set-attributes' &&
      objet(this.saisie()['dnd'])['methode'] === 'TIRAGE_AUX_DES',
  );
  resultatsTirage = computed(() =>
    tiragesCaracteristiques(this.creationAvecTirages()).map((des) => ({
      des,
      valeur: valeurTirage(des),
    })),
  );
  schema = computed(() =>
    this.parties().length
      ? fusionnerSchemas(...this.parties().map((p) => p.schema))
      : this.action()
        ? schemaFinitions(
            schemaEtape(
              this.action()!,
              this.etapeId(),
              this.guide(),
              this.creationAvecTirages(),
              this.saisie(),
            ),
            this.etapeId(),
            this.guide(),
          )
        : undefined,
  );
  experience = computed(() =>
    this.actionId() === 'choose-experience'
      ? depenseExperience(this.guide(), this.creation(), this.saisie())
      : null,
  );
  problemesChoix = computed(() => {
    const messages = erreursChoix(this.schema(), this.saisie(), '', this.libelles()).map(
      (e) => e.message,
    );
    if (this.actionId() === 'set-attributes') {
      messages.push(...problemesTirage(this.saisie(), this.creationAvecTirages()));
      if (this.creation()?.system === 'DND_2024')
        messages.push(...problemesBonus(this.saisie(), this.schema()));
    }
    const e = this.experience();
    if (e && e.depense !== e.budget)
      messages.push(
        e.depense < e.budget
          ? `Expérience : dépensez encore ${e.budget - e.depense} point(s) (${e.depense} sur ${e.budget} dépensés).`
          : `Expérience : retirez ${e.depense - e.budget} point(s) de vos choix (${e.depense} pour un budget de ${e.budget}).`,
      );
    if (this.action()?.available === false) {
      const manques = objet(this.creation()?.data)['elementsManquants'];
      messages.push(
        ...(Array.isArray(manques) && manques.length
          ? manques.map(String)
          : [
              'Cette action n’est pas encore disponible. Complétez les étapes de création précédentes.',
            ]),
      );
    }
    return [...new Set(messages)];
  });
  choixValides = computed(() => this.problemesChoix().length === 0);
  libelles = computed(() => libellesGuide(this.guide()));
  constructor() {
    effect(() => {
      this.nom();
      this.referenceId();
      this.systeme();
      untracked(() => this.charger());
    });
    afterRenderEffect(() => {
      if (!this.erreur()) return;
      const element = (this.erreurFormulaire() ?? this.erreurChargement())?.nativeElement;
      element?.focus();
      element?.scrollIntoView?.({ block: 'center', behavior: 'smooth' });
    });
  }
  private appeler<T>(lien: Lien, body?: unknown) {
    return firstValueFrom(this.api.appeler<T>(lien, body));
  }
  async charger() {
    if (this.busy()) return;
    this.busy.set(true);
    this.erreur.set('');
    try {
      const reference = this.referenceId();
      if (reference) {
        await this.recevoir(
          await this.appeler<Creation>({
            href: `/api/v1/character-creations/${encodeURIComponent(reference)}`,
            method: 'GET',
          }),
        );
      } else if (this.creation()) {
        await this.recevoir(await this.appeler<Creation>(this.creation()!.links['self']));
      } else {
        const accueil = await this.appeler<{ links: Record<string, Lien> }>({
          href: '/api/v1',
          method: 'GET',
        });
        const guides = await this.appeler<Guide[]>(accueil.links['systems']);
        const identifiant = this.systeme();
        const guide = guides.find((g) => g.system === identifiant);
        if (!guide) {
          this.erreur.set('Ce système n’est pas disponible sur le gestionnaire.');
          return;
        }
        this.guide.set(guide);
        this.listeLien = guide.links['creations'];
        this.offset = 0;
        await this.lister(false);
      }
    } catch (erreur) {
      this.signalerErreur(erreur, 'chargement');
    } finally {
      this.busy.set(false);
    }
  }
  private async lister(ajouter: boolean) {
    if (!this.listeLien) return;
    const separateur = this.listeLien.href.includes('?') ? '&' : '?';
    const page = await this.appeler<{ items: Creation[]; limit: number }>({
      ...this.listeLien,
      href: `${this.listeLien.href}${separateur}offset=${this.offset}&limit=20`,
    });
    this.existantes.set(ajouter ? [...this.existantes(), ...page.items] : page.items);
    this.suite.set(page.items.length === 20);
    this.offset += page.items.length;
  }
  async chargerSuite() {
    await this.operation(() => this.lister(true));
  }
  private async recevoir(creation: Creation, reprendreNom = true) {
    if (
      creation.status !== 'FINALIZED' &&
      !creation.name.trim() &&
      this.nom().trim() &&
      reprendreNom
    ) {
      const nommer = creation.actions['set-identity'];
      if (nommer) {
        await this.appeler(nommer, { ...nommer.defaults, name: this.nom().trim() });
        await this.recevoir(await this.appeler<Creation>(creation.links['self']), false);
        this.modifiee = true;
        return;
      }
    }
    this.creation.set(creation);
    this.tirageLocal.set(null);
    this.tirageConfigurable.set(null);
    this.nomConfigurable.set(creation.name);
    if (creation.status === 'FINALIZED') {
      this.actionId.set('');
      this.fiche.set(await this.appeler(creation.links['sheet']));
    } else {
      this.guide.set(await this.appeler<Guide>(creation.links['guide']));
      if (this.configurable()) {
        this.actionId.set('');
        return;
      }
      const prochaine = this.etapes().find(
        (e) => e.id === prochaineOrigines(creation, this.guide(), this.actions(), this.libelles()),
      );
      if (prochaine && actionsEtape(prochaine, this.actions()).length)
        this.choisirEtape(prochaine.id);
      else {
        const recommandee =
          creation.nextActionIds.find((id) =>
            this.actions().some((a) => a.id === id && a.available !== false),
          ) ?? this.actions().find((a) => a.id === 'finalize' && a.available !== false)?.id;
        const etape = this.etapes().find((e) =>
          actionsEtape(e, this.actions()).some((a) => a.id === recommandee),
        );
        if (etape) this.choisirEtape(etape.id);
        else {
          this.etapeId.set('');
          this.choisirAction(
            recommandee ??
              this.actions().find((a) => a.id === 'finalize' && a.available !== false)?.id ??
              '',
          );
        }
      }
    }
  }
  choisirEtape(id: string) {
    const etape = this.etapes().find((e) => e.id === id);
    if (!etape) return;
    const actions = actionsEtape(etape, this.actions());
    if (!actions.length) return;
    this.etapeId.set(id);
    this.information.set('');
    if (groupeOrigines(id)) {
      this.erreur.set('');
      this.actionId.set(id);
      this.saisie.set(valeursOrigines(id, this.actions(), this.creation(), this.guide()));
      return;
    }
    const data = objet(this.creation()?.data);
    const recommandee =
      id === 'NOM_AGE' && this.creation()?.name.trim() && !objet(data['donnees'])['age']
        ? 'set-age'
        : id === 'VOCATION' && objet(data['origin'])['calling']
          ? 'choose-calling-skills'
          : undefined;
    this.choisirAction(
      actions.find((a) => a.id === recommandee)?.id ??
        actions.find((a) => a.id === 'set-attributes')?.id ??
        actions[0].id,
    );
  }
  choisirAction(id: string) {
    this.erreur.set('');
    this.information.set('');
    this.actionId.set(id);
    this.saisie.set(
      this.action() ? valeursAction(this.action()!, this.creationAvecTirages(), this.guide()) : {},
    );
  }
  modifierSaisie(valeur: Record<string, unknown>) {
    const preparation = objet(valeur['preparation']);
    const identite = objet(preparation['identite']);
    if (typeof identite['genre'] === 'string' && !identite['genre'].trim()) {
      valeur = {
        ...valeur,
        preparation: { ...preparation, identite: { ...identite, genre: null } },
      };
    }
    if (
      this.creation()?.system === 'THE_ONE_RING_2E' &&
      this.actionId() === 'choose-skills' &&
      valeur['primaryCombat'] !== this.saisie()['primaryCombat'] &&
      valeur['secondaryCombat'] === valeur['primaryCombat']
    ) {
      valeur = { ...valeur, secondaryCombat: undefined };
    }
    if (valeur['vertu']) {
      const v = objet(valeur['vertu']);
      valeur = {
        ...valeur,
        vertu: {
          ...v,
          favorites: v['vertu'] === 'MASTERY' ? (v['favorites'] ?? []) : [],
          seuil: v['vertu'] === 'PROWESS' ? v['seuil'] : null,
        },
      };
    }
    if (valeur['recompense']) {
      const r = objet(valeur['recompense']);
      if (r['recompense'] !== objet(this.saisie()['recompense'])['recompense'])
        valeur = { ...valeur, recompense: { ...r, cible: undefined, arme: null } };
      else if (r['cible'] !== 'ARME') valeur = { ...valeur, recompense: { ...r, arme: null } };
    }
    this.saisie.set(
      reprendreTirages(nettoyerBonus(nettoyerDons(valeur)), this.creationAvecTirages()),
    );
  }
  async lancerDes() {
    if (!this.tirageAuxDes()) return;
    const saisie = this.saisie();
    await this.operation(async () => {
      if (!this.des) throw new Error('Aucun service de tirage configuré.');
      let tirages: number[][];
      try {
        tirages = await firstValueFrom(this.des.tirerCaracteristiques());
      } catch (erreur) {
        if (erreur instanceof HttpErrorResponse && erreur.status === 404)
          throw new Error('Le service de tirage est introuvable.', { cause: erreur });
        if (erreur instanceof HttpErrorResponse && (erreur.status === 0 || erreur.status >= 500))
          throw new Error(
            'Le service n’a pas pu lancer les dés. Vérifiez la connexion puis réessayez ; vos choix sont conservés.',
            { cause: erreur },
          );
        throw erreur;
      }
      if (
        tirages.length !== 6 ||
        tirages.some((g) => g.length !== 4 || g.some((d) => !Number.isInteger(d) || d < 1 || d > 6))
      )
        throw new Error('Résultat de tirage invalide.');
      this.tirageLocal.set(tirages);
      const repartition = this.etapes().find(
        (e) =>
          e.id === 'ATTRIBUER_VALEURS' &&
          actionsEtape(e, this.actions()).some((a) => a.id === 'set-attributes'),
      );
      if (repartition) this.etapeId.set(repartition.id);
      this.choisirAction('set-attributes');
      this.saisie.set(
        reprendreTirages(
          {
            ...this.saisie(),
            dnd: { ...objet(saisie['dnd']), methode: 'TIRAGE_AUX_DES', scores: {} },
          },
          this.creationAvecTirages(),
        ),
      );
      this.information.set(
        'Les dés ont été lancés. Attribuez les six résultats, puis enregistrez la répartition.',
      );
    });
  }
  async creer() {
    await this.operation(async () => {
      const action = this.guide()?.actions['create'];
      if (
        !action ||
        action.available === false ||
        !this.nomCreation() ||
        this.nomCreation().length > 120
      )
        return;
      const creation = await this.appeler<Creation>(action, {
        ...action.defaults,
        name: this.nomCreation(),
      });
      this.creation.set(creation);
      this.modifiee = true;
      this.referenceChange.emit({ id: creation.id, system: creation.system });
      await this.recevoir(creation);
    });
  }
  async ouvrirExistante(id: string) {
    await this.operation(async () => {
      const creation = await this.appeler<Creation>({
        href: `/api/v1/character-creations/${encodeURIComponent(id)}`,
        method: 'GET',
      });
      this.referenceChange.emit({ id: creation.id, system: creation.system });
      await this.recevoir(creation);
    });
  }
  async lancerConfigurable(group: GroupeCreationConfigurable, champ: ChampCreationConfigurable) {
    const creation = this.creation();
    const action = creation?.actions['roll-field'];
    if (
      !creation ||
      !action ||
      action.available === false ||
      !champ.roll ||
      !this.desConfigurables ||
      this.tirageConfigurable()
    )
      return;
    await this.operation(async () => {
      const resultats = await firstValueFrom(this.desConfigurables!.tirerTest([champ.roll!]));
      if (resultats.length !== 1) throw new Error('Résultat de tirage invalide.');
      this.tirageConfigurable.set({
        group,
        field: champ.id,
        dice: resultats[0],
        version: creation.version,
      });
      await this.enregistrerTirageConfigurable(action);
    });
  }

  private async enregistrerTirageConfigurable(action: Action) {
    const tirage = this.tirageConfigurable();
    if (!tirage) return;
    const c = await this.appeler<Creation>(action, { ...action.defaults, ...tirage });
    this.modifiee = true;
    await this.recevoir(c);
  }

  async reessayerTirageConfigurable() {
    const action = this.creation()?.actions['roll-field'];
    if (!action || this.conflitConfigurable()) return;
    await this.operation(() => this.enregistrerTirageConfigurable(action));
  }

  async renommerConfigurable() {
    const action = this.creation()?.actions['set-identity'];
    const name = this.nomConfigurable().trim();
    if (!action || !name || this.tirageConfigurable()) return;
    await this.operation(async () => {
      const c = await this.appeler<Creation>(action, { ...action.defaults, name });
      this.modifiee = true;
      await this.recevoir(c);
    });
  }

  async finaliserConfigurable() {
    const action = this.creation()?.actions['finalize'];
    if (action?.available !== true || this.tirageConfigurable()) return;
    await this.operation(async () => {
      const c = await this.appeler<Creation>(action, action.defaults);
      this.modifiee = true;
      await this.recevoir(c);
      if (c.status === 'FINALIZED') this.finalized.emit({ id: c.id, system: c.system });
    });
  }

  async executer() {
    const action = this.action();
    if (!action || action.available === false || !this.choixValides()) return;
    const body = reprendreTirages(
      nettoyerBonus({ ...this.saisie(), ...action.defaults }),
      this.creationAvecTirages(),
    );
    const etapeAvant = this.etapeId();
    this.information.set('');
    await this.operation(async () => {
      if (groupeOrigines(etapeAvant)) {
        for (const op of operationsOrigines(etapeAvant, body, this.schema())) {
          const courante = this.actions().find((a) => a.id === op.id);
          if (!courante || courante.available === false)
            throw new Error(
              'Ce choix n’est pas encore disponible. Choisissez d’abord la classe et l’historique.',
            );
          const resultat = await this.appeler<Creation>(courante, {
            ...op.body,
            ...courante.defaults,
          });
          if (!resultat?.id || !resultat.links?.['self'])
            throw new Error(
              'Le gestionnaire n’a pas renvoyé la fiche actualisée. Rechargez la fiche avant de réessayer.',
            );
          this.modifiee = true;
          this.creation.set(resultat);
          this.information.set(
            'Les premiers choix sont enregistrés. Terminez l’enregistrement de cette étape pour poursuivre.',
          );
        }
      } else {
        await this.appeler(action, body);
        this.modifiee = true;
      }
      await this.recevoir(await this.appeler<Creation>(this.creation()!.links['self']));
      if (this.creation()?.status === 'FINALIZED')
        this.finalized.emit({ id: this.creation()!.id, system: this.creation()!.system });
      if (etapeAvant && this.etapeId() === etapeAvant && this.creation()?.status !== 'FINALIZED') {
        this.information.set(
          'Les choix sont enregistrés. Cette étape demande encore des informations avant de poursuivre.',
        );
      }
    });
    // Une erreur conserve les saisies ; une actualisation explicite recharge la version en cas de conflit.
  }
  private signalerErreur(erreur: unknown, origine: 'chargement' | 'operation') {
    this.origineErreur.set(origine);
    this.statutErreur.set(erreur instanceof HttpErrorResponse ? erreur.status : null);
    this.erreur.set(messageErreur(erreur));
  }
  fermer() {
    if (this.modifiee) this.saved.emit();
    else this.cancelled.emit();
  }
  private async operation(action: () => Promise<void>) {
    if (this.busy()) return;
    this.busy.set(true);
    this.erreur.set('');
    try {
      await action();
    } catch (erreur) {
      this.signalerErreur(erreur, 'operation');
    } finally {
      this.busy.set(false);
    }
  }
}
