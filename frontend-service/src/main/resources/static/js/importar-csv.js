(() => {
  const form = document.querySelector('#form-importar-csv');
  if (!form) return;
  const base = form.action;
  const input = document.querySelector('#csv-input');
  const boton = document.querySelector('#btn-procesar-csv');
  const error = document.querySelector('#csv-error');
  let estado = null;
  let procesando = true;

  function mostrarError(mensaje) {
    error.textContent = mensaje || '';
    error.hidden = !mensaje;
    if (mensaje) window.showToast(mensaje, 'error', { title: 'Importación interrumpida' });
  }

  function mostrar(actual) {
    estado = actual;
    if (!actual) return;
    document.querySelector('#csv-resultado').hidden = false;
    document.querySelector('#csv-progreso').textContent =
      `${actual.finalizada ? 'Finalizada' : actual.pausa ? 'En pausa' : 'En curso'}: ${actual.procesadas} de ${actual.total} filas procesadas.`;
    for (const clave of ['creados', 'actualizados', 'fallidas']) {
      document.querySelector(`#csv-${clave}`).textContent = actual[clave];
    }
    document.querySelector('#csv-cuentas').textContent = actual.cuentasCreadas;
    const credenciales = document.querySelector('#csv-credenciales');
    credenciales.hidden = actual.cuentasCreadas === 0;
    credenciales.href = `${base}/${actual.id}/credenciales`;
    const errores = document.querySelector('#csv-errores-descarga');
    errores.hidden = actual.fallidas === 0;
    errores.href = `${base}/${actual.id}/errores`;
    document.querySelector('#csv-errores-aviso').hidden = actual.fallidas === 0;
    const lista = document.querySelector('#csv-errores');
    lista.replaceChildren();
    actual.errores.forEach(e => {
      const item = document.createElement('li');
      item.textContent = `Fila ${e.fila}: ${e.mensaje}`;
      lista.appendChild(item);
    });
    input.disabled = !actual.finalizada;
    input.required = actual.finalizada;
    boton.textContent = actual.finalizada ? 'Procesar otro archivo' : 'Continuar importación';
    mostrarError(actual.pausa);
  }

  async function pedir(url, body) {
    const opciones = { credentials: 'same-origin', headers: { Accept: 'application/json' }, cache: 'no-store' };
    if (body !== undefined) {
      opciones.method = 'POST';
      opciones.body = body;
      const token = form.querySelector('input[name="_csrf"]');
      if (token) opciones.headers['X-CSRF-TOKEN'] = token.value;
    }
    const respuesta = await fetch(url, opciones);
    if (respuesta.status === 204) return null;
    if (respuesta.redirected || !respuesta.headers.get('content-type')?.includes('application/json')) {
      throw new Error('La sesión o el formulario vencieron. Recargá la página e iniciá sesión si corresponde.');
    }
    const datos = await respuesta.json();
    if (!respuesta.ok) throw new Error(datos.error || 'No se pudo procesar el archivo. Verificá que sea CSV y no supere los 20 MB.');
    return datos;
  }

  form.addEventListener('submit', async e => {
    e.preventDefault();
    if (procesando) return;
    procesando = true; boton.disabled = true; mostrarError(null);
    const etiquetaAnterior = boton.textContent;
    boton.textContent = 'Procesando…';
    form.setAttribute('aria-busy', 'true');
    try {
      if (!estado || estado.finalizada) {
        const datos = new FormData(form);
        mostrar(await pedir(base, datos));
      }
      while (estado && !estado.finalizada) {
        mostrar(await pedir(`${base}/${estado.id}/continuar`, new FormData()));
        if (estado.pausa) break;
      }
      if (estado?.finalizada) window.showToast(`Se procesaron ${estado.procesadas} filas. Cuentas creadas: ${estado.cuentasCreadas}. Filas con errores: ${estado.fallidas}.`, estado.fallidas ? 'warning' : 'success', { title: estado.fallidas ? 'Importación finalizada con observaciones' : 'Importación completada' });
    } catch (e) { mostrarError(e.message || 'Se interrumpió la conexión. Reintentá para continuar.'); }
    finally {
      procesando = false; boton.disabled = false;
      form.removeAttribute('aria-busy');
      boton.textContent = estado ? (estado.finalizada ? 'Procesar otro archivo' : 'Continuar importación') : etiquetaAnterior;
    }
  });

  // Recupera el trabajo de la sesión después de una recarga o una conexión interrumpida.
  boton.disabled = true;
  form.setAttribute('aria-busy', 'true');
  pedir(`${base}/estado`).then(mostrar).catch(e => mostrarError(e.message))
    .finally(() => { procesando = false; boton.disabled = false; form.removeAttribute('aria-busy'); });
})();
