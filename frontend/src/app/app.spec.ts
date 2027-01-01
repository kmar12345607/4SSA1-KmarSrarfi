import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClient()],
    }).compileComponents();
  });

  it('cree le composant principal', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('affiche la barre de navigation et la zone de contenu', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-navbar')).not.toBeNull();
    expect(el.querySelector('main.main-content')).not.toBeNull();
  });

  it('definit une route par page et redirige vers entreprises', () => {
    expect(routes.find(r => r.path === '')?.redirectTo).toBe('entreprises');
    expect(routes.map(r => r.path)).toEqual(
      expect.arrayContaining(['entreprises', 'equipes', 'projets', 'projets-detailles']));
  });
});
