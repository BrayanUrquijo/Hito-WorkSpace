(function () {
      let proyectos = [];
      let proyectoActivoId = null;
      let filtroActual = 'todos';
      const api = window.apiHitoWorkSpace;

      function reemplazarProyecto(proyectoActualizado) {
        const indice = proyectos.findIndex(function (proyecto) {
          return proyecto.id === proyectoActualizado.id;
        });
        if (indice === -1) {
          proyectos.unshift(proyectoActualizado);
        } else {
          proyectos[indice] = proyectoActualizado;
        }
        proyectoActivoId = proyectoActualizado.id;
        renderizarResumen();
        renderizarLista();
        renderizarDetalle();
      }

      function mostrarError(error) {
        mostrarBannerRegla(error.message || 'No se pudo completar la operación.');
      }

      const documentoHtml = document.documentElement;
      const botonTema = document.getElementById('boton-tema');
      const iconoTema = document.getElementById('icono-tema');
      const textoTema = document.getElementById('texto-tema');

      function aplicarTema(oscuro) {
        if (oscuro) {
          documentoHtml.classList.add('dark');
          iconoTema.textContent = 'light_mode';
          textoTema.textContent = 'Modo claro';
        } else {
          documentoHtml.classList.remove('dark');
          iconoTema.textContent = 'dark_mode';
          textoTema.textContent = 'Modo oscuro';
        }
        try {
          localStorage.setItem('tema_hito_workspace', oscuro ? 'oscuro' : 'claro');
        } catch (error) {}
      }

      try {
        if (localStorage.getItem('tema_hito_workspace') === 'oscuro') {
          aplicarTema(true);
        }
      } catch (error) {}

      botonTema.addEventListener('click', function () {
        aplicarTema(!documentoHtml.classList.contains('dark'));
      });

      function calcularProgreso(proyecto) {
        const total = proyecto.tareas.length;
        if (total === 0) {
          return { completadas: 0, total: 0, porcentaje: 0 };
        }
        const completadas = proyecto.tareas.filter(function (tarea) {
          return tarea.estado === 'COMPLETADA';
        }).length;
        const porcentaje = Math.round((completadas / total) * 100);
        return { completadas: completadas, total: total, porcentaje: porcentaje };
      }

      function renderizarResumen() {
        const abiertos = proyectos.filter(function (proyecto) { return !proyecto.finalizado; }).length;
        const finalizados = proyectos.filter(function (proyecto) { return proyecto.finalizado; }).length;
        let totalTareas = 0;
        let totalCompletadas = 0;
        proyectos.forEach(function (proyecto) {
          const estadisticas = calcularProgreso(proyecto);
          totalTareas += estadisticas.total;
          totalCompletadas += estadisticas.completadas;
        });
        const porcentajeGlobal = totalTareas === 0 ? 0 : Math.round((totalCompletadas / totalTareas) * 100);

        document.getElementById('resumen-abiertos').textContent = abiertos + (abiertos === 1 ? ' abierto' : ' abiertos');
        document.getElementById('resumen-finalizados').textContent = finalizados + (finalizados === 1 ? ' finalizado' : ' finalizados');
        document.getElementById('resumen-porcentaje').textContent = porcentajeGlobal + '%';
        document.getElementById('resumen-barra').style.width = porcentajeGlobal + '%';
        document.getElementById('resumen-tareas').textContent = totalCompletadas + ' de ' + totalTareas + ' tareas completadas';
      }

      function renderizarLista() {
        const contenedor = document.getElementById('lista-proyectos');
        const estadoVacio = document.getElementById('estado-vacio');
        contenedor.textContent = '';

        const filtrados = proyectos.filter(function (proyecto) {
          if (filtroActual === 'abiertos') return !proyecto.finalizado;
          if (filtroActual === 'finalizados') return proyecto.finalizado;
          return true;
        });

        if (filtrados.length === 0) {
          estadoVacio.classList.remove('hidden');
          return;
        }
        estadoVacio.classList.add('hidden');

        filtrados.forEach(function (proyecto) {
          const estadisticas = calcularProgreso(proyecto);
          const activo = proyecto.id === proyectoActivoId;

          const tarjeta = document.createElement('div');
          tarjeta.setAttribute('role', 'button');
          tarjeta.setAttribute('tabindex', '0');
          tarjeta.setAttribute('data-component-id', 'card-interactive-neutral');
          tarjeta.setAttribute('data-component-type', 'card');
          tarjeta.setAttribute('data-component-variant', 'interactive');
          tarjeta.className = 'w-full rounded-md p-gutter-md backdrop-blur-md bg-light-surface-container-lowest/75 dark:bg-dark-surface-container/70 border transition-all duration-state-change ease-state-change cursor-pointer ' +
            (activo
              ? 'border-light-on-surface dark:border-dark-on-surface ring-2 ring-light-on-surface/20 dark:ring-dark-on-surface/20 shadow-md'
              : 'border-light-outline-variant/75 dark:border-dark-outline-variant/55 shadow-sm hover:border-light-on-surface dark:hover:border-dark-on-surface');

          const header = document.createElement('div');
          header.className = 'flex items-start justify-between gap-3 mb-3';

          const titulo = document.createElement('h3');
          titulo.setAttribute('data-design-text-token', 'title-md');
          titulo.className = 'font-title text-title-md text-light-on-surface dark:text-dark-on-surface';
          titulo.textContent = proyecto.nombre;

          const badge = document.createElement('span');
          badge.setAttribute('data-design-text-token', 'label-sm');
          if (proyecto.finalizado) {
            badge.className = 'inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-light-success-container dark:bg-dark-success-container text-light-on-success-container dark:text-dark-on-success-container font-label text-label-sm shrink-0';
            const icono = document.createElement('span');
            icono.className = 'material-symbols-outlined text-[14px]';
            icono.setAttribute('aria-hidden', 'true');
            icono.textContent = 'check';
            badge.appendChild(icono);
            badge.appendChild(document.createTextNode('Finalizado'));
          } else {
            badge.className = 'inline-flex items-center px-2.5 py-0.5 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-highest text-light-on-surface dark:text-dark-on-surface font-label text-label-sm shrink-0';
            badge.textContent = 'Abierto';
          }

          header.appendChild(titulo);
          header.appendChild(badge);
          tarjeta.appendChild(header);

          const meta = document.createElement('div');
          meta.className = 'flex items-center justify-between gap-2 mb-2';

          const conteo = document.createElement('span');
          conteo.setAttribute('data-design-text-token', 'body-md');
          conteo.className = 'font-body text-body-md tabular-nums text-light-on-surface-variant dark:text-dark-on-surface-variant';
          conteo.textContent = estadisticas.completadas + ' de ' + estadisticas.total + ' tareas completadas';

          const porcentaje = document.createElement('span');
          porcentaje.setAttribute('data-design-text-token', 'mono-md');
          porcentaje.className = 'font-mono text-mono-md tabular-nums ' + (proyecto.finalizado ? 'text-light-success dark:text-dark-success' : 'text-light-on-surface dark:text-dark-on-surface');
          porcentaje.textContent = estadisticas.porcentaje + '%';

          meta.appendChild(conteo);
          meta.appendChild(porcentaje);
          tarjeta.appendChild(meta);

          const barraFondo = document.createElement('div');
          barraFondo.className = 'w-full h-2 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-highest overflow-hidden';
          const barraProgreso = document.createElement('div');
          barraProgreso.className = 'h-full rounded-full transition-all duration-surface-enter ' + (proyecto.finalizado ? 'bg-light-success dark:bg-dark-success' : 'bg-light-inverse-surface dark:bg-dark-inverse-surface');
          barraProgreso.style.width = estadisticas.porcentaje + '%';
          barraFondo.appendChild(barraProgreso);
          tarjeta.appendChild(barraFondo);

          function seleccionar() {
            proyectoActivoId = proyecto.id;
            ocultarBannerRegla();
            renderizarLista();
            renderizarDetalle();
          }

          tarjeta.addEventListener('click', seleccionar);
          tarjeta.addEventListener('keydown', function (evento) {
            if (evento.key === 'Enter' || evento.key === ' ') {
              evento.preventDefault();
              seleccionar();
            }
          });

          contenedor.appendChild(tarjeta);
        });
      }

      function ocultarBannerRegla() {
        document.getElementById('aviso-regla').classList.add('hidden');
      }

      function mostrarBannerRegla(mensaje) {
        document.getElementById('aviso-regla-mensaje').textContent = mensaje;
        document.getElementById('aviso-regla').classList.remove('hidden');
      }

      function renderizarDetalle() {
        const panelDetalle = document.getElementById('panel-detalle');
        if (proyectos.length === 0) {
          panelDetalle.classList.add('hidden');
          return;
        }
        panelDetalle.classList.remove('hidden');
        const proyecto = proyectos.find(function (elemento) { return elemento.id === proyectoActivoId; }) || proyectos[0];
        if (!proyecto) return;

        const estadisticas = calcularProgreso(proyecto);
        document.getElementById('detalle-nombre').textContent = proyecto.nombre;
        document.getElementById('detalle-descripcion').textContent = proyecto.descripcion || 'Sin descripción adicional.';
        document.getElementById('detalle-conteo').textContent = estadisticas.completadas + ' de ' + estadisticas.total + ' tareas completadas';
        document.getElementById('detalle-porcentaje').textContent = estadisticas.porcentaje + '%';

        const barra = document.getElementById('detalle-barra');
        barra.style.width = estadisticas.porcentaje + '%';
        barra.className = 'h-full rounded-full transition-all duration-surface-enter ' + (proyecto.finalizado ? 'bg-light-success dark:bg-dark-success' : 'bg-light-inverse-surface dark:bg-dark-inverse-surface');

        const badge = document.getElementById('detalle-estado-badge');
        badge.textContent = '';
        if (proyecto.finalizado) {
          badge.className = 'inline-flex items-center gap-1 px-3 py-1 rounded-full bg-light-success-container dark:bg-dark-success-container text-light-on-success-container dark:text-dark-on-success-container font-label text-label-sm shrink-0';
          const ico = document.createElement('span');
          ico.className = 'material-symbols-outlined text-[15px]';
          ico.setAttribute('aria-hidden', 'true');
          ico.textContent = 'verified';
          badge.appendChild(ico);
          badge.appendChild(document.createTextNode('Finalizado'));
        } else {
          badge.className = 'inline-flex items-center px-3 py-1 rounded-full bg-light-surface-container-high dark:bg-dark-surface-container-highest text-light-on-surface dark:text-dark-on-surface font-label text-label-sm shrink-0';
          badge.textContent = 'Abierto';
        }

        const pendientes = estadisticas.total - estadisticas.completadas;
        document.getElementById('detalle-tareas-pendientes').textContent =
          pendientes === 0 ? 'Todo al día' : pendientes + (pendientes === 1 ? ' pendiente' : ' pendientes');

        const bannerFinalizado = document.getElementById('aviso-finalizado');
        const formTarea = document.getElementById('formulario-agregar-tarea');
        const formAvance = document.getElementById('formulario-registrar-avance');
        const footerAcciones = document.getElementById('detalle-footer-acciones');

        if (proyecto.finalizado) {
          bannerFinalizado.classList.remove('hidden');
          formTarea.classList.add('hidden');
          formAvance.classList.add('hidden');
          footerAcciones.classList.add('hidden');
        } else {
          bannerFinalizado.classList.add('hidden');
          formTarea.classList.remove('hidden');
          formAvance.classList.remove('hidden');
          footerAcciones.classList.remove('hidden');
        }

        const listaTareas = document.getElementById('detalle-lista-tareas');
        const sinTareas = document.getElementById('detalle-sin-tareas');
        listaTareas.textContent = '';

        if (proyecto.tareas.length === 0) {
          sinTareas.classList.remove('hidden');
        } else {
          sinTareas.classList.add('hidden');
          proyecto.tareas.forEach(function (tarea) {
            const fila = document.createElement('div');
            fila.className = 'flex flex-wrap sm:flex-nowrap items-center justify-between gap-3 p-3 rounded bg-light-surface-container-low/80 dark:bg-dark-surface-container-low/80 border border-light-outline-variant/60 dark:border-dark-outline-variant/50 transition-colors duration-state-change';

            const info = document.createElement('div');
            info.className = 'flex-1 min-w-0';

            const titulo = document.createElement('p');
            titulo.setAttribute('data-design-text-token', 'body-md');
            titulo.className = 'font-body text-body-md ' +
              (tarea.estado === 'COMPLETADA'
                ? 'line-through text-light-on-surface-variant dark:text-dark-on-surface-variant'
                : 'text-light-on-surface dark:text-dark-on-surface');
            titulo.textContent = tarea.titulo;
            info.appendChild(titulo);

            if (tarea.fechaLimite) {
              const fecha = document.createElement('span');
              fecha.setAttribute('data-design-text-token', 'mono-md');
              fecha.className = 'font-mono text-mono-md tabular-nums text-light-on-surface-variant dark:text-dark-on-surface-variant';
              fecha.textContent = 'Límite: ' + tarea.fechaLimite;
              info.appendChild(fecha);
            }

            const controles = document.createElement('div');
            controles.className = 'flex items-center gap-2 shrink-0';

            const select = document.createElement('select');
            select.setAttribute('aria-label', 'Estado de ' + tarea.titulo);
            select.disabled = proyecto.finalizado;
            select.className = 'rounded bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant px-2.5 py-1.5 font-label text-label-sm text-light-on-surface dark:text-dark-on-surface focus:border-light-on-surface focus:ring-1 focus:ring-light-on-surface disabled:opacity-60';

            [
              { valor: 'PENDIENTE', texto: 'Pendiente' },
              { valor: 'EN_PROGRESO', texto: 'En progreso' },
              { valor: 'COMPLETADA', texto: 'Completada' }
            ].forEach(function (op) {
              const option = document.createElement('option');
              option.value = op.valor;
              option.textContent = op.texto;
              if (tarea.estado === op.valor) option.selected = true;
              select.appendChild(option);
            });

            select.addEventListener('change', async function () {
              const estadoAnterior = tarea.estado;
              select.disabled = true;
              try {
                const actualizado = await api.solicitar(
                  '/api/proyectos/' + proyecto.id + '/tareas/' + tarea.id,
                  'PUT',
                  {
                    titulo: tarea.titulo,
                    fechaLimite: tarea.fechaLimite,
                    estado: select.value
                  });
                ocultarBannerRegla();
                reemplazarProyecto(actualizado);
              } catch (error) {
                select.value = estadoAnterior;
                mostrarError(error);
              } finally {
                select.disabled = false;
              }
            });

            controles.appendChild(select);

            if (!proyecto.finalizado) {
              const btnEliminar = document.createElement('button');
              btnEliminar.type = 'button';
              btnEliminar.setAttribute('aria-label', 'Eliminar tarea ' + tarea.titulo);
              btnEliminar.className = 'inline-flex items-center justify-center w-8 h-8 rounded text-light-error dark:text-dark-error hover:bg-light-error-container dark:hover:bg-dark-error-container transition-colors duration-state-change';
              const icoDel = document.createElement('span');
              icoDel.className = 'material-symbols-outlined text-[18px]';
              icoDel.setAttribute('aria-hidden', 'true');
              icoDel.textContent = 'delete';
              btnEliminar.appendChild(icoDel);

              btnEliminar.addEventListener('click', async function () {
                btnEliminar.disabled = true;
                try {
                  await api.solicitar(
                    '/api/proyectos/' + proyecto.id + '/tareas/' + tarea.id,
                    'DELETE');
                  const actualizado = await api.solicitar('/api/proyectos/' + proyecto.id);
                  ocultarBannerRegla();
                  reemplazarProyecto(actualizado);
                } catch (error) {
                  btnEliminar.disabled = false;
                  mostrarError(error);
                }
              });

              controles.appendChild(btnEliminar);
            }

            fila.appendChild(info);
            fila.appendChild(controles);
            listaTareas.appendChild(fila);
          });
        }

        const listaAvances = document.getElementById('detalle-lista-avances');
        listaAvances.textContent = '';
        document.getElementById('detalle-avances-conteo').textContent =
          proyecto.avances.length + (proyecto.avances.length === 1 ? ' nota' : ' notas');

        if (proyecto.avances.length === 0) {
          const vacioAvance = document.createElement('p');
          vacioAvance.setAttribute('data-design-text-token', 'body-md');
          vacioAvance.className = 'font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant';
          vacioAvance.textContent = 'Aún no hay notas de avance registradas.';
          listaAvances.appendChild(vacioAvance);
        } else {
          proyecto.avances.forEach(function (av) {
            const item = document.createElement('div');
            item.className = 'flex flex-col sm:flex-row sm:items-baseline justify-between gap-1 p-3 rounded bg-light-surface-container-low/70 dark:bg-dark-surface-container-low/70 border border-light-outline-variant/50 dark:border-dark-outline-variant/40';
            const nota = document.createElement('p');
            nota.setAttribute('data-design-text-token', 'body-md');
            nota.className = 'font-body text-body-md text-light-on-surface dark:text-dark-on-surface';
            nota.textContent = av.nota;
            const fecha = document.createElement('span');
            fecha.setAttribute('data-design-text-token', 'mono-md');
            fecha.className = 'font-mono text-mono-md tabular-nums text-light-on-surface-variant dark:text-dark-on-surface-variant shrink-0';
            fecha.textContent = av.fecha;
            item.appendChild(nota);
            item.appendChild(fecha);
            listaAvances.appendChild(item);
          });
        }
      }

      document.querySelectorAll('.pestana-filtro').forEach(function (pestana) {
        pestana.addEventListener('click', function () {
          filtroActual = pestana.getAttribute('data-filtro');
          document.querySelectorAll('.pestana-filtro').forEach(function (otraPestana) {
            const esActivo = otraPestana === pestana;
            otraPestana.setAttribute('aria-selected', esActivo ? 'true' : 'false');
            otraPestana.className = 'pestana-filtro px-3.5 py-1.5 rounded font-label text-label-lg transition-colors duration-state-change ' +
              (esActivo
                ? 'bg-light-inverse-surface dark:bg-dark-inverse-surface text-light-inverse-on-surface dark:text-dark-inverse-on-surface'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high');
          });
          renderizarLista();
        });
      });

      document.getElementById('formulario-agregar-tarea').addEventListener('submit', async function (evento) {
        evento.preventDefault();
        const inputTitulo = document.getElementById('entrada-tarea-titulo');
        const inputFecha = document.getElementById('entrada-tarea-fecha');
        const errorTarea = document.getElementById('error-tarea');
        const titulo = inputTitulo.value.trim();

        if (!titulo) {
          errorTarea.classList.remove('hidden');
          inputTitulo.focus();
          return;
        }
        errorTarea.classList.add('hidden');

        const proyecto = proyectos.find(function (elemento) { return elemento.id === proyectoActivoId; });
        if (!proyecto || proyecto.finalizado) return;

        try {
          const actualizado = await api.solicitar(
            '/api/proyectos/' + proyecto.id + '/tareas',
            'POST',
            { titulo: titulo, fechaLimite: inputFecha.value || null });
          inputTitulo.value = '';
          inputFecha.value = '';
          ocultarBannerRegla();
          reemplazarProyecto(actualizado);
        } catch (error) {
          mostrarError(error);
        }
      });

      document.getElementById('formulario-registrar-avance').addEventListener('submit', async function (evento) {
        evento.preventDefault();
        const inputNota = document.getElementById('entrada-avance-nota');
        const nota = inputNota.value.trim();
        if (!nota) return;

        const proyecto = proyectos.find(function (elemento) { return elemento.id === proyectoActivoId; });
        if (!proyecto || proyecto.finalizado) return;

        try {
          const actualizado = await api.solicitar(
            '/api/proyectos/' + proyecto.id + '/avances',
            'POST',
            { nota: nota });
          inputNota.value = '';
          reemplazarProyecto(actualizado);
        } catch (error) {
          mostrarError(error);
        }
      });

      document.getElementById('boton-finalizar-proyecto').addEventListener('click', async function () {
        const proyecto = proyectos.find(function (elemento) { return elemento.id === proyectoActivoId; });
        if (!proyecto || proyecto.finalizado) return;

        if (proyecto.tareas.length === 0) {
          mostrarBannerRegla('Agrega al menos una tarea antes de finalizar.');
          return;
        }

        const pendientes = proyecto.tareas.filter(function (tarea) { return tarea.estado !== 'COMPLETADA'; }).length;
        if (pendientes > 0) {
          mostrarBannerRegla('No se puede finalizar: faltan ' + pendientes + ' tarea(s) por completar.');
          return;
        }

        try {
          const actualizado = await api.solicitar(
            '/api/proyectos/' + proyecto.id + '/finalizar',
            'POST');
          ocultarBannerRegla();
          reemplazarProyecto(actualizado);
        } catch (error) {
          mostrarError(error);
        }
      });

      document.getElementById('boton-cerrar-aviso').addEventListener('click', ocultarBannerRegla);

      const ventanaModal = document.getElementById('ventana-nuevo-proyecto');
      const inputNombre = document.getElementById('entrada-proyecto-nombre');
      const inputDesc = document.getElementById('entrada-proyecto-descripcion');
      const errorNombre = document.getElementById('error-proyecto-nombre');

      function abrirModal() {
        ventanaModal.classList.remove('hidden');
        errorNombre.classList.add('hidden');
        inputNombre.value = '';
        inputDesc.value = '';
        inputNombre.focus();
      }

      function cerrarModal() {
        ventanaModal.classList.add('hidden');
      }

      document.getElementById('boton-nuevo-proyecto').addEventListener('click', abrirModal);
      document.getElementById('boton-vacio-nuevo').addEventListener('click', abrirModal);
      document.getElementById('boton-cerrar-ventana').addEventListener('click', cerrarModal);
      document.getElementById('boton-cancelar-ventana').addEventListener('click', cerrarModal);

      document.getElementById('formulario-nuevo-proyecto').addEventListener('submit', async function (evento) {
        evento.preventDefault();
        const nombre = inputNombre.value.trim();
        if (!nombre) {
          errorNombre.classList.remove('hidden');
          inputNombre.focus();
          return;
        }
        errorNombre.classList.add('hidden');

        try {
          const nuevo = await api.solicitar('/api/proyectos', 'POST', {
            nombre: nombre,
            descripcion: inputDesc.value.trim()
          });
          cerrarModal();
          ocultarBannerRegla();
          reemplazarProyecto(nuevo);
        } catch (error) {
          mostrarError(error);
        }
      });

      document.getElementById('boton-cerrar-sesion').addEventListener('click', async function (evento) {
        evento.preventDefault();
        try {
          await api.solicitar('/api/logout', 'POST');
          window.location.href = '../iniciar-sesion/index.html';
        } catch (error) {
          mostrarError(error);
        }
      });

      async function cargarProyectos() {
        try {
          await api.solicitar('/api/sesion');
          proyectos = await api.solicitar('/api/proyectos');
          proyectoActivoId = proyectos.length ? proyectos[0].id : null;
          renderizarResumen();
          renderizarLista();
          renderizarDetalle();
        } catch (error) {
          if (error.status === 401) {
            window.location.href = '../iniciar-sesion/index.html';
            return;
          }
          mostrarError(error);
        }
      }

      cargarProyectos();
    })();
