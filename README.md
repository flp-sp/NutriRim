# NutriRim

Sistema de acompanhamento de pacientes renais: nutricionistas gerenciam pacientes e prescrições, e pacientes registram refeições com apoio de um chatbot.

> Projeto com fins acadêmicos. Não deve ser utilizado em situações reais, e os dados gerados não devem ser tratados como verdadeiros.

## Integrantes
- Francisco Felipe Sampaio Neto
- Raimundo José de Sousa Neto
- José Victor de Moura Rufino
- Carlos Eduardo Brito Portela

## O sistema
- **Nutricionista**: cria a própria conta, entra com e-mail e senha, cadastra pacientes com dados clínicos, exames e prescrição (limites diários de proteína, sódio, potássio, fósforo e líquidos) e acompanha a lista dos seus pacientes. No cadastro o sistema gera o login e a senha do paciente.
- **Paciente**: entra com o login e a senha recebidos, vê seus dados e a prescrição, registra refeições pelo chatbot (o Gemini estima os nutrientes e o sistema salva) e tira dúvidas sobre a alimentação. O dashboard mostra o consumo do dia comparado com os limites.

A lista completa de funcionalidades está em [docs/DOCS.md](docs/DOCS.md).

## Documentação
- Requisitos: `docs/REQUISITOS.md`
- Funcionalidades e funções: `docs/DOCS.md`
- Regras de desenvolvimento: `docs/BRD/`
- Especificações: `docs/SPECS/`
- Modelo de dados: `docs/MODELAGEM/DATABASE.md`
- Casos de uso: `docs/diagramas/caso-de-uso.puml`
- Classes: `docs/diagramas/classes.puml`
- Componentes: `docs/diagramas/componentes.puml`
- Consultas complexas (JOIN, GROUP BY, SUM, COUNT): `scripts/sql/Consultas.sql`
- Plano de contingência e escalabilidade: `docs/PLANO_ESCALABILIDADE.md`

## Modelo Entidade-Relacionamento

### Conceitual
![Modelo conceitual](docs/diagramas/database/Modelagem_Conceitual_Db.png)

### Lógico
Tabelas e colunas do script `scripts/sql/script_tabelas_nutririm.sql` (descrição de cada campo em `docs/MODELAGEM/DATABASE.md`).

```mermaid
erDiagram
    NUTRICIONISTA ||--o{ PACIENTE : acompanha
    PACIENTE ||--o{ REFEICAO : registra
    PACIENTE ||--o{ METRICA_DIARIA : "tem uma por dia"
    PACIENTE ||--o{ PROMPT : envia

    NUTRICIONISTA {
        int id_nutricionista PK
        varchar nome
        varchar email UK
        varchar senha_hash
    }
    PACIENTE {
        int id_paciente PK
        int id_nutricionista FK
        varchar login UK
        varchar nome_completo
        date data_nascimento
        char sexo
        varchar senha_hash
        varchar estagio_doenca
        varchar modalidade_tratamento
        varchar outras_doencas
        varchar alergia_intolerancia
        varchar preferencias_alimentares
        varchar medicamentos
        numeric peso_kg
        numeric altura_cm
        date data_medicao
        numeric potassio
        numeric fosforo
        numeric tfge
        date data_exame
        numeric limite_proteina
        numeric limite_sodio
        numeric limite_potassio
        numeric limite_fosforo
        numeric limite_liquidos
        date data_inicio_prescricao
    }
    REFEICAO {
        int id_refeicao PK
        int id_paciente FK
        varchar descricao
        numeric calorias
        numeric proteina
        numeric sodio
        numeric potassio
        numeric fosforo
        timestamp data_hora
    }
    METRICA_DIARIA {
        int id_metrica PK
        int id_paciente FK
        date data
        numeric total_proteina
        numeric total_sodio
        numeric total_potassio
        numeric total_fosforo
    }
    PROMPT {
        int id PK
        int id_paciente FK
        timestamp data_horario
        char tipo
        text prompt_usuario
        text resposta_modelo
    }
```

## Diagramas UML
- Casos de uso: [docs/diagramas/caso-de-uso.puml](docs/diagramas/caso-de-uso.puml)
- Classes: [docs/diagramas/classes.puml](docs/diagramas/classes.puml)

## Diagrama de componentes
Arquivo: [docs/diagramas/componentes.puml](docs/diagramas/componentes.puml)

- **View** (FXML + CSS): telas em `src/main/resources/br/com/nutririm/view`.
- **Controller**: um controller por tela, mais `Navegador` (troca de telas) e `Tarefas` (roda o acesso ao banco e ao Gemini fora da thread da tela).
- **Service**: regras de negócio (autenticação, cadastro de paciente, refeições, dashboard e chatbot). Não conhece JavaFX.
- **DAO**: SQL escrito à mão com JDBC, uma classe por tabela.
- **Model**: classes de domínio.
- **Externos**: PostgreSQL no Neon (JDBC) e API do Gemini (HTTP).

