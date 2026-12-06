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

      const entradaContrasena = document.getElementById('contrasena-inicio-sesion');
      const botonMostrarContrasena = document.getElementById('toggle-contrasena-inicio-sesion');
      const iconoContrasena = document.getElementById('icono-contrasena-inicio-sesion');

      botonMostrarContrasena.addEventListener('click', function () {
        const estaOculta = entradaContrasena.type === 'password';
        entradaContrasena.type = estaOculta ? 'text' : 'password';
        iconoContrasena.textContent = estaOculta ? 'visibility_off' : 'visibility';
      });

      document.getElementById('formulario-inicio-sesion').addEventListener('submit', async function (evento) {
        evento.preventDefault();
        const correoElectronico = document.getElementById('correo-inicio-sesion');
        const errorCorreo = document.getElementById('error-correo-inicio-sesion');
        const errorContrasena = document.getElementById('error-contrasena-inicio-sesion');
        const avisoExitoso = document.getElementById('aviso-inicio-sesion-exito');
        const avisoError = document.getElementById('aviso-inicio-sesion-error');
        const mensajeError = document.getElementById('mensaje-inicio-sesion-error');
        const botonEnviar = this.querySelector('button[type="submit"]');

        let valido = true;
        if (!correoElectronico.value.trim() || correoElectronico.value.indexOf('@') === -1) {
          errorCorreo.classList.remove('hidden');
          valido = false;
        } else {
          errorCorreo.classList.add('hidden');
        }

        if (!entradaContrasena.value.trim()) {
          errorContrasena.classList.remove('hidden');
          valido = false;
        } else {
          errorContrasena.classList.add('hidden');
        }

        if (valido) {
          avisoError.classList.add('hidden');
          botonEnviar.disabled = true;
          try {
            await window.apiHitoWorkSpace.solicitar('/api/login', 'POST', {
              correo: correoElectronico.value.trim(),
              contrasena: entradaContrasena.value
            });
            avisoExitoso.classList.remove('hidden');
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
          avisoExitoso.classList.add('hidden');
          avisoError.classList.add('hidden');
        }
      });
    })();
