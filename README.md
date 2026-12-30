# kairo-api

API do Kairo: jornada financeira guiada (sair do vermelho → quitar dívidas → formar reserva → investir).
O Kairo recomenda; o usuário decide.

Java 21, Spring Boot 3, arquitetura hexagonal. Contrato oficial: OpenAPI em `/api/v1`.

## Rodando

```bash
mvn verify                   # build, testes, formatação (Spotless) e cobertura do domínio (>= 90%)
mvn spring-boot:run          # perfil local (padrão)
docker compose up --build    # postgres + mailpit (http://localhost:8025) + api
```

Saúde: `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness`.

Configuração por variáveis de ambiente e perfis `local`, `dev` e `prod`:

| Variável | Uso |
|---|---|
| `KAIRO_CORS_ALLOWED_ORIGINS` | Origens permitidas (obrigatória em dev/prod) |

## Estrutura

```
br.com.kairo
├── domain        regras puras, sem Spring/JPA/Jackson (verificado por ArchUnit)
├── application   casos de uso (1 por classe), ports de entrada e saída
├── adapters      in/web, out/persistence, out/identity, out/email, out/insights
└── config        beans, segurança, OpenAPI, CORS
```

## Decisões (ADRs curtos)

| # | Decisão |
|---|---|
| 1 | **Dois repositórios** independentes (`kairo-api`, `kairo-web`), deploy separado. Cliente do web gerado do OpenAPI. |
| 2 | **Domínio puro**: o motor financeiro recebe dados de um espaço e devolve resultados; não conhece usuário nem token. |
| 3 | **Dinheiro** é `BigDecimal` com escala 2 e `HALF_EVEN`. Nunca `double`/`float`. |
| 4 | **Espaço**: todo usuário tem exatamente 1 espaço pessoal, que não aceita convites. Espaços compartilhados têm DONO e MEMBRO, podem ter vários donos e nunca ficam sem nenhum (remover ou sair como último dono é bloqueado). |
| 5 | **Rotas por espaço**: `/api/v1/spaces/{spaceId}/...` em todos os endpoints de cadastro, cálculo e plano. O vínculo usuário-espaço é validado num ponto central; espaço inexistente ou sem acesso responde 404. O isolamento é feito na aplicação, com testes automáticos de acesso entre espaços desde o incremento 2. RLS do PostgreSQL é opcional (incremento 7). |
| 6 | **Senhas**: Argon2id via `DelegatingPasswordEncoder`. |
| 7 | **Tokens**: access JWT de 15 min; refresh de 30 dias guardado como hash, com rotação. Reuso de refresh já rotacionado revoga toda a família (sessão). |
| 8 | **Cookie de refresh**: `Secure`, `HttpOnly`, `SameSite=Lax`, `Path=/api/v1/auth`; o header `Origin` é validado no refresh. Premissa: front e API no mesmo domínio-base (ex.: `app.kairo.com.br` e `api.kairo.com.br`). |
| 9 | **Convites**: 7 dias, uso único, token guardado como hash, revogáveis. |
| 10 | **E-mail** atrás de `EnviadorEmailPort`; Mailpit no docker-compose local. |
| 11 | **Rateio**: hierarquia rateio do item > rateio padrão do pai (ex.: cartão) > 100% para quem cadastrou. Arredondamento `HALF_EVEN` pelo método dos maiores restos (empate pela ordem dos membros); a soma das partes é sempre igual ao total. O par "padrão + sobrescrita" é reutilizável por outros itens. |
| 12 | **Dia inexistente** (31 em fevereiro) vira o último dia do mês, para vencimento, recebimento e fechamento de cartão. Isolado em `AjustadorDeDia`, para tratar dias úteis e feriados no futuro. |
| 13 | **Fechamento e competência**: compra no dia do fechamento ou depois entra na fatura seguinte; a fatura conta no mês do vencimento. |
| 14 | **Juros** só existem em dívida (saldo, parcela, taxa e encargos opcionais; Price quando há taxa). Fatura não paga pode virar dívida. |
| 15 | **Dois indicadores por competência**: comprometimento total (todas as saídas ÷ renda, indicador principal) e comprometimento com parcelas (cartão, acordos e dívidas ÷ renda, com 30% e 50% configuráveis). |
| 16 | **Status do mês**, a pior severidade vence. VERMELHO: saldo < 0 ou parcelas > 50%. AMARELO: parcelas entre 30% e 50%, meta de gasto ultrapassada ou pote de NECESSIDADE/DESEJO estourado (com plano). VERDE: nenhum dos casos. |
| 17 | **Simulador consultor**: entrada = valor à vista + opções da loja (nº de parcelas e valor da parcela; atalho "sem juros até Nx"). Opção tem juros quando parcelas × valor > à vista (tolerância R$ 0,01); mostra custo extra e taxa mensal implícita. Ordem: (1) sem juros que cabe, a de menos parcelas; (2) aviso se escolheu com juros havendo sem juros; (3) tudo com juros → à vista ou 1x; (4) nada cabe → dizer com clareza, mostrar o pior mês e alternativas. Nunca bloqueia nem diz "não compre". Sempre termina com "A melhor opção para o seu orçamento é: Nx de R$ X" + um motivo. Regras como Strategy em `ConsultorCompra`. |
| 18 | **Reserva** é o valor real informado pelo usuário (`meta_reserva.saldo_atual` + data da atualização). Sobras projetadas nunca são somadas a ele. "Quando chego à reserva" é uma estimativa à parte, rotulada. |
| 19 | **Planos de divisão** são dados (seed Flyway). Gasto Consciente: 50 custos fixos / 10 investimentos / 10 metas / 30 gasto livre; todos editáveis. |

| 20 | **Limite do comprometimento total**: padrão 80% (necessidades 50% + desejos 30% do modelo 50/30/20), configurável. Apenas alerta na Home e no simulador; não altera o status do mês (ADR 16). |
