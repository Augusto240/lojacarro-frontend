# LojaCarro - Frontend

Telas da LojaCarro em Angular 22. Visual em vermelho e branco, com o catalogo publico, o agendamento de test drive e o
painel do administrador.

Autor: Jose Augusto

A API fica no repositorio `lojacarro` (Spring Boot, porta 8080).

## Como rodar

Com a API rodando:

```bash
npm install
npm start
```

Abre em http://localhost:4200. O `proxy.conf.json` manda tudo que comeca com `/api` para http://localhost:8080.

No Docker o nginx faz o mesmo papel (`nginx.conf`). Para subir tudo junto use o `docker-compose.yml` do repositorio
`lojacarro`.

Para gerar a versao de producao: `npx ng build` (sai em `dist/lojacarro-web/browser`).

Na versao de producao o front chama a API no mesmo endereco em que esta aberto, na porta 8080 (no `ng serve` ele usa
o proxy `/api`). As rotas usam `#` (`/#/veiculos`), entao qualquer servidor de arquivos serve o front sem configuracao,
por exemplo `python3 -m http.server 4200` dentro da pasta.

## Telas

| Rota | Tela | Quem acessa |
|---|---|---|
| `/` | inicio com os destaques | todo mundo |
| `/veiculos` | catalogo com busca e filtros | todo mundo |
| `/veiculos/:id` | detalhes com as fotos | todo mundo |
| `/veiculos/:id/agendar` | escolher dia e horario livre | logado |
| `/meus-agendamentos` | meus test drives, com cancelar | logado |
| `/login` e `/cadastro` | entrar e criar conta | todo mundo |
| `/admin` | painel: visao geral, veiculos, agendamentos, vendas, contabilidade e administradores | administrador |

## Organizacao

```
src/app
  models/        interfaces do que vem da API (Veiculo, Agendamento, Usuario...)
  services/      chamadas para a API, login (AuthService) e avisos
  guards/        authGuard (precisa estar logado) e adminGuard (precisa ser administrador)
  interceptors/  tokenInterceptor: coloca o token em toda requisicao e desloga quando vem 401
  components/    cartao do veiculo e o "carregando"
  pages/         uma pasta para cada tela
  app.routes.ts  as rotas com os guards
```

O visual todo esta no `src/styles.css`, com as cores em variaveis (`--vermelho`, `--preto`...).

O token do login fica no `localStorage`. O guard so esconde a tela, quem realmente barra e a API (401 sem token e 403
com perfil errado).

## Testes

```bash
npx ng test --watch=false
```

19 testes com Vitest: catalogo, formulario de login, validacao da foto no cadastro de veiculo, servico de veiculos,
tela de agendamento, meus agendamentos, guards, interceptor e AuthService.

Com cobertura: `npx ng test --watch=false --coverage` (relatorio em `coverage/lojacarro-web/index.html`).

## Testes no navegador com Selenium

Na pasta `e2e` tem testes que abrem o **Firefox de verdade** e clicam nas telas sozinhos (Java 17, JUnit 5 e Selenium).
Eles contam a historia do sistema, em ordem:

1. visitante entra no catalogo sem login
2. login com senha errada mostra a mensagem
3. cliente tenta abrir o painel do admin e e mandado de volta
4. admin tenta salvar veiculo sem foto e o sistema nao deixa
5. admin cadastra veiculo com foto
6. cliente agenda test drive num horario livre
7. cliente cancela o test drive e o horario fica livre
8. admin desativa o veiculo e ele some do catalogo

Antes, o sistema tem que estar rodando (`docker compose up` no repositorio `lojacarro`) com os usuarios do
`banco/script-teste.sql`. Depois, num terminal (do VS Code ou do Mac):

```bash
cd e2e
./mvnw test
```

Precisa do Firefox instalado. O Selenium baixa sozinho o driver dele (geckodriver) na primeira vez.

- Mais rapido: `./mvnw test -Dpausa=200` (a pausa entre os cliques e em milissegundos, o padrao e 700)
- Sem abrir a janela: `./mvnw test -DsemTela=true`
- Outro endereco do front: `./mvnw test -Dsite=http://endereco-da-aws`
