# Defensivo Certo: Showcase

**[🇺🇸 English version](./README.md)**

> Esta é uma vitrine curada do Defensivo Certo, uma plataforma brasileira
> para consulta de defensivos agrícolas registrados com base em dados
> oficiais do governo, construída por mim. O monorepo de produção é privado
> por motivos de segurança (o backend ainda está pré-lançamento), então
> este repositório existe para compartilhar arquitetura, decisões e trechos
> de código selecionados com recrutadores e times de contratação.

## O que o Defensivo Certo faz

O Defensivo Certo permite que produtores rurais, agrônomos e profissionais
consultem quais defensivos agrícolas estão registrados para uma combinação
de cultura/praga, com base no registro oficial AGROFIT do governo. O dado é
normalizado, mantido atualizado por um sync diário, e servido por páginas
públicas otimizadas para SEO além de uma área autenticada com histórico de
busca e favoritos.

## Stack

- **Backend:** Java 21, Spring Boot 4, monólito modular
- **Frontend:** Next.js (App Router) com SSR/ISR, TypeScript
- **Dados:** PostgreSQL (versionado via Flyway), persistido como fonte de
  identidade interna, não apenas um cache com TTL
- **Integração externa:** registro oficial AGROFIT, consumido somente por
  um client próprio do backend (o frontend nunca toca nele diretamente)
- **Prática:** TDD desde o início; métricas de clone estrutural e coesão
  medidas a partir do bytecode compilado em CI

## Como é construído

O projeto segue Spec-Driven Development: toda feature começa com uma
especificação escrita e critérios de aceite antes de qualquer código. A
implementação é feita por agentes de IA especializados, cada um delineado
para uma única função (arquitetura, revisão de segurança, testes,
modelagem de domínio, entre outras), em vez de um único agente genérico
fazendo tudo. O desenvolvedor revisa, direciona e é dono de cada decisão;
os agentes são ferramentas aplicadas com escopo definido, não um autor
autônomo.

Ver [`ARCHITECTURE.md`](./ARCHITECTURE.md) (em inglês) pra visão de 1
página com diagrama de fluxo.

## Decisões de arquitetura

Ver [`docs/`](./docs/README.md) para ADRs sanitizados cobrindo o monólito
modular, desenho de autorização, estratégia de identidade de dados,
modelagem de domínio e desenho de segurança do assistente de IA.

## Trechos de código

Ver [`code-samples/`](./code-samples) para trechos selecionados e
autocontidos ilustrando padrões usados no código real, não é copiar e
colar direto, adaptado pra funcionar fora do contexto completo do projeto.

## O que intencionalmente não está aqui

Topologia de infraestrutura, endpoints exatos de admin/operação e seu
mecanismo de autenticação, detalhes de provedor de deploy, pendências de
segurança pré-lançamento, e qualquer coisa que ajudasse a mapear a
superfície de ataque de um sistema cujo backend ainda não foi ao ar com
dado real de usuário.
