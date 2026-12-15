# 1ª entrega – Requisitos

**Projeto:** FS Brownies – loja virtual
**Equipe:** Yago Phelipe, Willian Kauan, José Mércio e Rivair Medeiros

## 1. Problema e objetivo do sistema

A FS Brownies é uma marca que vende brownies, copos da felicidade e cestas personalizadas. Antes do nosso projeto, todas as vendas eram feitas só pelo WhatsApp e pelo Instagram. A dona da marca tinha que mandar as fotos e os preços para cada cliente, responder as mesmas perguntas várias vezes e anotar os pedidos um por vez, a cada conversa/pedido.

Com isso aconteciam alguns problemas: o cliente às vezes desistia porque demorava para receber resposta, alguns pedidos chegavam com o endereço incompleto ou com o sabor errado, e era difícil saber quais pedidos já tinham sido pagos ou entregues.

Por isso decidimos fazer uma loja virtual para a marca. O objetivo é que o cliente consiga ver os produtos, escolher o sabor, montar o carrinho e mandar o pedido com o endereço e a forma de pagamento sozinho, sem precisar esperar alguém responder. A dona da loja também vai ter um painel para cadastrar os produtos e acompanhar os pedidos.

## 2. Tipos de usuários

- **Visitante:** qualquer pessoa que entra no site sem conta. Pode ver a loja, montar o carrinho e fazer o pedido sem se cadastrar.
- **Cliente cadastrado:** quem criou uma conta com e-mail e senha. Faz as mesmas coisas que o visitante, mas entra com a conta na hora de finalizar o pedido.
- **Funcionário:** quem ajuda a dona no dia a dia. Entra no painel só para ver os pedidos e mudar o status. Não mexe em produtos, sabores nem contas. A administradora escolhe quem é funcionário na tela de usuários.
- **Administradora:** a dona da loja. Tem acesso ao painel inteiro: cadastra produtos, fotos e sabores, cuida dos pedidos e define quem é funcionário.

O sistema tem três perfis de acesso com login: cliente, funcionário e administradora.

## 3. Levantamento de requisitos

Para levantar os requisitos do sistema, conversamos com a dona da FS Brownies para entender como funcionavam as vendas, quais eram as dificuldades no atendimento e o que ela gostaria de ter na loja virtual. A partir dessa conversa, conseguimos identificar as necessidades da loja e definir as funções que o sistema deveria ter, como mostrar os produtos, facilitar os pedidos e ajudar na organização das vendas.

## 4. Requisitos funcionais

| Código | Descrição |
|---|---|
| RF01 | O sistema deve mostrar os produtos da loja separados por categoria (Brownies, Copos da felicidade e Cestas personalizadas), com opção de filtrar. |
| RF02 | Nos produtos que têm sabores, o cliente deve escolher o sabor numa caixa de seleção, e a foto deve mudar conforme o sabor escolhido. |
| RF03 | As cestas personalizadas não devem mostrar preço, porque o valor é combinado com a loja. No lugar do carrinho deve ter um botão "Pedir pelo WhatsApp". |
| RF04 | O cliente deve poder adicionar produtos ao carrinho, mudar a quantidade, remover itens e esvaziar o carrinho. O total deve atualizar sozinho. |
| RF05 | O sistema deve ter cadastro e login com e-mail e senha, mas o cliente também deve poder finalizar o pedido sem cadastro. |
| RF06 | Na finalização, o cliente deve informar nome, WhatsApp, endereço (CEP, rua, número, bairro, cidade e complemento) e a data de entrega. Ao digitar o CEP, a rua, o bairro e a cidade devem ser preenchidos pelo ViaCEP. |
| RF07 | O cliente deve escolher a forma de pagamento: Pix, dinheiro ou cartão na entrega. Se for dinheiro, o sistema pergunta se precisa de troco. Se for Pix, mostra o código copia e cola. |
| RF08 | Depois de enviar o pedido, deve aparecer uma tela de confirmação, e o cliente deve receber um aviso no WhatsApp. |
| RF09 | A administradora deve poder cadastrar, editar, esconder e excluir produtos, colocar foto (do computador ou por link) e cadastrar os sabores de cada produto. |
| RF10 | A administradora deve poder ver os pedidos com os dados de entrega e pagamento e mudar o status (pendente, em preparo, saiu para entrega, entregue ou cancelado). |

## 5. Requisitos não funcionais

| Código | Descrição |
|---|---|
| RNF01 | Segurança: só a conta de administradora pode acessar o painel. As senhas são salvas criptografadas e o valor total do pedido é calculado no servidor. |
| RNF02 | O site deve ser responsivo, ou seja, funcionar bem no celular, no tablet e no computador. |
| RNF03 | O sistema deve ser feito em Java com Spring Boot e Thymeleaf, usando o banco de dados MySQL. |

## 6. Histórias de usuário

1. Como cliente, quero escolher o sabor do brownie e ver a foto dele, para saber exatamente o que estou comprando.
2. Como visitante, quero fazer o pedido sem precisar criar uma conta, para comprar mais rápido.
3. Como administradora, quero ver os pedidos e mudar o status de cada um, para organizar a produção e as entregas sem precisar anotar tudo no WhatsApp.
