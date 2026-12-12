import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { TopicCardComponent } from './topic-card.component';
import { Topic } from '../models';

describe('TopicCardComponent', () => {
  const mockTopic: Topic = {
    id: 10,
    title: 'Arquitectura de Microservicios',
    content: 'Buenas prácticas en Spring Boot y Angular.',
    categoryId: 1,
    author: 'Ana Usuario',
    hidden: false,
    comments: []
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TopicCardComponent],
      providers: [provideRouter([])]
    }).compileComponents();
  });

  it('debería renderizar la categoría, título, contenido y autor de un tema visible', () => {
    const fixture = TestBed.createComponent(TopicCardComponent);
    const component = fixture.componentInstance;
    component.topic = { ...mockTopic, hidden: false };
    component.categoryName = 'Desarrollo Web';
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const article = compiled.querySelector('article') as HTMLElement;

    expect(component).toBeTruthy();
    expect(article.hidden).toBeFalse();
    expect(compiled.querySelector('.badge')?.textContent).toContain('Desarrollo Web');
    expect(compiled.querySelector('.card-title')?.textContent).toContain('Arquitectura de Microservicios');
    expect(compiled.querySelector('.card-text')?.textContent).toContain('Buenas prácticas en Spring Boot y Angular.');
    expect(compiled.textContent).toContain('Por Ana Usuario');
  });

  it('debería ocultar la tarjeta cuando topic.hidden es true', () => {
    const fixture = TestBed.createComponent(TopicCardComponent);
    const component = fixture.componentInstance;
    component.topic = { ...mockTopic, hidden: true };
    component.categoryName = 'Desarrollo Web';
    fixture.detectChanges();

    const article = (fixture.nativeElement as HTMLElement).querySelector('article') as HTMLElement;
    expect(article.hidden).toBeTrue();
  });
});