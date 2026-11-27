# Banco de dados
O banco de dados usado no sistema será o PostgreSQL.

## Servidor
O banco de dados será hospedado no serviço de hospedagem Neon.

## Acesso ao banco
PostgreSQL acessado via JDBC (driver org.postgresql), com as instruções SQL escritas diretamente no código nos DAOs.

> [!WARNING]
> Não é permitido o uso de frameworks ORM (JPA/Hibernate)

O CRUD é implementado conforme a necessidade de cada funcionalidade. O modelo de dados está em `docs/MODELAGEM/DATABASE.md`.
