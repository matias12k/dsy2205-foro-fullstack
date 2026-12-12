import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ForumComponent } from './forum.component';
import { ForumService } from '../forum.service';

describe('ForumComponent', () => {
  let forumService: ForumService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ForumComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    forumService = TestBed.inject(ForumService);
  });

  it('debería mostrar todos los temas visibles al iniciar', () => {
    const fixture = TestBed.createComponent(ForumComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const cards = compiled.querySelectorAll('app-topic-card');
    expect(cards.length).toBe(5);
  });

  it('debería filtrar los temas por categoría al seleccionar una categoría', () => {
    const fixture = TestBed.createComponent(ForumComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.selectCategory(2);
    fixture.detectChanges();

    const cards = (fixture.nativeElement as HTMLElement).querySelectorAll('app-topic-card');
    expect(component.selected).toBe(2);
    expect(cards.length).toBe(1);
    expect(cards[0].textContent).toContain('Modelos locales');
  });

  it('debería filtrar los temas por texto de búsqueda en el título', () => {
    const fixture = TestBed.createComponent(ForumComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.search.setValue('señales');
    fixture.detectChanges();

    const cards = (fixture.nativeElement as HTMLElement).querySelectorAll('app-topic-card');
    expect(cards.length).toBe(1);
    expect(cards[0].textContent).toContain('Angular y señales');
  });

  it('debería excluir temas marcados como ocultos', () => {
    forumService.setTopicHidden(1, true);
    const fixture = TestBed.createComponent(ForumComponent);
    fixture.detectChanges();

    const cards = (fixture.nativeElement as HTMLElement).querySelectorAll('app-topic-card');
    expect(cards.length).toBe(4);
  });

  it('debería resolver el nombre de categoría y devolver cadena vacía si no existe', () => {
    const fixture = TestBed.createComponent(ForumComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.categoryName(1)).toBe('Desarrollo Web');
    expect(component.categoryName(999)).toBe('');
  });
});