(function () {
  'use strict';

  var seletor = document.getElementById('sabor');
  var caixa = document.getElementById('foto-produto');
  var img = document.getElementById('foto-img');
  var icone = document.getElementById('foto-icone');

  if (!seletor || !caixa || !img) { return; }

  var padrao = caixa.getAttribute('data-padrao') || '';
  var nomeProduto = img.getAttribute('alt') || '';
  var jaCarregou = false;

  function mostrar(endereco, texto) {
    if (endereco) {
      img.src = endereco;
      img.alt = texto;
      img.hidden = false;
      if (icone) { icone.hidden = true; }
    } else {
      img.hidden = true;
      if (icone) { icone.hidden = false; }
    }
  }

  function carregarTodas() {
    if (jaCarregou) { return; }
    jaCarregou = true;
    for (var i = 0; i < seletor.options.length; i++) {
      var foto = seletor.options[i].getAttribute('data-imagem');
      if (foto) { new Image().src = foto; }
    }
  }

  seletor.addEventListener('focus', carregarTodas);
  seletor.addEventListener('mousedown', carregarTodas);

  seletor.addEventListener('change', function () {
    var opcao = seletor.options[seletor.selectedIndex];
    var foto = opcao.getAttribute('data-imagem') || padrao;
    var texto = (nomeProduto ? nomeProduto + ' ' : '') + opcao.value;
    mostrar(foto, texto);
  });
})();
