import { formatarDataLocalIso } from './date.utils';

describe('date.utils', () => {
  it('deve formatar a data local no formato YYYY-MM-DD sem deslocamento UTC', () => {
    const data = new Date(2026, 11, 17, 23, 50, 0);
    expect(formatarDataLocalIso(data)).toBe('2026-12-17');
  });

  it('deve preencher com zero mês e dia menores que 10', () => {
    const data = new Date(2026, 0, 5, 8, 0, 0);
    expect(formatarDataLocalIso(data)).toBe('2026-01-05');
  });
});
