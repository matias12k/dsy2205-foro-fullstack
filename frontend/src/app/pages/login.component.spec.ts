import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { LoginComponent } from './login.component';
import { ForumService } from '../forum.service';

describe('LoginComponent', () => {
  let forumService: ForumService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
    router = TestBed.inject(Router);
  });

  it('debería crearse con el formulario inválido por defecto', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component).toBeTruthy();
    expect(component.form.invalid).toBeTrue();
    expect(component.error).toBeFalse();
  });

  it('no debería intentar iniciar sesión si el formulario es inválido', () => {
    const loginSpy = spyOn(forumService, 'login');
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;

    component.submit();
    expect(loginSpy).not.toHaveBeenCalled();
  });

  it('debería mostrar alerta de error cuando las credenciales son incorrectas', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'ana@foro.cl',
      password: 'ClaveIncorrecta1!'
    });
    component.submit();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.error).toBeTrue();
    expect(compiled.querySelector('.alert-danger')?.textContent).toContain('Credenciales incorrectas');
  });

  it('debería redirigir a /forum cuando inicia sesión un USUARIO', () => {
    const navigateSpy = spyOn(router, 'navigate');
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'ana@foro.cl',
      password: 'Ana1234!'
    });
    component.submit();

    expect(component.error).toBeFalse();
    expect(navigateSpy).toHaveBeenCalledWith(['/forum']);
  });

  it('debería redirigir a /admin cuando inicia sesión un ADMINISTRADOR', () => {
    const navigateSpy = spyOn(router, 'navigate');
    const fixture = TestBed.createComponent(LoginComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'admin@foro.cl',
      password: 'Admin123!'
    });
    component.submit();

    expect(component.error).toBeFalse();
    expect(navigateSpy).toHaveBeenCalledWith(['/admin']);
  });
});