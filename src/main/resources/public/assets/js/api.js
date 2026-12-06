(function () {
  async function solicitar(ruta, metodo, datos) {
    const opciones = {
      method: metodo || 'GET',
      headers: {},
      credentials: 'same-origin'
    };

    if (datos !== undefined) {
      opciones.headers['Content-Type'] = 'application/json';
      opciones.body = JSON.stringify(datos);
    }

    const respuesta = await fetch(ruta, opciones);
    if (respuesta.status === 204) return null;

    const contenido = await respuesta.text();
    let resultado;
    if (contenido) {
      try {
        resultado = JSON.parse(contenido);
      } catch (error) {
        if (respuesta.ok) {
          throw new Error('El servidor devolvió una respuesta inválida.');
        }
      }
    }

    if (!respuesta.ok) {
      const mensaje = resultado && resultado.mensaje
        ? resultado.mensaje
        : 'No se pudo completar la solicitud. Inténtalo de nuevo.';
      const error = new Error(mensaje);
      error.status = respuesta.status;
      throw error;
    }

    return resultado;
  }

  window.apiHitoWorkSpace = { solicitar: solicitar };
})();
