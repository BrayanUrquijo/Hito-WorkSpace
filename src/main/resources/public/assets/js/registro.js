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

      const entradaContrasena = document.getElementById('registro-contrasena');
      const botonMostrarContrasena = document.getElementById('toggle-registro-contrasena');
      const iconoContrasena = document.getElementById('icono-registro-contrasena');

      botonMostrarContrasena.addEventListener('click', function () {
        const estaOculta = entradaContrasena.type === 'password';
        entradaContrasena.type = estaOculta ? 'text' : 'password';
        iconoContrasena.textContent = estaOculta ? 'visibility_off' : 'visibility';
      });

      document.getElementById('formulario-registro').addEventListener('submit', async function (evento) {
        evento.preventDefault();
        const nombre = document.getElementById('registro-nombre');
        const correo = document.getElementById('registro-correo');
        const errorNombre = document.getElementById('error-registro-nombre');
        const errorCorreo = document.getElementById('error-registro-correo');
        const errorPass = document.getElementById('error-registro-contrasena');
        const bannerOk = document.getElementById('aviso-registro-exito');
        const avisoError = document.getElementById('aviso-registro-error');
        const mensajeError = document.getElementById('mensaje-registro-error');
        const botonEnviar = this.querySelector('button[type="submit"]');

        let valido = true;
        if (!nombre.value.trim()) {
          errorNombre.classList.remove('hidden');
          valido = false;
        } else {
          errorNombre.classList.add('hidden');
        }

        if (!correo.value.trim() || correo.value.indexOf('@') === -1) {
          errorCorreo.classList.remove('hidden');
          valido = false;
        } else {
          errorCorreo.classList.add('hidden');
        }

        if (entradaContrasena.value.trim().length < 8) {
          errorPass.classList.remove('hidden');
          valido = false;
        } else {
          errorPass.classList.add('hidden');
        }

        if (valido) {
          avisoError.classList.add('hidden');
          botonEnviar.disabled = true;
          try {
            await window.apiHitoWorkSpace.solicitar('/api/registro', 'POST', {
              nombre: nombre.value.trim(),
              correo: correo.value.trim(),
              contrasena: entradaContrasena.value
            });
            bannerOk.classList.remove('hidden');
            window.setTimeout(function () {
              window.location.href = '../panel/index.html';
            }, 400);
          } catch (error) {
            mensajeError.textContent = error.message;
            avisoError.classList.remove('hidden');
          } finally {
            botonEnviar.disabled = false;
          }
        } else {
          bannerOk.classList.add('hidden');
          avisoError.classList.add('hidden');
        }
      });
    })();
