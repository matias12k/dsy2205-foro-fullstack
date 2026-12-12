import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { TopicDetailComponent } from './topic-detail.component';
import { ForumService } from '../forum.service';

describe('TopicDetailComponent', () => {
  function setup(id: string, loginEmail?: string, loginPass?: string) {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [TopicDetailComponent],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap({ id })
            }
          }
        }
      ]
    });

    const forumService = TestBed.inject(ForumService);
    if (loginEmail && loginPass) {
      forumService.login(loginEmail, loginPass);
    }

    const fixture = TestBed.createComponent(TopicDetailComponent);
    return { fixture, component: fixture.componentInstance, forumService };
  }

  it('debería cargar el tema correspondiente al parámetro de ruta y mostrar sus comentarios visibles', () => {
    const { fixture, component } = setup('1');
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.topic?.title).toBe('Angular y señales');
    expect(compiled.querySelector('h1')?.textContent).toContain('Angular y señales');
    expect(compiled.textContent).toContain('Empezaría de forma gradual.');
  });

  it('no debería renderizar contenido si el tema no existe', () => {
    const { fixture, component } = setup('999');
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.topic).toBeUndefined();
    expect(compiled.querySelector('article')).toBeNull();
  });

  it('no debería agregar comentarios si el formulario es inválido o no hay sesión activa', () => {
    const { component, forumService } = setup('1');
    const addCommentSpy = spyOn(forumService, 'addComment');

    component.comment();
    expect(addCommentSpy).not.toHaveBeenCalled();

    const logged = setup('1', 'ana@foro.cl', 'Ana1234!');
    const loggedSpy = spyOn(logged.forumService, 'addComment');
    logged.component.comment();
    expect(loggedSpy).not.toHaveBeenCalled();
  });

  it('debería agregar un comentario válido, actualizar el tema y reiniciar el formulario', () => {
    const { fixture, component } = setup('1', 'ana@foro.cl', 'Ana1234!');
    fixture.detectChanges();

    component.form.setValue({ content: 'Excelente aporte sobre señales en Angular 19.' });
    component.comment();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.topic?.comments.length).toBe(2);
    expect(component.form.controls.content.value).toBe('');
    expect(compiled.textContent).toContain('Excelente aporte sobre señales en Angular 19.');
  });

  it('debería permitir marcar un comentario como oculto en el servicio y actualizar la vista', () => {
    const { fixture, component, forumService } = setup('1', 'admin@foro.cl', 'Admin123!');
    forumService.setCommentHidden(1, 1, true);
    component.topic = forumService.getTopic(1);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.topic?.comments[0].hidden).toBeTrue();
    expect(compiled.textContent).not.toContain('Empezaría de forma gradual.');
  });
});