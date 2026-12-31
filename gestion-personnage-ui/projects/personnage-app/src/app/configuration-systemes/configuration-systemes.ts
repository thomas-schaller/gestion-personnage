import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import {
  AdministrationRegles,
  AdministrationSystemes,
  ChampConfigurable,
  DefinitionSysteme,
  PERSONNAGE_API,
  PublicationSysteme,
  RegleCatalogue,
  SystemeAdministratif,
} from '@thomas-schaller/personnage-core';
import { forkJoin } from 'rxjs';

type Groupe = 'attributes' | 'skills';
type ChampSaisie = Omit<ChampConfigurable, 'minimum' | 'maximum'> & {
  minimum: string;
  maximum: string;
};
interface Brouillon {
  id: string;
  name: string;
  attributes: ChampSaisie[];
  skills: ChampSaisie[];
}

const statut: Record<SystemeAdministratif['status'], string> = {
  DRAFT: 'Brouillon',
  PUBLISHED: 'Publié',
  ARCHIVED: 'Archivé',
  HISTORICAL: 'Historique',
};

function champSaisie(champ: ChampConfigurable): ChampSaisie {
  return {
    id: champ.id,
    label: champ.label,
    minimum: String(champ.minimum),
    maximum: String(champ.maximum),
    creationRule: champ.creationRule ?? '',
    testRule: champ.testRule ?? '',
  };
}

function depuisSysteme(systeme: SystemeAdministratif): Brouillon {
  return {
    id: systeme.id,
    name: systeme.name,
    attributes: (systeme.attributes ?? []).map(champSaisie),
    skills: (systeme.skills ?? []).map(champSaisie),
  };
}

@Component({
  selector: 'app-configuration-systemes',
  templateUrl: './configuration-systemes.html',
  styleUrl: './configuration-systemes.scss',
})
export class ConfigurationSystemes implements OnInit {
  private readonly port = inject(PERSONNAGE_API);
  private readonly api = new AdministrationSystemes(this.port);
  private readonly apiRegles = new AdministrationRegles(this.port);
  private readonly destroyRef = inject(DestroyRef);
  private lecture = 0;

  readonly systemes = signal<SystemeAdministratif[]>([]);
  readonly regles = signal<RegleCatalogue[]>([]);
  readonly selection = signal<SystemeAdministratif | null>(null);
  readonly brouillon = signal<Brouillon | null>(null);
  readonly recherche = signal('');
  readonly chargement = signal(false);
  readonly occupe = signal(false);
  readonly erreur = signal('');
  readonly succes = signal('');
  readonly aRelire = signal(false);
  readonly confirmation = signal<'publish' | 'archive' | null>(null);
  readonly instantane = signal<PublicationSysteme | null>(null);
  readonly numero = signal('');
  readonly lecturePublication = signal(false);

  readonly groupes: { cle: Groupe; titre: string; singulier: string }[] = [
    { cle: 'attributes', titre: 'Caractéristiques', singulier: 'une caractéristique' },
    { cle: 'skills', titre: 'Compétences', singulier: 'une compétence' },
  ];

  readonly filtres = computed(() => {
    const recherche = this.recherche().trim().toLocaleLowerCase();
    return this.systemes().filter((s) =>
      (s.name + ' ' + s.id).toLocaleLowerCase().includes(recherche),
    );
  });

  readonly modifiable = computed(() => {
    const s = this.selection();
    return !!this.brouillon() && !s?.readOnly && s?.status !== 'ARCHIVED';
  });

  readonly modifie = computed(() => {
    const b = this.brouillon();
    const s = this.selection();
    return !!b && (!s || JSON.stringify(b) !== JSON.stringify(depuisSysteme(s)));
  });

  readonly creation = computed(() => this.regles().filter((r) => r.category === 'CREATION'));
  readonly testsCaracteristiques = computed(() =>
    this.regles().filter((r) => r.category === 'ATTRIBUTE_TEST'),
  );
  readonly testsCompetences = computed(() =>
    this.regles().filter((r) => r.category === 'SKILL_TEST'),
  );

  readonly valide = computed(() => {
    const b = this.brouillon();
    if (!b || !/^[A-Z][A-Z0-9_]{0,31}$/.test(b.id) || !b.name.trim()) return false;
    return this.groupes.every(({ cle }) => {
      const champs = b[cle];
      return (
        new Set(champs.map((c) => c.id)).size === champs.length &&
        champs.every(
          (c) =>
            c.id.trim() &&
            c.label.trim() &&
            this.entier(c.minimum) &&
            this.entier(c.maximum) &&
            Number(c.minimum) <= Number(c.maximum),
        )
      );
    });
  });

