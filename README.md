# NutriRim

Sistema de acompanhamento de pacientes renais: nutricionistas gerenciam pacientes e prescrições, e pacientes registram refeições com apoio de um chatbot.

> Projeto com fins acadêmicos. Não deve ser utilizado em situações reais, e os dados gerados não devem ser tratados como verdadeiros.

## Integrantes
[PREENCHER: nomes dos integrantes do grupo]

## Documentação
- Requisitos: `docs/REQUISITOS.md`
- Regras de desenvolvimento: `docs/BRD/`
- Especificações: `docs/SPECS/`
- Modelo de dados: `docs/MODELAGEM/DATABASE.md`
- Casos de uso: `docs/diagramas/caso-de-uso.puml`
- Classes: `docs/diagramas/classes.puml`
- Consultas complexas (JOIN, GROUP BY, SUM, COUNT): `scripts/sql/Consultas.sql`

## Modelo Entidade-Relacionamento
[PREENCHER: modelos ER conceitual e lógico. A base está em `docs/MODELAGEM/DATABASE.md`]

## Diagrama de componentes
[PREENCHER]

## Protótipo e usabilidade
- Figma: [PREENCHER: link do protótipo]
- Avaliação pelas heurísticas de Nielsen: [PREENCHER: resumo]

## Padrões de projeto
[PREENCHER: padrões adotados e justificativa. Padrões adicionais a definir, conforme `docs/BRD/ARQ.md`]

## Checklist de inspeção de qualidade
[PREENCHER]

## Como rodar
- Java 21 (LTS) ou superior
- Maven 3.9 ou superior
- Compilar: `mvn compile`
- Testes: `mvn test`
- Executar: `mvn javafx:run`
- Banco PostgreSQL: criar o banco no Neon e rodar `scripts/sql/script_tabelas_nutririm.sql` nele
- Configuração: copiar `.env.example` para `.env` e preencher os valores (no Neon, manter `?sslmode=require` no fim da `DB_URL`)