## Protótipo e usabilidade
- Protótipos do sistema: [docs/prototipos-telas/](docs/prototipos-telas/), com as telas de login, cadastro, chatbot, dashboard e painéis. Não há protótipo publicado no Figma.
- Avaliação pelas heurísticas de Nielsen: inspeção visual dos protótipos e da interface implementada (FXML/CSS), sem teste com usuários. Foram considerados apenas elementos visíveis, sem inferir funcionalidades a partir das imagens.

| Heurística | Evidência observada | Ponto de atenção |
|------------|---------------------|------------------|
| Visibilidade do estado do sistema | Mensagens de erro e sucesso com fundo próprio, balões de erro no chat e item de menu ativo realçado | O carregamento é indicado por texto ("Carregando..."); um indicador visual pode facilitar |
| Consistência e padrões | Mesma paleta azul, cartões com borda arredondada e barra lateral presente nas telas internas | Manter os mesmos rótulos e estilos nas telas novas |
| Correspondência com o mundo real | Rótulos como "Entrar", "Refeições do dia" e "Consumo do dia" usam termos do cotidiano | Revisar os termos clínicos com o nutricionista |
| Reconhecimento em vez de lembrança | Campos com rótulo acima, seleção com "Selecione" e nome/papel do usuário na barra lateral | O cadastro reúne muitos campos; os cartões ajudam, mas a densidade merece revisão |
| Prevenção de erros | Campos opcionais marcados no rótulo e mensagens de erro em cor dedicada | Deixar claro o formato esperado antes do envio |
| Estética minimalista e ajuda | Fundo claro, espaçamento entre cartões, rodapé com aviso acadêmico e aviso de estimativas no chat | Telas menores podem exigir atenção ao tamanho dos avisos |

## Padrões de projeto
- **MVC**: telas em FXML (View), controllers que só cuidam da tela (Controller) e o núcleo em model/service/dao. O núcleo não importa nada do JavaFX, então dá para testar as regras sem abrir janela.
- **DAO**: cada tabela tem um DAO (`NutricionistaDAO`, `PacienteDAO`, `RefeicaoDAO`, `MetricaDiariaDAO`) que implementa a interface genérica `DAO<T>` e herda de `DAOBase<T>`. O SQL fica só nessas classes, sem ORM.
- **Singleton** (adicional): `ConexaoBD` guarda uma única conexão com o Neon e a reabre se cair, evitando abrir uma conexão nova a cada consulta. `Sessao` guarda o usuário logado e a memória do chatbot, e todas as telas leem o mesmo objeto.
- **Strategy** (adicional): o chatbot tem dois modos, registrar refeição e tirar dúvida. Cada um é uma classe que implementa `ModoChatbot` (`ModoRegistroRefeicao` e `ModoDuvida`) e decide o que pedir ao Gemini e o que fazer com a resposta. O `ChatbotService` só recebe o modo escolhido na tela; um modo novo não exige mudar o serviço.

## Checklist de inspeção de qualidade
- [x] model, dao e service não importam classes do JavaFX
- [x] Acesso ao banco só pelos DAOs, com `PreparedStatement` (sem concatenar valores no SQL) e sem ORM
- [x] Senhas guardadas só como hash BCrypt; login com mensagem única para usuário inexistente e senha errada
- [x] Chave do Gemini e dados do banco no `.env`, que está no `.gitignore`
- [x] O `id_paciente` das refeições vem da sessão, nunca da resposta do modelo
- [x] Cada nutricionista vê só os próprios pacientes; cada paciente vê só os próprios dados
- [x] Validação dos dados de entrada no service, com mensagens claras na tela
- [x] Limites de tamanho e de valor iguais aos das colunas do banco
- [x] Acesso ao banco e ao Gemini fora da thread da tela (a janela não trava)
- [x] Exceções próprias (`DAOException`, `ValidacaoException`, `ChatbotException`, `ConfiguracaoException`) tratadas e convertidas em mensagem para o usuário
- [x] Testes automatizados (JUnit) das regras de negócio: `mvn test`
- [x] Script SQL testado num PostgreSQL limpo
- [x] Teste com o banco do Neon e a chave real do Gemini (feito por cada integrante no próprio `.env`)

## Como rodar
1. Instalar Java 21 (LTS) ou superior e Maven 3.9 ou superior.
2. Criar o banco no Neon (pelo painel) e rodar `scripts/sql/script_tabelas_nutririm.sql` nele.
3. Copiar `.env.example` para `.env` e preencher a chave do Gemini e os dados do banco (no Neon, manter `?sslmode=require` no fim da `DB_URL`).
4. Na pasta do projeto:
   - Compilar: `mvn compile`
   - Testes: `mvn test`
   - Executar: `mvn javafx:run`

O app abre na tela de login. O primeiro acesso é criar a conta de nutricionista; os pacientes são cadastrados por ele.