  readonly associationsCompletes = computed(() => {
    const b = this.brouillon();
    return (
      !!b &&
      this.groupes.every(
        ({ cle }) =>
          b[cle].length > 0 &&
          b[cle].every(
            (c) =>
              this.creation().some((r) => r.id === c.creationRule) &&
              this.tests(cle).some((r) => r.id === c.testRule),
          ),
      )
    );
  });

  readonly peutPublier = computed(
    () =>
      this.modifiable() &&
      !!this.selection() &&
      !this.modifie() &&
      this.valide() &&
      this.associationsCompletes() &&
      !this.aRelire() &&
      !this.occupe() &&
      !this.chargement(),
  );

  readonly peutArchiver = computed(
    () =>
      this.modifiable() &&
      !!this.selection() &&
      !this.modifie() &&
      !this.aRelire() &&
      !this.occupe() &&
      !this.chargement(),
  );

  ngOnInit() {
    this.charger();
  }

  libelleStatut(s: SystemeAdministratif) {
    return statut[s.status];
  }

  tests(groupe: Groupe) {
    return groupe === 'attributes' ? this.testsCaracteristiques() : this.testsCompetences();
  }

  associationCompatible(categorie: string, id: string) {
    return this.regles().some((r) => r.id === id && r.category === categorie);
  }

  descriptionParametres(parametres: Record<string, number>) {
    return Object.entries(parametres)
      .map(([cle, valeur]) => cle + ' : ' + valeur)
      .join(', ');
  }

  private entier(s: string) {
    return (
      !!s.trim() &&
      Number.isInteger(Number(s)) &&
      Number(s) >= -2147483648 &&
      Number(s) <= 2147483647
    );
  }

