import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AppComponent } from './app.component';
import { ForumService } from './forum.service';

describe('AppComponent', () => {
  let forumService: ForumService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
    router = TestBed.inject(Router);
  });

  it('debería crear el componente principal y mostrar enlace "Entrar" sin sesión activa', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(fixture.componentInstance).toBeTruthy();
    expect(compiled.querySelector('.navbar-brand')?.textContent).toContain('Foro Cloud');
    expect(compiled.textContent).toContain('Entrar');
    expect(compiled.textContent).not.toContain('Administración');
  });

  it('debería mostrar opciones de usuario autenticado sin enlace de Administración para rol USUARIO', () => {
    forumService.login('ana@foro.cl', 'Ana1234!');
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Nuevo tema');
    expect(compiled.textContent).toContain('Perfil');
    expect(compiled.textContent).toContain('Salir');
    expect(compiled.textContent).not.toContain('Administración');
  });

  it('debería mostrar enlace de Administración cuando inicia sesión un ADMINISTRADOR', () => {
    forumService.login('admin@foro.cl', 'Admin123!');
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Administración');
  });

  it('debería cerrar sesión y navegar a /login al ejecutar logout()', () => {
    const navigateSpy = spyOn(router, 'navigate');
    forumService.login('ana@foro.cl', 'Ana1234!');

    const fixture = TestBed.createComponent(AppComponent);
    fixture.componentInstance.logout();

    expect(forumService.currentUser).toBeNull();
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });
});