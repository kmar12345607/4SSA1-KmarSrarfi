import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { EntreprisesComponent } from './entreprises/entreprises';
import { EquipesComponent } from './equipes/equipes';
import { ProjetsComponent } from './projets/projets';
import { ProjetsDetaillesComponent } from './projets-detailles/projets-detailles';
import { EntrepriseService } from '../services/entreprise.service';
import { EquipeService } from '../services/equipe.service';
import { ProjetService } from '../services/projet.service';
import { ProjetDetailleService } from '../services/projet-detaille.service';

function mockService(data: any[]) {
  return {
    getAll: vi.fn(() => of(data)),
    add: vi.fn(() => of({})),
    update: vi.fn(() => of({})),
    delete: vi.fn(() => of(null)),
  };
}

const entreprises = [{ id: 1, nom: 'Esprit', adresse: 'Tunis' }];
const equipes = [{ id: 1, nom: 'Alpha', specialite: 'Web', entreprise: { id: 1, nom: 'Esprit' } }];
const projets = [{ id: 1, sujet: 'DevOps' }];
const details = [{ id: 1, description: 'd', technologie: 'Java', coutProvisoire: 10, dateDebut: '2027-01-01', projet: { id: 1 } }];

let entSrv: any, eqSrv: any, prjSrv: any, pdSrv: any;

beforeEach(() => {
  entSrv = mockService(entreprises);
  eqSrv = mockService(equipes);
  prjSrv = mockService(projets);
  pdSrv = mockService(details);
  TestBed.configureTestingModule({
    providers: [
      { provide: EntrepriseService, useValue: entSrv },
      { provide: EquipeService, useValue: eqSrv },
      { provide: ProjetService, useValue: prjSrv },
      { provide: ProjetDetailleService, useValue: pdSrv },
    ],
  });
});

afterEach(() => vi.restoreAllMocks());

/** Teste le cycle complet d'une page CRUD : chargement, ajout, modification, suppression. */
function crudScenario(component: any, service: any, listName: string, item: any, field: string) {
  const fixture = TestBed.createComponent(component);
  const c: any = fixture.componentInstance;
  fixture.detectChanges(); // ngOnInit -> load()

  // Chargement de la liste et affichage dans le tableau
  expect(service.getAll).toHaveBeenCalled();
  expect(c[listName]()).toEqual([item]);
  expect((fixture.nativeElement as HTMLElement).querySelector('table')).not.toBeNull();

  // Ajout
  c.openAdd();
  expect(c.showForm()).toBe(true);
  expect(c.editMode()).toBe(false);
  fixture.detectChanges();
  c.update(field, 'nouvelle valeur');
  expect(c.current()[field]).toBe('nouvelle valeur');
  c.save();
  expect(service.add).toHaveBeenCalled();
  expect(c.showForm()).toBe(false);

  // Modification
  c.edit(item);
  expect(c.editMode()).toBe(true);
  expect(c.current().id).toBe(item.id);
  fixture.detectChanges();
  c.save();
  expect(service.update).toHaveBeenCalled();

  // Suppression confirmee puis annulee
  const confirmSpy = vi.spyOn(window, 'confirm').mockReturnValue(true);
  c.delete(1);
  expect(service.delete).toHaveBeenCalledWith(1);
  confirmSpy.mockReturnValue(false);
  c.delete(2);
  expect(service.delete).toHaveBeenCalledTimes(1);

  c.cancel();
  expect(c.showForm()).toBe(false);
  return { fixture, c };
}

describe('Pages CRUD', () => {
  it('EntreprisesComponent : charge, ajoute, modifie et supprime', () => {
    crudScenario(EntreprisesComponent, entSrv, 'entreprises', entreprises[0], 'nom');
  });

  it('ProjetsComponent : charge, ajoute, modifie et supprime', () => {
    crudScenario(ProjetsComponent, prjSrv, 'projets', projets[0], 'sujet');
  });

  it('EquipesComponent : CRUD et entreprise choisie envoyee au backend', () => {
    const { c } = crudScenario(EquipesComponent, eqSrv, 'equipes', equipes[0], 'nom');
    expect(c.entreprises()).toEqual(entreprises);
    c.edit(equipes[0]);
    expect(c.selectedEntrepriseId()).toBe(1);
    c.save();
    expect(eqSrv.update).toHaveBeenLastCalledWith(expect.objectContaining({ entreprise: { id: 1 } }));
    c.edit({ id: 2, nom: 'Beta', specialite: 'Data' });
    expect(c.selectedEntrepriseId()).toBeNull();
    c.save();
    expect(eqSrv.update).toHaveBeenLastCalledWith(expect.objectContaining({ entreprise: undefined }));
  });

  it('ProjetsDetaillesComponent : CRUD et projet choisi envoye au backend', () => {
    const { c } = crudScenario(ProjetsDetaillesComponent, pdSrv, 'projetsDetailles', details[0], 'technologie');
    expect(c.projets()).toEqual(projets);
    c.edit(details[0]);
    expect(c.selectedProjetId()).toBe(1);
    c.save();
    expect(pdSrv.update).toHaveBeenLastCalledWith(expect.objectContaining({ projet: { id: 1 } }));
    c.edit({ id: 2, description: 'x', technologie: 'Go', coutProvisoire: 5, dateDebut: '' });
    expect(c.selectedProjetId()).toBeNull();
    c.save();
    expect(pdSrv.update).toHaveBeenLastCalledWith(expect.objectContaining({ projet: undefined }));
  });

  it('affiche un message quand la liste est vide', () => {
    entSrv.getAll.mockReturnValue(of([]));
    const fixture = TestBed.createComponent(EntreprisesComponent);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Aucune entreprise');
  });
});
