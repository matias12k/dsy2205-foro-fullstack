import { FormControl } from '@angular/forms';
import { passwordStrength } from './password.validators';

describe('passwordStrength Validator', () => {
  it('debería retornar null si el control está vacío o es null', () => {
    expect(passwordStrength(new FormControl(''))).toBeNull();
    expect(passwordStrength(new FormControl(null))).toBeNull();
  });

  it('debería aceptar una contraseña que cumple las 6 reglas de seguridad', () => {
    const control = new FormControl('Segura123!');
    expect(passwordStrength(control)).toBeNull();
  });

  it('debería fallar si la contraseña tiene menos de 8 caracteres', () => {
    const result = passwordStrength(new FormControl('Abc1!'));
    expect(result).toEqual({
      passwordStrength: {
        minLength: false,
        maxLength: true,
        upper: true,
        lower: true,
        number: true,
        special: true
      }
    });
  });

  it('debería fallar si la contraseña supera los 20 caracteres', () => {
    const result = passwordStrength(new FormControl('Abcdefghijklmnop12345!'));
    expect(result?.['passwordStrength'].maxLength).toBeFalse();
  });

  it('debería fallar si falta mayúscula, minúscula, número o carácter especial', () => {
    expect(passwordStrength(new FormControl('sinmayus1!'))?.['passwordStrength'].upper).toBeFalse();
    expect(passwordStrength(new FormControl('SINMINUS1!'))?.['passwordStrength'].lower).toBeFalse();
    expect(passwordStrength(new FormControl('SinNumero!'))?.['passwordStrength'].number).toBeFalse();
    expect(passwordStrength(new FormControl('SinEspecial1'))?.['passwordStrength'].special).toBeFalse();
  });
});