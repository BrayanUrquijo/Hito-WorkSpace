(function () {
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

      // Filtro interactivo de la maqueta
      document.querySelectorAll('.filtro-demostracion').forEach(function (boton) {
        boton.addEventListener('click', function () {
          const filtro = boton.getAttribute('data-filtro-demostracion');
          document.querySelectorAll('.filtro-demostracion').forEach(function (botonFiltro) {
            const activo = botonFiltro === boton;
            botonFiltro.className = 'filtro-demostracion px-3 py-1 rounded font-label text-label-sm transition-colors duration-state-change ' +
              (activo
                ? 'bg-indigo-principal dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant');
          });
          document.querySelectorAll('.tarjeta-demostracion').forEach(function (tarjeta) {
            const estado = tarjeta.getAttribute('data-estado');
            if (filtro === 'todos' || filtro === estado) {
              tarjeta.classList.remove('hidden');
            } else {
              tarjeta.classList.add('hidden');
            }
          });
        });
      });

      // Tareas interactivas de la maqueta que actualizan el progreso en vivo
      const tareasDemo = document.querySelectorAll('.tarea-demostracion');
      function actualizarProgresoDemo() {
        const total = tareasDemo.length;
        let completadas = 0;
        tareasDemo.forEach(function (tarea) {
          if (tarea.getAttribute('data-completada') === 'true') completadas++;
        });
        const pct = Math.round((completadas / total) * 100);
        document.getElementById('conteo-demostracion-principal').textContent = completadas + ' de ' + total + ' tareas';
        document.getElementById('porcentaje-demostracion-principal').textContent = pct + '%';
        document.getElementById('barra-demostracion-principal').style.width = pct + '%';
      }

      tareasDemo.forEach(function (botonTarea) {
        botonTarea.addEventListener('click', function () {
          const estabaCompleta = botonTarea.getAttribute('data-completada') === 'true';
          const nueva = !estabaCompleta;
          botonTarea.setAttribute('data-completada', nueva ? 'true' : 'false');
          const texto = botonTarea.querySelector('span:first-child');
          const insignia = botonTarea.querySelector('span:last-child');
          if (nueva) {
            texto.className = 'font-body text-body-md line-through text-light-on-surface-variant dark:text-dark-on-surface-variant';
            insignia.className = 'px-2 py-0.5 rounded-full bg-light-success-container dark:bg-dark-success-container text-light-on-success-container dark:text-dark-on-success-container font-label text-label-sm shrink-0';
            insignia.textContent = 'Completada';
          } else {
            texto.className = 'font-body text-body-md text-light-on-surface dark:text-dark-on-surface';
            insignia.className = 'px-2 py-0.5 rounded-full bg-light-surface-container-highest dark:bg-dark-surface-container-highest text-light-on-surface-variant dark:text-dark-on-surface-variant font-label text-label-sm shrink-0';
            insignia.textContent = 'Pendiente';
          }
          actualizarProgresoDemo();
        });
      });
    })();
