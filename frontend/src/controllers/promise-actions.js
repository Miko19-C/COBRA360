import { state } from '../core/state.js';
import { api } from '../services/api.js';
import { $, toast } from '../components/ui.js';
import { esc } from '../core/format.js';
import { promiseEditor } from '../components/promise-editor.js';

/** Coordina compromisos y bandeja; el servidor conserva las reglas de negocio. */
export async function promiseAction(action, button, refresh) {
  if (action === 'edit-promise') {
    promiseEditor(state.promesas.find(p => p.id_promesa === Number(button.dataset.id)));
  } else if (action === 'undo-promise') {
    button.disabled = true;
    const p = state.editingPromise;
    const data = await api(`/promesas/${p.id_promesa}/deshacer`, { method: 'POST', body: JSON.stringify({ version: p.version }) });
    $('#detail-dialog').close(); toast(data.message); await refresh();
  } else if (action === 'notifications') {
    const session = state.session;
    const rows = await api('/notificaciones');
    if (session !== state.session || !session?.authenticated) return;
    $('#dialog-content').innerHTML = `<div class="dialog-header"><h2>Actividad y notificaciones</h2><button class="icon-button" data-action="close-dialog" aria-label="Cerrar">✕</button></div><div class="payment-dialog">${rows.length ? rows.map(r => `<div class="history-item"><strong>${esc(r.tipo)}</strong><p>${esc(r.mensaje)}</p><small>${esc(r.creado)}</small></div>`).join('') : '<p>Tus pagos y reprogramaciones aparecerán aquí.</p>'}</div>`;
    if (!$('#detail-dialog').open) $('#detail-dialog').showModal();
  }
}

export function extractDialog() {
  $('#dialog-content').innerHTML = `<div class="dialog-header"><h2>Importar extracto de pagos</h2><button class="icon-button" data-action="close-dialog" aria-label="Cerrar">✕</button></div><div class="payment-dialog"><p>Selecciona un CSV UTF-8 separado por punto y coma. Máximo 200 abonos y 200 KB.</p><p class="form-note">Cabecera: referencia;id_deuda;id_promesa;monto_centavos;fecha<br>Fecha AAAAMMDD. id_promesa puede quedar vacío. Cada referencia debe ser única. El archivo se aplica completo o se rechaza sin guardar abonos.</p><form id="extract-form"><label>Archivo de pagos<input name="archivo" type="file" accept=".csv,text/csv" required></label><div id="extract-error" class="form-error" role="alert"></div><button type="submit" class="btn primary full-width">Validar e importar extracto</button></form></div>`;
  if (!$('#detail-dialog').open) $('#detail-dialog').showModal();
}
