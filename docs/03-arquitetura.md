# 3ª entrega – Arquitetura do sistema

**Projeto:** FS Brownies – loja virtual
**Equipe:** Yago Phelipe, Willian Kauan, José Mércio e Rivair Medeiros

Nesta entrega apresentamos a arquitetura da loja virtual FS Brownies: como o sistema está dividido, o que cada parte faz e como elas conversam entre si.

## 1. Diagrama da arquitetura

![Diagrama da arquitetura](img/arquitetura.png)

O sistema é dividido em três camadas: a interface, que roda no navegador; o servidor, feito em Spring Boot; e os dados, guardados no MySQL. Além disso, o sistema usa dois serviços externos: o ViaCEP e, de forma opcional, a API do WhatsApp.

## 2. Componentes e responsabilidades

| Componente | Tecnologia | Responsabilidade |
|---|---|---|
| Páginas do site (interface) | HTML5, CSS3 e JavaScript | Mostram a loja, o carrinho, o formulário de pedido e o painel. O JavaScript cuida de coisas que acontecem na própria página, como trocar a foto quando o cliente escolhe o sabor, abrir a janela de troco e buscar o endereço pelo CEP. |
| Spring Security | Spring Security e BCrypt | Fica na entrada do servidor. Cuida do login, guarda as senhas criptografadas e só deixa abrir as páginas do /admin quem tem permissão: o funcionário vê os pedidos, e a administradora vê o painel inteiro. |
| Controllers | Spring MVC | Recebem cada ação do usuário (abrir a loja, adicionar ao carrinho, enviar o pedido, salvar um produto), validam os dados e escolhem qual página mostrar. Ficam na pasta controllers. |
| Templates | Thymeleaf | São as páginas HTML com espaços para os dados. O Thymeleaf preenche esses espaços com as informações que o controller mandou e entrega a página pronta. Ficam na pasta templates. |
| Serviços | Classes Java | Guardam regras que não são de uma página só: gerar o código Pix, salvar e conferir as fotos enviadas e mandar o aviso do pedido pelo WhatsApp. Ficam na pasta servicos. |
| Repositórios e Models | Spring Data JPA e Hibernate | Os models (Produto, Sabor, Pedido, ItemPedido, Usuario) representam os dados. Os repositórios buscam e salvam esses dados no banco sem precisar escrever SQL à mão. |
| Banco de dados | MySQL | Guarda os produtos, os sabores, os pedidos com seus itens e as contas dos usuários. As tabelas são criadas a partir dos models. |
| Pasta uploads | Disco do servidor | Guarda as fotos que a administradora envia pelo painel. |
| ViaCEP | API externa (REST/JSON) | Recebe o CEP digitado pelo cliente e devolve a rua, o bairro e a cidade. |
| WhatsApp Cloud API | API externa (opcional) | Envia ao cliente a mensagem de que o pedido foi recebido. Só funciona se a chave da API estiver configurada. |

## 3. Comunicação entre os componentes

1. O navegador envia uma requisição HTTP para o servidor. Pode ser um GET, quando o cliente só abre uma página, ou um POST, quando ele envia um formulário.
2. O Spring Security confere se a pessoa pode acessar aquela página. As páginas da loja são livres; os pedidos do painel exigem a conta de funcionário ou de administradora, e o resto do painel só a de administradora.
3. O controller recebe a requisição e usa os repositórios para buscar ou salvar os dados. Quando precisa, ele chama um serviço, por exemplo para gerar o Pix ou salvar uma foto.
4. Os repositórios conversam com o MySQL por meio do JPA, que transforma as operações em comandos SQL.
5. Com os dados em mãos, o controller escolhe o template e envia os dados para ele (ModelAndView).
6. O Thymeleaf monta a página HTML completa e o servidor devolve essa página para o navegador, que só precisa mostrá-la.

Exemplo: quando o cliente finaliza o pedido, o navegador consulta o ViaCEP direto para preencher o endereço. Depois envia o formulário (POST) para o PedidosController. O controller confere os dados, recalcula o total com os preços do banco, salva o pedido e os itens pelos repositórios e esvazia o carrinho. Em seguida mostra a tela de confirmação com o código Pix. Em segundo plano, o serviço do WhatsApp envia o aviso para o cliente.

O carrinho e o login ficam guardados na sessão do usuário no servidor, então o site lembra deles enquanto a pessoa navega de uma página para outra.

## 4. Padrão arquitetural e justificativa

O padrão adotado é o MVC (Model-View-Controller), organizado em camadas:

- Model: os models e os repositórios, que representam e guardam os dados.
- View: os templates do Thymeleaf, que mostram as telas.
- Controller: os controllers, que recebem as ações e ligam o Model à View.

Escolhemos o MVC porque é o padrão que o Spring Boot já segue e o mesmo que usamos nas aulas de Programação para Internet, então a equipe já conhecia a estrutura. Ele também separa bem as responsabilidades: quem mexe nas telas não precisa mexer no banco, e isso ajudou a dividir o trabalho entre os quatro integrantes.

Decidimos montar as páginas no servidor com o Thymeleaf, em vez de fazer uma API separada de um front-end em outro framework. Assim o projeto fica num lugar só, é mais simples de rodar e de entregar, e funciona bem para o tamanho da loja.

Usamos o MySQL porque os dados da loja têm relações claras entre si (um produto tem vários sabores, um pedido tem vários itens), o que combina com um banco relacional. Além disso, já usávamos o MySQL no curso.

Colocamos as regras como Pix, fotos e WhatsApp em serviços separados para os controllers não ficarem muito grandes. Os serviços externos são opcionais: se o ViaCEP ou o WhatsApp não responderem, o cliente ainda consegue fazer o pedido, preenchendo o endereço à mão, e a administradora pode avisar pelo botão do painel.
