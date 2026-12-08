import { isDevMode } from '@angular/core';

export const API = isDevMode() ? '/api' : `${location.protocol}//${location.hostname}:8080`;

export function enderecoDaImagem(caminho: string | null): string {
  return caminho ? API + caminho : 'sem-foto.svg';
}
