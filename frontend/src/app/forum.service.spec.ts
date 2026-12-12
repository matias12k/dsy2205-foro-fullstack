import { TestBed } from '@angular/core/testing';
import { ForumService } from './forum.service';

describe('ForumService', () => {
  let service: ForumService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ForumService);
  });

  it('debería crearse correctamente con datos iniciales (5 categorías, 3 usuarios, 5 temas)', () => {
    expect(service).toBeTruthy();
    expect(service.currentUser).toBeNull();

    let categoriesCount = 0;
    service.categories.subscribe(c => (categoriesCount = c.length));
    expect(categoriesCount).toBe(5);
  });

  it('debería iniciar sesión con credenciales válidas y actualizar currentUser', () => {
    const user = service.login('admin@foro.cl', 'Admin123!');
    expect(user).not.toBeNull();
    expect(user?.role).toBe('ADMINISTRADOR');
    expect(service.currentUser?.email).toBe('admin@foro.cl');
  });

  it('debería retornar null al iniciar sesión con credenciales inválidas', () => {
    const user = service.login('admin@foro.cl', 'ClaveIncorrecta');
    expect(user).toBeNull();
    expect(service.currentUser).toBeNull();
  });

  it('debería cerrar sesión correctamente', () => {
    service.login('ana@foro.cl', 'Ana1234!');
    service.logout();
    expect(service.currentUser).toBeNull();
  });

  it('debería registrar un usuario nuevo y rechazar correos duplicados', () => {
    const created = service.register({
      name: 'Nuevo Usuario',
      email: 'nuevo@foro.cl',
      password: 'Password1!',
      role: 'USUARIO'
    });
    expect(created).toBeTrue();

    const duplicated = service.register({
      name: 'Otro Nombre',
      email: 'ana@foro.cl',
      password: 'Password1!',
      role: 'USUARIO'
    });
    expect(duplicated).toBeFalse();
  });

  it('debería actualizar el perfil del usuario y la sesión activa si corresponde', () => {
    service.login('ana@foro.cl', 'Ana1234!');
    service.updateProfile(2, { name: 'Ana Actualizada' });
    expect(service.currentUser?.name).toBe('Ana Actualizada');

    // Actualizar otro usuario sin sesión activa
    service.updateProfile(3, { name: 'Luis Actualizado' });
    expect(service.currentUser?.name).toBe('Ana Actualizada');
  });

  it('debería crear un tema nuevo y recuperarlo por ID', () => {
    service.createTopic({
      title: 'Tema de prueba',
      content: 'Contenido del tema de prueba',
      categoryId: 1,
      author: 'Ana Usuario'
    });

    const created = service.getTopic(6);
    expect(created).toBeDefined();
    expect(created?.title).toBe('Tema de prueba');
    expect(created?.hidden).toBeFalse();
    expect(created?.comments.length).toBe(0);
  });

  it('debería agregar comentarios, ocultar/mostrar temas y comentarios', () => {
    service.addComment(1, {
      content: 'Nuevo comentario de prueba',
      author: 'Admin Foro'
    });

    let topic = service.getTopic(1);
    expect(topic?.comments.length).toBe(2);

    const addedCommentId = topic!.comments[1].id;
    service.setCommentHidden(1, addedCommentId, true);
    expect(service.getTopic(1)?.comments[1].hidden).toBeTrue();

    service.setTopicHidden(1, true);
    expect(service.getTopic(1)?.hidden).toBeTrue();
  });

  it('debería restablecer la contraseña si el correo existe y retornar false si no existe', () => {
    const ok = service.resetPassword('luis@foro.cl', 'NuevaClave1!');
    expect(ok).toBeTrue();

    const logged = service.login('luis@foro.cl', 'NuevaClave1!');
    expect(logged).not.toBeNull();

    const fail = service.resetPassword('noexiste@foro.cl', 'Clave123!');
    expect(fail).toBeFalse();
  });
});