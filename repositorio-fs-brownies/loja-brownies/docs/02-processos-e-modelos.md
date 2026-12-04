# 2ª entrega – Processos e modelos

**Projeto:** FS Brownies – loja virtual
**Equipe:** Yago Phelipe, Willian Kauan, José Mércio e Rivair Medeiros

## Parte A – Processo de desenvolvimento

### 1. Método escolhido: Kanban

Nossa equipe escolheu o Kanban para organizar o projeto. Escolhemos ele porque o sistema foi feito em partes (incrementos) e a dona da marca pedia mudanças durante o desenvolvimento, como tirar a categoria de docinhos e mudar o jeito de mostrar as cestas. No Kanban dá para colocar uma tarefa nova no quadro a qualquer momento, sem precisar esperar o fim de uma sprint, como seria no Scrum.

Outro motivo é que o Kanban é simples de usar: basta olhar o quadro para saber o que falta, o que está sendo feito e quem é o responsável. Como somos quatro pessoas e cada um ficou com uma parte do trabalho, isso ajudou a não ter duas pessoas fazendo a mesma coisa.

### 2. Como organizamos o trabalho

- O quadro foi montado no GitHub Projects, no mesmo repositório do projeto, com três colunas: A fazer, Em andamento e Concluído.
- Cada tarefa é um cartão com o nome da tarefa, a etapa do projeto e o responsável.
- Quando alguém começa uma tarefa, move o cartão para Em andamento. Quando termina, move para Concluído.
- As tarefas foram divididas entre os quatro integrantes, e cada um ficou responsável pelos seus cartões.

### 3. Quadro Kanban

#### Concluído
| Tarefa | Responsável | Etapa |
|---|---|---|
| Levantar os requisitos com a dona da marca | Willian Kauan | Planejamento |
| Escrever o documento de requisitos (1ª entrega) | Willian Kauan | Planejamento |
| Criar o projeto Spring Boot e configurar o MySQL | Yago Phelipe | Incremento 1 – Base |
| Criar as entidades e os repositórios (Produto, Sabor, Pedido, Usuário) | Yago Phelipe | Incremento 1 – Base |
| Painel: cadastro de produtos com foto (upload ou link) | José Mércio | Incremento 1 – Base |
| Painel: cadastro de sabores com foto | José Mércio | Incremento 1 – Base |
| Organizar e separar as fotos dos produtos e sabores | José Mércio | Incremento 1 – Base |
| Página inicial e página Sobre nós | Willian Kauan | Incremento 2 – Vitrine |
| Loja com produtos por categoria | Willian Kauan | Incremento 2 – Vitrine |
| Página do produto com escolha de sabor | José Mércio | Incremento 2 – Vitrine |
| Cestas com botão "Pedir pelo WhatsApp" | Rivair Medeiros | Incremento 2 – Vitrine |
| Carrinho de compras | Rivair Medeiros | Incremento 2 – Vitrine |
| Login e cadastro de clientes | Yago Phelipe | Incremento 3 – Compra |
| Formulário de entrega com busca pelo CEP (ViaCEP) | Willian Kauan | Incremento 3 – Compra |
| Formas de pagamento, troco e código Pix | Yago Phelipe | Incremento 3 – Compra |
| Tela de confirmação e aviso no WhatsApp | Yago Phelipe | Incremento 4 – Integrações |
| Painel de pedidos com mudança de status | Rivair Medeiros | Incremento 4 – Integrações |
| Segurança do painel administrativo | Yago Phelipe | Incremento 4 – Integrações |
| Deixar o site responsivo | Rivair Medeiros | Incremento 4 – Integrações |
| Testar o site no celular e no computador | Rivair Medeiros | Testes |

#### Em andamento
| Tarefa | Responsável | Etapa |
|---|---|---|
| Montar o quadro Kanban e escrever a 2ª entrega | José Mércio | Documentação PDS |
| Diagrama UML de casos de uso e explicação | Rivair Medeiros | Documentação PDS |

#### A fazer
| Tarefa | Responsável | Etapa |
|---|---|---|
| Diagrama de arquitetura (3ª entrega) | Willian Kauan | Documentação PDS |
| Juntar toda a documentação no GitHub (README e pasta docs) | José Mércio | Documentação PDS |
| Testes finais e correções no código | Yago Phelipe | Código final |
| Preparar a apresentação final | Rivair Medeiros | Apresentação |

### 4. Acompanhamento do progresso

O quadro tem 26 tarefas: 20 concluídas, 2 em andamento e 4 a fazer (cerca de 77% concluído).

| Integrante | Concluído | Em andamento | A fazer |
|---|---|---|---|
| Yago Phelipe | 6 | 0 | 1 |
| Willian Kauan | 5 | 0 | 1 |
| José Mércio | 4 | 1 | 1 |
| Rivair Medeiros | 5 | 1 | 1 |

### 5. Evidências

- Quadro Kanban: aba **Projects** deste repositório.
- Histórico de commits: aba **Commits** deste repositório.

## Parte B – Modelagem

### Diagrama de casos de uso

![Diagrama de casos de uso](img/casos-de-uso.png)

*Diagrama gerado com auxílio do Claude (IA da Anthropic) a partir do código do projeto e revisado pela equipe.*

Escolhemos o diagrama de casos de uso porque ele mostra de um jeito fácil quem usa o sistema e o que cada um pode fazer.

O sistema tem dois atores principais. O Cliente/Visitante pode ver a página inicial e o Sobre nós, ver os produtos da loja, escolher o sabor, adicionar ao carrinho, pedir uma cesta pelo WhatsApp e finalizar o pedido. A Administradora entra no painel para gerenciar os produtos, os sabores e as fotos, ver os pedidos, mudar o status e avisar o cliente no WhatsApp.

O caso "Finalizar pedido" inclui («include») três outros casos que sempre acontecem junto com ele: o cliente se identificar (login, cadastro ou sem cadastro), informar a entrega e escolher a forma de pagamento. Já o caso "Informar troco" estende («extend») a escolha do pagamento, porque só aparece quando o cliente escolhe dinheiro. O envio da mensagem de confirmação no WhatsApp também é um «extend», porque depende da API estar configurada.

Do lado de fora do sistema aparecem dois serviços externos: o ViaCEP, que preenche o endereço pelo CEP, e o WhatsApp.
