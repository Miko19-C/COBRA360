import { state, isSupervisor } from '../core/state.js';
import { icon } from '../core/icons.js';
import { esc, money, date } from '../core/format.js';
import { heading, empty, clientCell } from '../components/ui.js';
import { filtered, filters, pagination, sliced } from '../components/tables.js';
function origen(pago) {
  if (!pago.referencia_externa) return '<span class="badge green">Registro manual</span>';
  if (pago.referencia_externa.startsWith('CSV-')) return `<span class="badge blue">Extracto CSV</span><small>${esc(pago.referencia_externa)}</small>`;
  return '<span class="badge purple">Simulación PC2 (histórico)</span>';
}
export function paymentsPage() {
  const rows = filtered(state.pagos);
  const actions = `${isSupervisor() ? '<button class="btn" data-action="import-extract">Importar extracto CSV</button>' : ''}<button class="btn primary" data-action="new-payment">${icon('plus')} Registrar pago</button>`;
  return heading('Cada pago, un avance.', 'Consulta los abonos y su vínculo con las deudas y promesas.', actions) +
    `<section class="panel"><div class="table-toolbar"><strong class="section-label">ÚLTIMOS PAGOS REGISTRADOS</strong>${filters(false)}</div>${rows.length ? `<div class="table-wrap"><table><thead><tr><th>OPERACIÓN</th><th>CLIENTE</th><th>MONTO ABONADO</th><th>FECHA DE PAGO</th><th>PROMESA</th><th>ORIGEN</th></tr></thead><tbody>${sliced(rows).map(p => `<tr><td>#${p.id_pago}</td><td>${clientCell(p.cliente, p.nro_documento)}<small>${esc(p.producto)}</small></td><td class="money positive">${money(p.monto)}</td><td>${date(p.fecha_pago)}</td><td>${p.id_promesa ? `<span class="badge blue">Promesa #${p.id_promesa}</span>` : '<span class="muted">Pago sin promesa</span>'}</td><td>${origen(p)}</td></tr>`).join('')}</tbody></table></div>` : empty('Todavía no hay pagos', 'Registra un abono para actualizar el saldo de una deuda.')}${pagination(rows.length)}</section><p class="scope-note">Se muestran hasta los 100 pagos más recientes. Los extractos y los pagos manuales se validan y guardan en MySQL. Esta aplicación registra pagos, no transfiere dinero.</p>`;
}
