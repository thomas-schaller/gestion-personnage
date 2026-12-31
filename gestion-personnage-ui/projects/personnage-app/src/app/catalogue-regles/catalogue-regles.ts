import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AdministrationRegles,
  CapaciteRegle,
  DefinitionRegle,
  PERSONNAGE_API,
  RegleCatalogue,
} from '@thomas-schaller/personnage-core';
import { forkJoin } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

interface Brouillon {
  id: string;
  name: string;
  type: string;
  parameters: Record<string, string>;
  version: number | null;
}

const categories: Record<string, string> = {
  CREATION: 'Création',
  ATTRIBUTE_TEST: 'Test de caractéristique',
  SKILL_TEST: 'Test de compétence',
};

const types: Record<string, string> = {
  FIXED_VALUE: 'Valeur fixe',
  GENERATE_DICE: 'Génération par dés',
  ROLL_UNDER: 'Jet sous un seuil',
  ROLL_AGAINST_DIFFICULTY: 'Jet contre une difficulté',
};

const parametres: Record<string, string> = {
  value: 'Valeur',
  faces: 'Faces du dé',
  quantity: 'Nombre de dés',
  keep: 'Nombre de dés à conserver',
  defaultDifficulty: 'Difficulté par défaut',
};

@Component({
  selector: 'app-catalogue-regles',
  templateUrl: './catalogue-regles.html',
  styleUrl: './catalogue-regles.scss',
})
export class CatalogueRegles implements OnInit {
  private readonly api = new AdministrationRegles(inject(PERSONNAGE_API));
  private readonly destroyRef = inject(DestroyRef);
  private lectureReferences = 0;

  readonly regles = signal<RegleCatalogue[]>([]);
  readonly capacites = signal<CapaciteRegle[]>([]);
  readonly recherche = signal('');
  readonly categorie = signal('');
  readonly brouillon = signal<Brouillon | null>(null);
  readonly references = signal<string[] | null>(null);
  readonly erreurReferences = signal(false);
  readonly chargement = signal(false);
  readonly occupe = signal(false);
  readonly erreur = signal('');
  readonly succes = signal('');
  readonly confirmation = signal(false);
  readonly conflit = signal(false);

  readonly categories = computed(() => [...new Set(this.capacites().map((c) => c.category))]);
  readonly filtrees = computed(() => {
    const recherche = this.recherche().trim().toLocaleLowerCase();
    return this.regles().filter(
      (r) =>
        (!this.categorie() || r.category === this.categorie()) &&
        (!recherche || (r.name + ' ' + r.id).toLocaleLowerCase().includes(recherche)),
    );
  });
  readonly capacite = computed(() =>
    this.capacites().find((c) => c.type === this.brouillon()?.type),
  );
  readonly champs = computed(() => Object.entries(this.capacite()?.parameters ?? {}));
  readonly valide = computed(() => {
    const b = this.brouillon();
    return !!(
      b &&
      /^[A-Za-z0-9][A-Za-z0-9_-]{0,254}$/.test(b.id) &&
      b.name.trim() &&
      this.capacite() &&
      this.champs().every(([cle, p]) => {
        const saisie = b.parameters[cle];
        if (!saisie?.trim()) return false;
        const valeur = Number(saisie);
        return (
          Number.isInteger(valeur) &&
          (p.minimum === undefined || valeur >= p.minimum) &&
          (p.maximum === undefined || valeur <= p.maximum) &&
          (!p.allowedValues || p.allowedValues.includes(valeur))
        );
      })
    );
  });
  readonly supprimable = computed(
    () =>
      this.brouillon()?.version !== null &&
      this.brouillon() !== null &&
      this.references()?.length === 0 &&
      !this.occupe() &&
      !this.conflit(),
  );

  ngOnInit() {
    this.charger();
  }

  libelleCategorie(categorie: string) {
    return categories[categorie] ?? categorie;
  }

  libelleType(type: string) {
    return types[type] ?? type;
  }

  libelleParametre(cle: string) {
    return parametres[cle] ?? cle;
  }

