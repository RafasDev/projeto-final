/** Formata uma data no fuso horário local como YYYY-MM-DD (evita desvio UTC de toISOString). */
export function formatarDataLocalIso(data: Date = new Date()): string {
  const ano = data.getFullYear();
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${ano}-${mes}-${dia}`;
}
