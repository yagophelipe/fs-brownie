(function () {
  'use strict';

  var form = document.getElementById('form-entrega');
  if (!form) { return; }

  var formas = form.querySelectorAll('input[name="formaPagamento"]');
  var ajuda = document.getElementById('pag-ajuda');
  var telinha = document.getElementById('telinha-troco');
  var naoPrecisa = document.getElementById('troco-nao');
  var precisa = document.getElementById('troco-sim');
  var campoValor = document.getElementById('campo-troco-valor');
  var valor = document.getElementById('trocoPara');

  if (!telinha || !naoPrecisa || !precisa || !campoValor || !valor) { return; }

  function escolhida() {
    for (var i = 0; i < formas.length; i++) {
      if (formas[i].checked) { return formas[i]; }
    }
    return null;
  }

  function atualizar() {
    var forma = escolhida();
    var dinheiro = !!forma && forma.value === 'DINHEIRO';
    var querTroco = dinheiro && precisa.checked;

    if (ajuda) {
      ajuda.textContent = forma ? forma.getAttribute('data-ajuda') : 'Escolha como você prefere pagar.';
    }

    telinha.hidden = !dinheiro;
    naoPrecisa.disabled = !dinheiro;
    precisa.disabled = !dinheiro;
    naoPrecisa.required = dinheiro;
    precisa.required = dinheiro;

    campoValor.hidden = !querTroco;
    valor.disabled = !querTroco;
    valor.required = querTroco;
  }

  for (var i = 0; i < formas.length; i++) {
    formas[i].addEventListener('change', atualizar);
  }
  naoPrecisa.addEventListener('change', atualizar);
  precisa.addEventListener('change', function () {
    atualizar();
    if (precisa.checked) { valor.focus(); }
  });

  atualizar();
})();
