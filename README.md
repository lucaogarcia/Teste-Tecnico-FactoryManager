# Factory Manager

Aplicação full stack para gerenciamento de matérias-primas, cadastro de produtos e sugestão de produção com foco em maior receita possível a partir do estoque disponível.

O objetivo deste projeto foi entregar o núcleo do teste técnico com uma estrutura simples de rodar localmente, cobrindo:

- CRUD de matérias-primas
- CRUD de produtos com composição
- cálculo de produção com retorno máximo
- testes automatizados no backend
- testes automatizados no frontend
- internacionalização `pt-BR` e `en-US`

## Visão geral

Cada produto possui uma composição com os insumos necessários para fabricar 1 unidade. A funcionalidade de otimização lê o estoque atual, simula combinações de produção sem alterar o banco e retorna o plano com **maior valor total de venda**.

Além do escopo mínimo, mantive autenticação com JWT como extra para deixar o fluxo mais próximo de uma aplicação real. Ela não é necessária para entender a regra de negócio, mas ajuda a proteger a API e organizar melhor a navegação do front.

## Como a otimização funciona

A implementação do backend faz uma busca pelas combinações viáveis de produção e escolhe a de maior receita total, respeitando os conflitos de insumos entre produtos.

Na prática, isso significa que o sistema não prioriza apenas o produto de maior preço unitário. Se uma combinação de produtos mais baratos gerar mais receita total com o mesmo estoque, essa combinação é a escolhida.

O cálculo é feito sobre uma cópia em memória do estoque atual. O estoque real não é consumido nem atualizado durante a simulação.

Para o escopo deste teste, priorizei a correção da regra de negócio: a otimização busca a combinação de produtos com maior receita total possível a partir do estoque atual. Como trade-off, essa abordagem tende a exigir mais processamento conforme o catálogo de produtos e composições cresce. Em um cenário de produção com volume maior de dados, eu avaliaria estratégias adicionais de otimização de desempenho.

## Stack

- Backend: Java 21, Spring Boot 3, Spring Data JPA, Spring Security, JWT
- Frontend: Vue 3, TypeScript, Pinia, Vue Router, Vue I18n, PrimeVue, Axios
- Banco de dados: PostgreSQL para execução local e H2 nos testes
- Infra local: Docker Compose para subir o banco

## Decisões de implementação

- Priorização da regra principal do teste: a otimização agora busca o maior valor total, não apenas uma heurística gulosa.
- API e frontend mantidos simples: foco em fluxo claro de cadastro e execução.
- Autenticação mantida como diferencial opcional, sem misturar essa parte com a lógica principal de otimização.
- Testes concentrados na regra de negócio e nos pontos mais críticos do frontend.

## Pré-requisitos

- Java 21
- Node.js 20+
- Docker

## Como rodar localmente

### 1. Subir o banco

```bash
docker compose up -d
```

### 2. Subir o backend

Opcionalmente, defina um segredo JWT para o ambiente local:

```bash
export JWT_SECRET=factory-manager-dev-secret-2026
```

```bash
cd server
./gradlew bootRun
```

O backend ficará disponível em `http://localhost:8080`.

Se `JWT_SECRET` não estiver definido, a aplicação usa um valor padrão de desenvolvimento para facilitar a execução local. Nos testes automatizados, o projeto usa um valor fixo separado apenas para a suíte de testes.

### 3. Subir o frontend

```bash
cd web
npm install
npm run dev
```

O frontend ficará disponível em `http://localhost:5173`.

## Primeiro acesso

Não existe usuário padrão pré-cadastrado. No primeiro acesso, abra a tela de login e use a opção **Cadastrar** para criar sua conta.

## Testes

### Backend

Executa os testes da lógica de otimização e da inicialização da aplicação:

```bash
cd server
./gradlew test
```

### Frontend

Executa os testes de serviços, store e componente:

```bash
cd web
npm test -- --run
```

### Build do frontend

```bash
cd web
npm run build
```

## Endpoints principais

Rotas públicas:

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /actuator/health`

Rotas autenticadas:

- `GET/POST/PUT/DELETE /api/raw-materials`
- `GET/POST/PUT/DELETE /api/products`
- `GET /api/production/optimize`

## O que eu melhoraria em uma próxima etapa

- paginação e filtros nas listagens
- cobertura maior de testes de integração da API
- melhoria de observabilidade e tratamento centralizado de erros
- estratégia adicional de desempenho para cenários com catálogo muito grande

As melhorias que citei acima não foram implementadas para focar na regra de négocio e no foco do que foi solicitado.
