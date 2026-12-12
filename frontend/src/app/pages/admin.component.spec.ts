import { TestBed } from '@angular/core/testing';
import { AdminComponent } from './admin.component';
import { ForumService } from '../forum.service';

describe('AdminComponent', () => {
  let forumService: ForumService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminComponent]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
  });

  it('debería mostrar aviso de acceso restringido si no hay sesión o el usuario no es ADMINISTRADOR', () => {
    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    let compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.alert-warning')?.textContent).toContain(
      'Esta vista es exclusiva para administradores'
    );
    expect(compiled.querySelector('section.card')).toBeNull();

    forumService.login('ana@foro.cl', 'Ana1234!');
    const userFixture = TestBed.createComponent(AdminComponent);
    userFixture.detectChanges();

    compiled = userFixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.alert-warning')).not.toBeNull();
    expect(compiled.querySelector('section.card')).toBeNull();
  });

  it('debería mostrar el badge de Administrador y los temas/comentarios al iniciar sesión como ADMINISTRADOR', () => {
    forumService.login('admin@foro.cl', 'Admin123!');
    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.badge.text-bg-danger')?.textContent).toContain('Administrador');
    expect(compiled.querySelectorAll('section.card').length).toBe(5);
    expect(compiled.textContent).toContain('Angular y señales');
    expect(compiled.textContent).toContain('Luis Usuario: Empezaría de forma gradual.');
  });

  it('debería invocar setTopicHidden al hacer clic en el botón de moderación de publicación', () => {
    forumService.login('admin@foro.cl', 'Admin123!');
    const spy = spyOn(forumService, 'setTopicHidden').and.callThrough();

    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    const firstCard = (fixture.nativeElement as HTMLElement).querySelector('section.card') as HTMLElement;
    const topicBtn = Array.from(firstCard.querySelectorAll('button')).find(btn =>
      btn.textContent?.includes('publicación')
    ) as HTMLButtonElement;

    topicBtn.click();
    fixture.detectChanges();

    expect(spy).toHaveBeenCalledWith(1, true);
  });

  it('debería invocar setCommentHidden al hacer clic en el botón de moderación de comentario', () => {
    forumService.login('admin@foro.cl', 'Admin123!');
    const spy = spyOn(forumService, 'setCommentHidden').and.callThrough();

    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    const firstCard = (fixture.nativeElement as HTMLElement).querySelector('section.card') as HTMLElement;
    const commentBtn = Array.from(firstCard.querySelectorAll('button')).find(
      btn => btn.textContent?.trim() === 'Ocultar' || btn.textContent?.trim() === 'Mostrar'
    ) as HTMLButtonElement;

    commentBtn.click();
    fixture.detectChanges();

    expect(spy).toHaveBeenCalledWith(1, 1, true);
  });
});