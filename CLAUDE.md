# Instruções para agentes — NutriRim

Sistema acadêmico de acompanhamento de pacientes renais. Antes de alterar algo, leia a documentação abaixo.

## Documentação
- Contexto e índice: [CONTEXT.md](CONTEXT.md)
- Requisitos: [docs/REQUISITOS.md](docs/REQUISITOS.md)
- Regras: [orientação a objeto](docs/BRD/POO.md), [banco de dados](docs/BRD/DB.md) e [arquitetura](docs/BRD/ARQ.md)
- Modelo de dados: [docs/MODELAGEM/DATABASE.md](docs/MODELAGEM/DATABASE.md)
- Especificações: [docs/SPECS](docs/SPECS)
- Instruções de documentação: [docs/DOCUMENTATION.md](docs/DOCUMENTATION.md)
- README: [README.md](README.md)
- Diagramas: [casos de uso](docs/diagramas/caso-de-uso.puml) e [classes](docs/diagramas/classes.puml)

## Regras de trabalho
- Não infira funcionalidades nem lógica a partir dos protótipos de tela: use apenas posição e cores. Toda mudança de comportamento deve vir de um `.md` ou de instrução explícita do usuário.
- Se algo não estiver definido, pergunte ou registre como "a definir". Não invente regras.
- Mantenha a nomenclatura `NutriRim`.
- Ao alterar uma regra de negócio, atualize também o documento correspondente.

## Stack e arquitetura
- Java 21 (LTS), Maven, JavaFX com FXML.
- MVC com DAO; persistência via JDBC e PostgreSQL (Neon). Não usar ORM (JPA/Hibernate).
- As camadas model, dao e service não podem importar classes do JavaFX.
- Pacote base: `br.com.nutririm`.
- Padrões de projeto adicionais: Singleton (conexão e sessão) e Strategy (modos do chatbot), ver `docs/BRD/ARQ.md`. `PLANO_ESCALABILIDADE.md` é obrigatório, mas não urgente.

## Decisões já tomadas
- Login do paciente: primeiro e último nome sem espaços, com sufixo de três dígitos em caso de duplicidade; senha de 8 letras aleatórias mistas, armazenada como hash.
- Nutricionista: login por e-mail, senha com mínimo de 8 caracteres (letras e números).
- Chatbot: Gemini Free, chave em `.env`; resposta em JSON processada pelo sistema; `id_paciente` associado ao salvar; 5 mensagens anteriores em memória da sessão.
- Modelo de dados: uma tabela `pacientes` com dados atuais (sem histórico) e prescrição vigente; `refeicao` e `metrica_diaria` separadas.
- CRUD conforme a necessidade de cada funcionalidade.
- Nomenclatura de tabelas e colunas: segue o `docs/MODELAGEM/DATABASE.md`; o script SQL se adequa a ele.
- Senha armazenada com BCrypt (jBCrypt).
- TFGe: informada pelo nutricionista no cadastro. Cálculo pela CKD-EPI: a definir (exige creatinina, que não está no modelo).
- Dashboard: mostra o consumido comparado ao limite. Alertas: a definir.