  charger() {
    if (this.occupe() || this.chargement()) return;
    this.chargement.set(true);
    this.erreur.set('');
    forkJoin({ regles: this.api.lister(), capacites: this.api.capacites() })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ regles, capacites }) => {
          this.regles.set(regles);
          this.capacites.set(capacites);
          this.chargement.set(false);
          const courant = this.brouillon();
          if (courant && courant.version !== null) {
            const actualisee = regles.find((r) => r.id === courant.id);
            if (actualisee) this.selectionner(actualisee);
            else this.fermer();
          }
        },
        error: (e: unknown) => {
          this.chargement.set(false);
          this.signaler(e);
        },
      });
  }

  ajouter() {
    this.reinitialiserMessages();
    this.lectureReferences++;
    this.references.set(null);
    this.brouillon.set({ id: '', name: '', type: '', parameters: {}, version: null });
  }

  selectionner(regle: RegleCatalogue) {
    this.reinitialiserMessages();
    this.brouillon.set({
      id: regle.id,
      name: regle.name,
      type: regle.type,
      version: regle.version,
      parameters: Object.fromEntries(
        Object.entries(regle.parameters).map(([cle, valeur]) => [cle, String(valeur)]),
      ),
    });
    this.lireReferences(regle.id);
  }

  relireReferences() {
    const b = this.brouillon();
    if (b && b.version !== null) this.lireReferences(b.id);
  }

  private lireReferences(id: string) {
    const lecture = ++this.lectureReferences;
    this.references.set(null);
    this.erreurReferences.set(false);
    this.api
      .references(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (refs) => {
          if (lecture === this.lectureReferences) this.references.set(refs);
        },
        error: () => {
          if (lecture === this.lectureReferences) this.erreurReferences.set(true);
        },
      });
  }

  changerIdentifiant(id: string) {
    this.brouillon.update((b) => (b && b.version === null ? { ...b, id } : b));
  }

  changerNom(name: string) {
    this.brouillon.update((b) => (b ? { ...b, name } : b));
  }

  changerType(type: string) {
    this.brouillon.update((b) => (b ? { ...b, type, parameters: {} } : b));
  }

  changerParametre(cle: string, valeur: string) {
    this.brouillon.update((b) =>
      b ? { ...b, parameters: { ...b.parameters, [cle]: valeur } } : b,
    );
  }

  enregistrer() {
    const b = this.brouillon();
    if (!b || !this.valide() || this.occupe() || this.conflit()) return;
    const definition: DefinitionRegle = {
      name: b.name.trim(),
      type: b.type,
      parameters: Object.fromEntries(
        this.champs().map(([cle]) => [cle, Number(b.parameters[cle])]),
      ),
    };
    this.occupe.set(true);
    this.erreur.set('');
    const operation =
      b.version === null
        ? this.api.creer(b.id, definition)
        : this.api.modifier(b.id, b.version, definition);
    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (regle) => {
        this.regles.update((liste) =>
          [...liste.filter((r) => r.id !== regle.id), regle].sort((a, b) =>
            a.id.localeCompare(b.id),
          ),
        );
        this.occupe.set(false);
        this.selectionner(regle);
        this.succes.set('Règle enregistrée.');
      },
      error: (e: unknown) => {
        this.occupe.set(false);
        this.signaler(e);
      },
    });
  }

  demanderSuppression() {
    if (this.supprimable()) this.confirmation.set(true);
  }

  supprimer() {
    const b = this.brouillon();
    if (!b || b.version === null || !this.supprimable() || !this.confirmation()) return;
    this.occupe.set(true);
    this.erreur.set('');
    this.api
      .supprimer(b.id, b.version)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.regles.update((liste) => liste.filter((r) => r.id !== b.id));
          this.occupe.set(false);
          this.fermer();
          this.succes.set('Règle supprimée.');
        },
        error: (e: unknown) => {
          this.occupe.set(false);
          this.confirmation.set(false);
          this.signaler(e);
          this.lireReferences(b.id);
        },
      });
  }

  fermer() {
    this.lectureReferences++;
    this.brouillon.set(null);
    this.references.set(null);
    this.reinitialiserMessages();
  }

  private reinitialiserMessages() {
    this.erreur.set('');
    this.succes.set('');
    this.conflit.set(false);
    this.confirmation.set(false);
  }

  private signaler(e: unknown) {
    if (e instanceof HttpErrorResponse) {
      this.conflit.set(e.status === 409);
      const detail = typeof e.error?.detail === 'string' ? e.error.detail : '';
      this.erreur.set(
        e.status === 409
          ? 'La règle a changé. Rechargez le catalogue avant de reprendre votre modification.'
          : detail || 'Impossible de réaliser cette opération.',
      );
    } else {
      this.erreur.set('Impossible de contacter le service.');
    }
  }
}
