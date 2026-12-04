/*
 * Endereco de entrega (pedidos/checkout.html)
 *  1) mascara do CEP (00000-000);
 *  2) CEP completo -> preenche rua, bairro e cidade sozinho (ViaCEP, gratuito);
 *  3) busca do Google Maps (so aparece se houver chave em loja.google-maps-api-key).
 * Tudo e opcional: sem JavaScript ou sem internet o formulario continua funcionando.
 */
(function () {
  'use strict';

  var form = document.getElementById('form-entrega');
  if (!form) { return; }

  var cep = document.getElementById('cep');
  var rua = document.getElementById('rua');
  var numero = document.getElementById('numero');
  var bairro = document.getElementById('bairro');
  var cidade = document.getElementById('cidade');
  var complemento = document.getElementById('complemento');
  var mensagem = document.getElementById('cep-status');
  var textoPadrao = mensagem ? mensagem.textContent : '';
  var ultimaBusca = '';

  function dizer(texto, erro) {
    if (!mensagem) { return; }
    mensagem.textContent = texto || textoPadrao;
    mensagem.classList.toggle('texto-erro', !!erro);
  }

  function soDigitos(texto) { return (texto || '').replace(/\D/g, ''); }

  function formatarCep(digitos) {
    digitos = digitos.slice(0, 8);
    return digitos.length > 5 ? digitos.slice(0, 5) + '-' + digitos.slice(5) : digitos;
  }

  // ---------------------------------------------------------------- CEP + ViaCEP
  cep.value = formatarCep(soDigitos(cep.value));

  cep.addEventListener('input', function () {
    var digitos = soDigitos(cep.value);
    cep.value = formatarCep(digitos);
    if (digitos.length === 8) {
      buscarCep(digitos);
    } else {
      ultimaBusca = '';
      dizer('');
    }
  });

  function buscarCep(digitos) {
    if (digitos === ultimaBusca) { return; }
    ultimaBusca = digitos;
    dizer('Buscando o endereço...');

    fetch('https://viacep.com.br/ws/' + digitos + '/json/')
      .then(function (resposta) {
        if (!resposta.ok) { throw new Error('http'); }
        return resposta.json();
      })
      .then(function (dados) {
        if (dados.erro) {
          dizer('CEP não encontrado. Confira os números ou preencha o endereço abaixo.', true);
          return;
        }
        if (dados.logradouro) { rua.value = dados.logradouro; }
        if (dados.bairro) { bairro.value = dados.bairro; }
        if (dados.localidade) { cidade.value = dados.localidade; }
        dizer('Endereço encontrado. Confira e informe o número.');
        (rua.value ? numero : rua).focus();
      })
      .catch(function () {
        dizer('Não foi possível buscar o CEP agora. Preencha o endereço abaixo.', true);
      });
  }

  // ---------------------------------------------------------------- Google Maps (opcional)
  var chave = form.getAttribute('data-google-key');
  var blocoBusca = document.getElementById('busca-google-bloco');
  var localBusca = document.getElementById('busca-google-local');

  function esconderBusca() { if (blocoBusca) { blocoBusca.hidden = true; } }

  if (chave && blocoBusca && localBusca) { carregarGoogle(chave); }

  function carregarGoogle(chaveApi) {
    window.iniciarBuscaEndereco = montarBusca;
    window.gm_authFailure = esconderBusca; // chave invalida ou sem permissao

    var script = document.createElement('script');
    script.src = 'https://maps.googleapis.com/maps/api/js?key=' + encodeURIComponent(chaveApi)
      + '&loading=async&libraries=places&language=pt-BR&region=BR&v=weekly&callback=iniciarBuscaEndereco';
    script.async = true;
    script.onerror = esconderBusca;
    document.head.appendChild(script);
  }

  function montarBusca() {
    google.maps.importLibrary('places').then(function (biblioteca) {
      var busca = new biblioteca.PlaceAutocompleteElement({ includedRegionCodes: ['br'] });
      localBusca.appendChild(busca);
      blocoBusca.hidden = false;

      busca.addEventListener('gmp-error', esconderBusca);

      busca.addEventListener('gmp-select', function (evento) {
        var lugar = evento.placePrediction.toPlace();
        lugar.fetchFields({ fields: ['addressComponents'] })
          .then(function () { preencherComGoogle(lugar.addressComponents || []); })
          .catch(function () {
            dizer('Não foi possível ler o endereço escolhido. Preencha os campos abaixo.', true);
          });
      });
    }).catch(esconderBusca);
  }

  // o Google devolve o endereco em pedacos ("route" = rua, "street_number" = numero...)
  function preencherComGoogle(componentes) {
    var p = {};
    componentes.forEach(function (componente) {
      (componente.types || []).forEach(function (tipo) {
        if (!p[tipo]) { p[tipo] = componente.longText; }
      });
    });

    if (p.route) { rua.value = p.route; }
    if (p.street_number) { numero.value = p.street_number; }

    var nomeBairro = p.sublocality_level_1 || p.sublocality || p.neighborhood;
    if (nomeBairro) { bairro.value = nomeBairro; }

    var nomeCidade = p.administrative_area_level_2 || p.locality;
    if (nomeCidade) { cidade.value = nomeCidade; }

    if (p.postal_code) {
      cep.value = formatarCep(soDigitos(p.postal_code));
      ultimaBusca = soDigitos(cep.value); // ja temos o endereco: nao precisa consultar o ViaCEP
    }

    dizer('Endereço preenchido pelo Google Maps. Confira os campos abaixo.');
    (numero.value ? complemento : numero).focus();
  }
})();
