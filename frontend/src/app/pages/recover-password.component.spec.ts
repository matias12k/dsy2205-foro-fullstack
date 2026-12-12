import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RecoverPasswordComponent } from './recover-password.component';
import { ForumService } from '../forum.service';

describe('RecoverPasswordComponent', () => {
  let forumService: ForumService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecoverPasswordComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
  });

  it('debería crearse con el formulario inválido y sin alertas visibles', () => {
    const fixture = TestBed.createComponent(RecoverPasswordComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component).toBeTruthy();
    expect(component.form.invalid).toBeTrue();
    expect(component.error).toBeFalse();
    expect(component.success).toBeFalse();
  });

  it('no debería intentar restablecer si el formulario es inválido', () => {
    const resetSpy = spyOn(forumService, 'resetPassword');
    const fixture = TestBed.createComponent(RecoverPasswordComponent);
    const component = fixture.componentInstance;

    component.submit();
    expect(resetSpy).not.toHaveBeenCalled();
  });

  it('debería mostrar alerta de error si el correo no existe', () => {
    const fixture = TestBed.createComponent(RecoverPasswordComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'noexiste@foro.cl',
      password: 'NuevaClave1!'
    });
    component.submit();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.error).toBeTrue();
    expect(component.success).toBeFalse();
    expect(compiled.querySelector('.alert-danger')?.textContent).toContain('El correo no existe');
  });

  it('debería mostrar alerta de éxito y actualizar la contraseña si el correo existe', () => {
    const fixture = TestBed.createComponent(RecoverPasswordComponent);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'ana@foro.cl',
      password: 'NuevaClave1!'
    });
    component.submit();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.error).toBeFalse();
    expect(component.success).toBeTrue();
    expect(compiled.querySelector('.alert-success')?.textContent).toContain('Contraseña restablecida');
    expect(forumService.login('ana@foro.cl', 'NuevaClave1!')).not.toBeNull();
  });
});