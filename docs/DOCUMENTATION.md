# Instruções para documentação

## README
O `README.md` deve conter as seguintes informações:

- Nome dos integrantes do grupo
- Apresentação básica do sistema com suas principais funções
- Modelo Entidade-Relacionamento (ER) conceitual e lógico
- Diagramas UML de Casos de Uso e de Classes
- Diagrama de Componentes
- Link do protótipo no Figma e resumo da avaliação pelas heurísticas de Nielsen
- Justificativa dos padrões de projeto adotados
- Checklist de inspeção de qualidade
- Instruções breves de como rodar a aplicação (versão do Java e comandos Maven) e o script SQL para criação do banco no PostgreSQL
- Justificativa dos padrões de projeto adicionais (veja `docs/BRD/ARQ.md` para mais detalhes)

Os diagramas de Casos de Uso e de Classes ficam em `docs/diagramas/`, no formato PlantUML (`.puml`).

## DOCS.md
Organize as principais funcionalidades e funções do sistema em um arquivo md

## Consultas.sql
Deve ser criado um arquivo que armazena as consultas complexas utilizadas no sistema em um `.sql` (inner Join, group by, sum, count).
