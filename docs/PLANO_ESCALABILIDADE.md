# Plano de contingência e escalabilidade

Relatório pedido em `docs/BRD/ARQ.md`. Descreve como o NutriRim lidaria com picos de uso; não é para implementar agora.

## Situação atual
- Aplicativo desktop (JavaFX): cada usuário roda o programa no próprio computador.
- Banco PostgreSQL no Neon, acessado direto pelo aplicativo via JDBC, com uma conexão por aplicativo aberto (`ConexaoBD`).
- Chatbot usa a API gratuita do Gemini, com limite de requisições por minuto e por dia.

## Onde aparecem os gargalos
1. **Limite do Gemini**: no horário das refeições muitos pacientes registram ao mesmo tempo. O plano gratuito devolve erro 429 quando o limite estoura.
2. **Conexões no Neon**: cada aplicativo aberto mantém uma conexão. Com muitos usuários, o número de conexões do plano pode acabar.
3. **Recálculo da métrica diária**: cada refeição gera um `INSERT ... ON CONFLICT` com soma das refeições do dia. É barato, mas cresce com o número de registros simultâneos.
4. **Credenciais no cliente**: como o app fala direto com o banco, cada instalação precisa da senha do banco. Isso limita a distribuição para muitos usuários.

## Medidas para picos de demanda
- **Gemini**
  - Mostrar a mensagem de limite atingido (já existe) e permitir tentar de novo depois de alguns segundos.
  - Fila no servidor com tentativas espaçadas (espera crescente entre tentativas).
  - Plano pago ou mais de uma chave, se o uso justificar.
  - Guardar respostas de descrições idênticas (por exemplo "arroz e feijão") para não chamar a API de novo.
- **Banco**
  - Usar o pooler de conexões do Neon (PgBouncer) na `DB_URL`.
  - Índices já existentes: `refeicao (id_paciente, data_hora)` e `UNIQUE (id_paciente, data)` em `metrica_diaria`. Monitorar consultas lentas e criar novos índices se precisar.
  - Aumentar a capacidade de computação do Neon (autoscaling) nos horários de pico.
- **Arquitetura**
  - Criar uma API (por exemplo, Spring Boot) entre o aplicativo e o banco. O app passa a chamar a API com login do usuário, e só o servidor conhece a senha do banco e a chave do Gemini.
  - A API pode rodar em mais de uma instância atrás de um balanceador de carga, já que a sessão do usuário passaria a ser um token.
  - Mover o recálculo da métrica e a chamada ao Gemini para uma fila de tarefas, respondendo ao paciente assim que a refeição for salva.

## Contingência
- **Gemini fora do ar**: o paciente continua usando o resto do sistema; o chat mostra a mensagem de indisponibilidade. Como alternativa, permitir o registro manual da refeição com os valores digitados.
- **Banco fora do ar**: as telas mostram "Não foi possível acessar o banco de dados" e nada é perdido no que já foi salvo. Ativar o histórico de restauração (point-in-time) do Neon e fazer backups periódicos com `pg_dump`.
- **Métrica diária inconsistente**: a métrica é sempre recalculada a partir das refeições ao abrir o dashboard, então uma falha no meio do registro se corrige sozinha.
- **Monitoramento**: acompanhar no painel do Neon o número de conexões e o uso de CPU, e no Google AI Studio o consumo da cota do Gemini.
