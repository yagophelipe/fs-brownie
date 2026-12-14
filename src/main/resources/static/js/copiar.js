(function () {
  'use strict';

  document.addEventListener('click', function (evento) {
    var botao = evento.target.closest ? evento.target.closest('[data-copiar]') : null;
    if (!botao) { return; }

    var alvo = document.getElementById(botao.getAttribute('data-copiar'));
    if (!alvo) { return; }

    var texto = (typeof alvo.value === 'string') ? alvo.value : alvo.textContent;
    texto = texto.trim();

    function copiado() {
      var original = botao.getAttribute('data-texto') || botao.textContent;
      botao.setAttribute('data-texto', original);
      botao.textContent = 'Copiado!';
      setTimeout(function () { botao.textContent = original; }, 2000);
    }

    function alternativa() {
      try {
        var campo = document.createElement('textarea');
        campo.value = texto;
        campo.setAttribute('readonly', '');
        campo.style.position = 'fixed';
        campo.style.opacity = '0';
        document.body.appendChild(campo);
        campo.select();
        var ok = document.execCommand('copy');
        document.body.removeChild(campo);
        if (ok) { copiado(); } else { window.prompt('Copie o texto abaixo:', texto); }
      } catch (erro) {
        window.prompt('Copie o texto abaixo:', texto);
      }
    }

    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(texto).then(copiado, alternativa);
    } else {
      alternativa();
    }
  });
})();