  charger() {
    if (this.occupe() || this.chargement()) return;
    this.chargement.set(true);
    this.erreur.set('');
    forkJoin({ systemes: this.api.lister(), regles: this.apiRegles.lister() })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ systemes, regles }) => {
          this.systemes.set(systemes);
          this.regles.set(regles);
          this.chargement.set(false);
          const id = this.selection()?.id;
          if (id) {
            const s = systemes.find((resultat) => resultat.id === id);
            if (s) this.selectionner(s);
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
    this.reinitialiser();
    this.selection.set(null);
    this.brouillon.set({ id: '', name: '', attributes: [], skills: [] });
  }

  selectionner(s: SystemeAdministratif) {
    this.reinitialiser();
    this.appliquer(s);
  }

  private appliquer(s: SystemeAdministratif) {
    this.selection.set(s);
    this.brouillon.set(depuisSysteme(s));
    this.numero.set(s.publishedVersion ? String(s.publishedVersion) : '');
    this.aRelire.set(false);
  }

  fermer() {
    this.reinitialiser();
    this.selection.set(null);
    this.brouillon.set(null);
  }

  changerIdentifiant(id: string) {
    if (!this.selection()) this.brouillon.update((b) => b && { ...b, id });
  }

  changerNom(name: string) {
    if (this.modifiable()) this.brouillon.update((b) => b && { ...b, name });
  }

  ajouterChamp(groupe: Groupe) {
    if (this.modifiable())
      this.brouillon.update(
        (b) =>
          b && {
            ...b,
            [groupe]: [
              ...b[groupe],
              { id: '', label: '', minimum: '0', maximum: '100', creationRule: '', testRule: '' },
            ],
          },
      );
  }

  retirerChamp(groupe: Groupe, index: number) {
    if (this.modifiable())
      this.brouillon.update(
        (b) =>
          b && {
            ...b,
            [groupe]: b[groupe].filter((_, i) => i !== index),
          },
      );
  }

  changerChamp(groupe: Groupe, index: number, cle: keyof ChampSaisie, valeur: string) {
    if (this.modifiable())
      this.brouillon.update(
        (b) =>
          b && {
            ...b,
            [groupe]: b[groupe].map((c, i) => (i === index ? { ...c, [cle]: valeur } : c)),
          },
      );
  }

  enregistrer() {
    const b = this.brouillon();
    const s = this.selection();
    if (
      !b ||
      !this.modifiable() ||
      !this.valide() ||
      !this.modifie() ||
      this.aRelire() ||
      this.occupe() ||
      this.chargement()
    )
      return;
    const conversion = (champs: ChampSaisie[]): ChampConfigurable[] =>
      champs.map((c) => ({
        ...c,
        minimum: Number(c.minimum),
        maximum: Number(c.maximum),
        creationRule: c.creationRule || null,
        testRule: c.testRule || null,
      }));
    const definition: DefinitionSysteme = {
      name: b.name.trim(),
      attributes: conversion(b.attributes),
      skills: conversion(b.skills),
    };
    const operation =
      s && s.version !== undefined
        ? this.api.modifier(s.id, s.version, definition)
        : this.api.creer(b.id, definition);
    this.debutOperation();
    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (resultat) => {
        this.actualiser(resultat);
        this.occupe.set(false);
        this.succes.set('Configuration de travail enregistrée.');
      },
      error: (e: unknown) => this.echecOperation(e),
    });
  }

  demanderPublication() {
    if (this.peutPublier()) this.confirmation.set('publish');
  }

  demanderArchivage() {
    if (this.peutArchiver()) this.confirmation.set('archive');
  }

  publier() {
    const s = this.selection();
    if (!s || s.version === undefined || !this.peutPublier() || this.confirmation() !== 'publish')
      return;
    this.debutOperation();
    this.api
      .publier(s.id, s.version)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (publication) => {
          this.instantane.set(publication);
          this.numero.set(String(publication.number));
          this.succes.set('Version ' + publication.number + ' publiée.');
          this.aRelire.set(true);
          // Une publication réussie ne doit jamais être répétée si la relecture échoue.
          this.api
            .consulter(s.id)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe({
              next: (courant) => {
                this.actualiser(courant);
                this.occupe.set(false);
              },
              error: (e: unknown) => {
                this.occupe.set(false);
                this.signaler(e);
                this.aRelire.set(true);
                this.erreur.set(
                  'Publication réussie, mais relecture impossible. Rechargez le catalogue.',
                );
              },
            });
        },
        error: (e: unknown) => this.echecOperation(e),
      });
  }

  archiver() {
    const s = this.selection();
    if (!s || s.version === undefined || !this.peutArchiver() || this.confirmation() !== 'archive')
      return;
    this.debutOperation();
    this.api
      .archiver(s.id, s.version)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (resultat) => {
          this.actualiser(resultat);
          this.occupe.set(false);
          this.succes.set('Système archivé.');
        },
        error: (e: unknown) => this.echecOperation(e),
      });
  }

  lirePublication() {
    const s = this.selection();
    const numero = Number(this.numero());
    if (!s || !Number.isInteger(numero) || numero < 1 || numero > (s.publishedVersion ?? 0)) return;
    const lecture = ++this.lecture;
    this.lecturePublication.set(true);
    this.instantane.set(null);
    this.erreur.set('');
    this.api
      .publication(s.id, numero)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (publication) => {
          if (lecture !== this.lecture) return;
          this.instantane.set(publication);
          this.lecturePublication.set(false);
        },
        error: (e: unknown) => {
          if (lecture !== this.lecture) return;
          this.lecturePublication.set(false);
          this.signaler(e);
        },
      });
  }

  private debutOperation() {
    this.lecture++;
    this.lecturePublication.set(false);
    this.occupe.set(true);
    this.erreur.set('');
    this.succes.set('');
    this.confirmation.set(null);
  }

  private actualiser(s: SystemeAdministratif) {
    this.systemes.update((liste) =>
      liste.some((x) => x.id === s.id) ? liste.map((x) => (x.id === s.id ? s : x)) : [...liste, s],
    );
    this.appliquer(s);
  }

  private echecOperation(e: unknown) {
    this.occupe.set(false);
    this.signaler(e);
  }

  private reinitialiser() {
    this.lecture++;
    this.lecturePublication.set(false);
    this.instantane.set(null);
    this.erreur.set('');
    this.succes.set('');
    this.aRelire.set(false);
    this.confirmation.set(null);
  }

  private signaler(e: unknown) {
    if (e instanceof HttpErrorResponse) {
      if (e.status === 409) {
        this.aRelire.set(true);
        this.erreur.set(
          'La configuration a changé. Rechargez le catalogue avant de reprendre la saisie.',
        );
      } else {
        this.erreur.set(
          typeof e.error?.detail === 'string' ? e.error.detail : 'Opération impossible.',
        );
      }
    } else {
      this.erreur.set('Impossible de contacter le service.');
    }
  }
}
