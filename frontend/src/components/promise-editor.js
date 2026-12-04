import { state } from '../core/state.js';
import { esc, money, date } from '../core/format.js';
import { $ } from './ui.js';

export function promiseEditor(promise) {
  if (!promise) return;
  state.editingPromise = promise;
  $('#dialog-content').innerHTML = `<div class="dialog-header"><div><span class="eyebrow">SEGUIMIENTO DEL COMPROMISO</span><h2>Reprogramar promesa</h2><p>${esc(promise.cliente)}</p></div><button class="icon-button" data-action="close-dialog" aria-label="Cerrar formulario">✕</button></div><div class="payment-dialog"><p class="form-note">Importe actual: ${money(promise.monto_comprometido)}. Fecha: ${date(promise.fecha_compromiso)}. Solo se permiten cambios antes de registrar pagos.</p><form id="promise-edit-form"><label>Nuevo importe (S/)<input type="number" name="monto" min="0.01" step="0.01" max="${Number(promise.saldo_actual)}" value="${Number(promise.monto_comprometido).toFixed(2)}" required></label><label>Nueva fecha<input type="date" name="fecha" min="${state.catalogos.hoy}" value="${esc(String(promise.fecha_compromiso).slice(0,10))}" required></label><label>Motivo<textarea name="motivo" maxlength="300" required placeholder="Describe el acuerdo de reprogramación"></textarea></label><p id="promise-edit-error" class="form-error" role="alert"></p><button type="submit" class="btn primary full-width">Guardar reprogramación</button><button type="button" class="btn ghost full-width" data-action="undo-promise" data-id="${promise.id_promesa}">Deshacer última reprogramación</button><p class="form-note">Deshacer restaura el importe y la fecha anteriores. Los pagos confirmados no se revierten.</p></form></div>`;
  if (!$('#detail-dialog').open) $('#detail-dialog').showModal();
}
