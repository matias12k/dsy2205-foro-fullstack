import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RegisterComponent } from './register.component';
import { ForumService } from '../forum.service';

describe('RegisterComponent', () => {
  let forumService: ForumService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
    router = TestBed.inject(Router);
  });

  it('debería crearse con el formulario inválido y sin error inicial', () => {
    const fixture = TestBed.createComponent(RegisterComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component).toBeTruthy();
    expect(component.form.invalid).toBeTrue();
    expect(component.error).toBeFalse();
  });

  it('no debería registrar si el formulario es inválido', () => {
    const registerSpy = spyOn(forumService, 'register');
    const fixture = TestBed.createComponent(RegisterComponent);
    const component = fixture.componentInstance;

    component.submit();
    expect(registerSpy).not.toHaveBeenCalled();
  });

  it('debería mostrar error si el correo ya está registrado', () => {
    const fixture = TestBed.createComponent(RegisterComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      name: 'Ana Duplicada',
      email: 'ana@foro.cl',
      password: 'Password1!'
    });
    component.submit();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.error).toBeTrue();
    expect(compiled.querySelector('.alert-danger')?.textContent).toContain('El correo ya está registrado');
  });

  it('debería registrar un nuevo usuario y navegar a /login', () => {
    const navigateSpy = spyOn(router, 'navigate');
    const fixture = TestBed.createComponent(RegisterComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      name: 'Carlos Nuevo',
      email: 'carlos@foro.cl',
      password: 'Password1!'
    });
    component.submit();

    expect(component.error).toBeFalse();
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });
});