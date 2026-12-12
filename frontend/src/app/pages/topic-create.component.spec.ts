import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { TopicCreateComponent } from './topic-create.component';
import { ForumService } from '../forum.service';

describe('TopicCreateComponent', () => {
  let forumService: ForumService;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopicCreateComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
    router = TestBed.inject(Router);
  });

  it('debería crearse con el formulario inválido y sin usuario activo por defecto', () => {
    const fixture = TestBed.createComponent(TopicCreateComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component).toBeTruthy();
    expect(component.form.invalid).toBeTrue();
    expect(component.user).toBeNull();
  });

  it('no debería crear un tema si el formulario es inválido o no hay sesión', () => {
    const createSpy = spyOn(forumService, 'createTopic');
    const fixture = TestBed.createComponent(TopicCreateComponent);
    const component = fixture.componentInstance;

    component.submit();
    expect(createSpy).not.toHaveBeenCalled();

    forumService.login('ana@foro.cl', 'Ana1234!');
    const loggedFixture = TestBed.createComponent(TopicCreateComponent);
    loggedFixture.componentInstance.submit();
    expect(createSpy).not.toHaveBeenCalled();
  });

  it('debería publicar un tema válido con el autor autenticado y redirigir a /forum', () => {
    const navigateSpy = spyOn(router, 'navigate');
    forumService.login('ana@foro.cl', 'Ana1234!');

    const fixture = TestBed.createComponent(TopicCreateComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.form.setValue({
      title: 'Consulta sobre Angular 19',
      categoryId: 1,
      content: '¿Cómo estructuran los tests unitarios con Karma y Jasmine?'
    });
    component.submit();

    const createdTopic = forumService.getTopic(6);
    expect(createdTopic).toBeDefined();
    expect(createdTopic?.title).toBe('Consulta sobre Angular 19');
    expect(createdTopic?.author).toBe('Ana Usuario');
    expect(navigateSpy).toHaveBeenCalledWith(['/forum']);
  });
});