import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { EntrepriseService } from './entreprise.service';
import { EquipeService } from './equipe.service';
import { ProjetService } from './projet.service';
import { ProjetDetailleService } from './projet-detaille.service';

const API = 'http://localhost:8080';

describe('Services HTTP (CRUD)', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function expectCrud(service: any, base: string, item: any) {
    let result: any;
    service.getAll().subscribe((r: any) => (result = r));
    const all = http.expectOne(`${API}/${base}/all`);
    expect(all.request.method).toBe('GET');
    all.flush([item]);
    expect(result).toEqual([item]);

    service.getById(1).subscribe((r: any) => (result = r));
    const one = http.expectOne(`${API}/${base}/get/1`);
    expect(one.request.method).toBe('GET');
    one.flush(item);
    expect(result).toEqual(item);

    service.add(item).subscribe();
    const add = http.expectOne(`${API}/${base}/add`);
    expect(add.request.method).toBe('POST');
    expect(add.request.body).toEqual(item);
    add.flush(item);

    service.update(item).subscribe();
    const upd = http.expectOne(`${API}/${base}/update`);
    expect(upd.request.method).toBe('PUT');
    upd.flush(item);

    service.delete(1).subscribe();
    const del = http.expectOne(`${API}/${base}/delete/1`);
    expect(del.request.method).toBe('DELETE');
    del.flush(null);
  }

  it('EntrepriseService appelle les 5 endpoints CRUD', () => {
    expectCrud(TestBed.inject(EntrepriseService), 'entreprise', { id: 1, nom: 'Esprit', adresse: 'Tunis' });
  });

  it('ProjetService appelle les 5 endpoints CRUD', () => {
    expectCrud(TestBed.inject(ProjetService), 'projet', { id: 1, sujet: 'DevOps' });
  });

  it('EquipeService appelle les endpoints CRUD et l affectation', () => {
    const s = TestBed.inject(EquipeService);
    expectCrud(s, 'equipe', { id: 1, nom: 'Alpha', specialite: 'Web' });
    s.assignToEntreprise(1, 2).subscribe();
    const req = http.expectOne(`${API}/equipe/assign-entreprise/1/2`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('ProjetDetailleService appelle les endpoints CRUD et l affectation', () => {
    const s = TestBed.inject(ProjetDetailleService);
    expectCrud(s, 'projet-detaille',
      { id: 1, description: 'd', technologie: 'Java', coutProvisoire: 10, dateDebut: '2027-01-01' });
    s.assignToProjet(1, 3).subscribe();
    const req = http.expectOne(`${API}/projet-detaille/assign-projet/1/3`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });
});
