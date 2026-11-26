# Banco de dados
O banco de dados que será usado no sistema será o postgreSQL

## Servidor
O banco de dados será hospedado no serviço de hospedagem Neon

## Acesso ao banco
PostgreSQL acessado via JDBC (driver org.postgresql), com as instruções SQL escritas diretament no código nos DAOs

> [!WARNING]
> Não é permitido o uso de frameworks ORM (JPA/Hibernate)

Implementação do CRUD completo

## Documentação
Deve ser criado um arquivo que armazena as consultas complexas utilizadas no sistema em um `.sql` (inner Join, group by, sum, count).
