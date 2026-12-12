import { TestBed } from '@angular/core/testing';
import { ProfileComponent } from './profile.component';
import { ForumService } from '../forum.service';

describe('ProfileComponent', () => {
  let forumService: ForumService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProfileComponent]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
  });

  it('no debería renderizar el formulario ni guardar cambios si no hay sesión activa', () => {
    const updateSpy = spyOn(forumService, 'updateProfile');
    const fixture = TestBed.createComponent(ProfileComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.user).toBeNull();
    expect(compiled.querySelector('form')).toBeNull();

    component.save();
    expect(updateSpy).not.toHaveBeenCalled();
  });

  it('debería precargar nombre y correo del usuario autenticado', () => {
    forumService.login('ana@foro.cl', 'Ana1234!');
    const fixture = TestBed.createComponent(ProfileComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.user?.email).toBe('ana@foro.cl');
    expect(component.form.getRawValue()).toEqual({
      name: 'Ana Usuario',
      email: 'ana@foro.cl',
      password: ''
    });
    expect(component.form.valid).toBeTrue();
  });

  it('debería actualizar nombre y correo conservando la contraseña cuando el campo password está vacío', () => {
    forumService.login('ana@foro.cl', 'Ana1234!');
    const fixture = TestBed.createComponent(ProfileComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.form.setValue({
      name: 'Ana Modificada',
      email: 'ana.nueva@foro.cl',
      password: ''
    });
    component.save();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.saved).toBeTrue();
    expect(compiled.querySelector('.alert-success')?.textContent).toContain('Perfil actualizado');
    expect(forumService.currentUser?.name).toBe('Ana Modificada');
    expect(forumService.currentUser?.password).toBe('Ana1234!');
  });

  it('debería actualizar también la contraseña cuando se ingresa una nueva clave válida', () => {
    forumService.login('luis@foro.cl', 'Luis1234!');
    const fixture = TestBed.createComponent(ProfileComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.form.setValue({
      name: 'Luis Modificado',
      email: 'luis@foro.cl',
      password: 'NuevaClave1!'
    });
    component.save();

    expect(component.saved).toBeTrue();
    expect(forumService.currentUser?.password).toBe('NuevaClave1!');
  });
});