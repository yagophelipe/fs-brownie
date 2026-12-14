# FS Brownies: loja virtual

**Equipe:** Yago Phelipe, Willian Kauan, José Mércio e Rivair Medeiros
IFRN – Curso Técnico Integrado em Informática – Programação para Internet e Projeto de Desenvolvimento de Software (2026)

## Documentação de PDS

| Entrega | Arquivo |
|---|---|
| 1ª – Requisitos | [docs/01-requisitos.md](docs/01-requisitos.md) |
| 2ª – Processos e modelos (Kanban e casos de uso) | [docs/02-processos-e-modelos.md](docs/02-processos-e-modelos.md) |
| 3ª – Arquitetura do sistema | [docs/03-arquitetura.md](docs/03-arquitetura.md) |
| Quadro Kanban | aba **Projects** deste repositório e as [issues](https://github.com/yagophelipe/fs-brownie/issues?q=is%3Aissue) (lista em [docs/kanban-tarefas.md](docs/kanban-tarefas.md)) |

### Arquitetura em resumo

![Arquitetura](docs/img/arquitetura.png)

Padrão **MVC em camadas**: páginas no navegador → Spring Boot (Spring Security, controllers, templates Thymeleaf, serviços, repositórios JPA) → banco MySQL. Detalhes na [3ª entrega](docs/03-arquitetura.md).

Brownies, copos da felicidade e cestas personalizadas da Flávia Simone.
Java 17, Spring Boot 3, Spring Data JPA, Spring Security, **MySQL**, Thymeleaf, HTML, CSS e JavaScript.

## Como abrir no Eclipse

1. Baixe o projeto: botão **Code → Download ZIP** (e descompacte) ou `git clone https://github.com/yagophelipe/fs-brownie`.
2. **File → Import → Maven → Existing Maven Projects**.
3. Em **Root Directory**, escolha a pasta do projeto (a que tem o `pom.xml`) → **Finish**.
4. Espere o download das dependências. Se sobrar erro vermelho: botão direito no projeto →
   **Maven → Update Project** (Alt+F5).
5. Deixe o **MySQL** ligado e rode `LojaApplication` (**Run As → Spring Boot App** ou **Java Application**).
6. Abra http://localhost:8080

Se você copiar arquivos para dentro do projeto pelo Windows, faça **Refresh (F5)** no projeto e
**Project → Clean** antes de rodar, senão o Eclipse não enxerga fotos e telas novas.

## Configuração

Tudo fica em `src/main/resources/application.properties`. Cada valor pode vir de uma **variável de ambiente**
(é assim na hospedagem); no seu computador vale o padrão escrito no arquivo.

**Senha do MySQL no seu computador:** crie a variável de ambiente `DB_PASSWORD` com a sua senha
(no Eclipse: **Run Configurations → LojaApplication → Environment → Add**) ou troque, só na sua cópia,
o final da linha `spring.datasource.password=${DB_PASSWORD:${MYSQLPASSWORD:}}` colocando a senha antes do `}}`.
Não envie a senha para o GitHub.

| Variável | Para que serve | Padrão |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Banco MySQL (ou `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`) | localhost, `loja`, root |
| `ADMIN_EMAIL`, `ADMIN_SENHA` | Conta da administradora. **Obrigatória na hospedagem** (8+ caracteres) | admin@fsbrownies.com |
| `FUNC_EMAIL`, `FUNC_SENHA` | Conta de funcionário de exemplo. Na hospedagem só é criada se `FUNC_SENHA` for trocada | funcionario@fsbrownies.com / funcionario123 |
| `PORT` | Porta do site | 8080 |
| `UPLOADS_DIR` | Pasta das fotos enviadas pelo painel | `uploads` |
| `LOJA_FUSO` | Fuso horário da loja | America/Fortaleza |
| `LOJA_WHATSAPP`, `LOJA_WHATSAPP_EXIBICAO`, `LOJA_INSTAGRAM`, `LOJA_EMAIL` | Contatos da loja (rodapé, botões e Política de Privacidade) | os da FS Brownies |
| `PIX_CHAVE`, `PIX_CIDADE` | Pix "copia e cola" (opcional) | vazio |
| `GOOGLE_MAPS_KEY` | Busca de endereço do Google (opcional) | vazio |
| `WHATSAPP_TOKEN`, `WHATSAPP_NUMERO_ID` | Aviso automático no WhatsApp (opcional) | vazio |
| `SHOW_SQL` | `true` mostra os comandos SQL no console | false |

## Páginas

| Endereço | O que é |
|---|---|
| `/` | Logo; abre a loja sozinha em alguns segundos |
| `/inicio` | Página inicial: apresenta os produtos sem preço, com botões para a loja |
| `/sobre` | Sobre nós |
| `/loja` | Todos os produtos à venda, por categoria (`/loja?categoria=CESTA`) |
| `/loja/{id}` | Produto: nos brownies com sabores, caixinha de sabor que troca a foto. Nas cestas, botão **Pedir pelo WhatsApp** |
| `/carrinho` | Carrinho (a quantidade atualiza sozinha) |
| `/pedidos/finalizar` | Entrega (CEP preenche o endereço) e pagamento (Pix, dinheiro com troco, cartão) |
| `/privacidade` | Política de Privacidade (LGPD), com link no rodapé |
| `/login`, `/cadastro` | Aparecem antes de enviar o pedido; dá para continuar sem cadastro |
| `/admin/produtos` | Painel: produtos, fotos (upload ou link) e **Sabores** de cada produto |
| `/admin/pedidos` | Painel: pedidos, pagamento, troco, status e botão de avisar o cliente no WhatsApp |
| `/admin/usuarios` | Painel: contas cadastradas; a administradora define quem é funcionário |

### Perfis de acesso

| Perfil | O que pode fazer |
|---|---|
| Cliente | Comprar com a própria conta (cadastro em `/cadastro`) |
| Funcionário | Ver os pedidos e mudar o status (`/admin/pedidos`) |
| Administradora | O painel inteiro: produtos, sabores, pedidos e usuários |

A conta de administradora é criada sozinha ao iniciar. Uma conta de funcionário de exemplo também é criada
(`funcionario@fsbrownies.com`, senha `funcionario123` no computador; na hospedagem, a senha de `FUNC_SENHA`).
Para ter outros funcionários, a pessoa cria uma conta em `/cadastro` e a administradora muda o perfil dela em
**Painel → Usuários**. A mudança vale no próximo login.

## Catálogo

Na primeira vez que roda, o programa cadastra o catálogo sozinho e não repete isso depois
(o que você editar ou apagar no painel não volta):

- **Brownies:** o produto **Brownie** com 11 sabores (cada um com a sua foto), o
  **Brownie de cocada de maracujá** e o **Brownie com cobertura de chocolates**.
- **Copos da felicidade:** 8 copos, sendo 5 com nome "(nome a definir)" para você trocar.
- **Cestas personalizadas:** 5 modelos sem preço; o valor é combinado pelo WhatsApp.

Os preços dos brownies (R$ 10,00) e dos copos (R$ 12,00) são de teste: ajuste no painel.

## Pastas

```
src/main/java/ifrn/pi/loja
├── LojaApplication.java   início, conta da administradora e catálogo
├── controllers            páginas (loja, carrinho, pedidos, conta, painel)
├── models                 Produto, Sabor, Pedido, ItemPedido, Usuario, Carrinho...
├── repositories           acesso ao banco
├── servicos               fotos, Pix, WhatsApp, telefones
└── config                 segurança (login), uploads, tarefas em segundo plano
src/main/resources
├── application.properties
├── templates              telas (Thymeleaf)
└── static                 css, js e img (logo, produtos/, sabores/)
uploads/                   fotos enviadas pelo painel (criada sozinha; guarde no backup)
```

## Hospedagem (Railway)

O projeto já tem um `Dockerfile`: ele compila com Java 17, liga o modo produção e usa o fuso de Fortaleza.

1. Em [railway.com](https://railway.com), crie um projeto com **Deploy from GitHub repo** e escolha este repositório.
2. No mesmo projeto, clique em **+ New → Database → MySQL**.
3. No serviço do site, em **Variables**, adicione:
   - `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`: use **Add Reference** e escolha
     as do serviço MySQL (ex.: `${{MySQL.MYSQLHOST}}`);
   - `ADMIN_SENHA` com uma senha forte (sem ela o site **não inicia**, de propósito);
   - as opcionais que quiser (`PIX_CHAVE`, `PIX_CIDADE`, `LOJA_EMAIL`...).
4. Em **Settings → Volumes**, crie um volume montado em `/app/uploads` (senão as fotos enviadas pelo painel
   somem a cada nova publicação).
5. Em **Settings → Networking**, clique em **Generate Domain**: o site fica em `https://...up.railway.app`.
6. Entre em `/login` com o e-mail do admin e a senha de `ADMIN_SENHA` e, no painel, troque os nomes
   provisórios dos copos e os preços de exemplo (o painel mostra um aviso com a lista).

## Antes de divulgar

- Revise a **Política de Privacidade** (`/privacidade`) com a dona da loja.
- Faça backup do banco e da pasta de fotos de vez em quando.
- O site não cobra cartão online: dinheiro e cartão são na entrega, o Pix é transferido pelo cliente.
