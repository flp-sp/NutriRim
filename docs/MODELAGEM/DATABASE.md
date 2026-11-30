# Modelo de dados

## Nutricionista
Profissional responsável pelo acompanhamento dos pacientes. Acessa o sistema, cadastra pacientes e define as prescrições.

- `id_nutricionista` (PK): identificador único do nutricionista
- `nome`: nome completo do profissional
- `email` (único): e-mail usado para login e contato
- `senha_hash`: senha armazenada de forma criptografada (nunca a senha pura)

## Paciente
Pessoa com doença renal acompanhada por um nutricionista. Identificação, dados clínicos, antropometria, exame e prescrição ficam na mesma tabela e representam a situação atual do paciente (sem histórico).

### Identificação
- `id_paciente` (PK): identificador único do paciente
- `id_nutricionista` (FK): nutricionista responsável pelo paciente
- `login` (único): primeiro e último nome sem espaços, com sufixo de três dígitos (001, 002, ...) quando repetido
- `nome_completo`: nome completo do paciente
- `data_nascimento`: usada para calcular a idade
- `sexo` (M ou F): usado nos cálculos de TFGe e necessidade energética
- `senha_hash`: senha gerada pelo sistema (8 letras aleatórias, maiúsculas e minúsculas), armazenada como hash

### Clínico e tratamento
- `estagio_doenca` (G1, G2, G3a, G3b, G4 ou G5): estágio da doença renal crônica
- `modalidade_tratamento` (CONSERVADOR, HEMODIALISE, DIALISE_PERITONEAL ou POS_TRANSPLANTE): tipo de tratamento atual, que altera as regras nutricionais
- `outras_doencas`: doenças associadas, como diabetes e hipertensão
- `alergia_intolerancia`: alergias e intolerâncias alimentares, para evitar recomendações perigosas
- `preferencias_alimentares`: alimentos que o paciente não consome ou prefere
- `medicamentos`: medicamentos em uso

### Antropometria atual
- `peso_kg`: peso do paciente em quilos
- `altura_cm`: altura do paciente em centímetros
- `data_medicao`: data em que as medidas foram coletadas

### Exame atual
- `potassio`: nível de potássio no sangue (mEq/L); indica risco de hipercalemia
- `fosforo`: nível de fósforo no sangue (mg/dL)
- `tfge`: taxa de filtração glomerular estimada (mL/min/1,73 m²); acompanha a função renal
- `data_exame`: data de realização do exame

### Prescrição vigente
- `limite_proteina`: máximo de proteína por dia (g)
- `limite_sodio`: máximo de sódio por dia (mg)
- `limite_potassio`: máximo de potássio por dia (mg)
- `limite_fosforo`: máximo de fósforo por dia (mg)
- `limite_liquidos`: restrição hídrica diária (mL), opcional
- `data_inicio_prescricao`: data em que a prescrição passou a valer

## Refeicao
Registro de cada refeição consumida pelo paciente, com seus valores nutricionais.

- `id_refeicao` (PK): identificador único da refeição
- `id_paciente` (FK): paciente que consumiu a refeição
- `descricao`: o que foi consumido
- `calorias`: energia da refeição (kcal)
- `proteina`: proteína da refeição (g)
- `sodio`: sódio da refeição (mg)
- `potassio`: potássio da refeição (mg)
- `fosforo`: fósforo da refeição (mg)
- `data_hora`: data e hora da refeição

## Metrica_diaria
Consolidado diário dos nutrientes consumidos, somando as refeições do dia. É comparado com a prescrição para gerar alertas.

- `id_metrica` (PK): identificador único da métrica
- `id_paciente` (FK): paciente ao qual a métrica pertence
- `data`: dia a que o consolidado se refere
- `total_proteina`: soma de proteína no dia (g)
- `total_sodio`: soma de sódio no dia (mg)
- `total_potassio`: soma de potássio no dia (mg)
- `total_fosforo`: soma de fósforo no dia (mg)

## Prompt
Registro interno das mensagens enviadas ao chatbot e das respostas mostradas ao paciente. Serve para a equipe de desenvolvimento analisar o uso do modelo; não há tela para consulta no sistema.

- `id` (PK): identificador único do registro
- `id_paciente` (FK): paciente que enviou a mensagem
- `data_horario`: momento em que a mensagem foi enviada
- `tipo` (R ou D): `R` para registro de refeição e `D` para dúvidas
- `prompt_usuario`: texto enviado pelo paciente ao modelo
- `resposta_modelo`: resposta mostrada ao paciente; no modo de refeição é o resumo exibido. Fica nula quando a API falha ou a resposta não pode ser tratada

# Relacionamentos

- Nutricionista 1 --- N Paciente: um nutricionista acompanha vários pacientes
- Paciente 1 --- N Refeicao: um paciente registra várias refeições
- Paciente 1 --- N Metrica_diaria: um paciente tem uma métrica por dia
- Paciente 1 --- N Prompt: um paciente envia vários prompts ao chatbot

# Regras

- Tabelas no banco: `nutricionista`, `paciente`, `refeicao`, `metrica_diaria` e `prompt`, com as colunas descritas acima. Script em `scripts/sql/script_tabelas_nutririm.sql`.
- Antropometria, exame e prescrição são dados atuais armazenados em `paciente`; não há histórico desses registros.
- Idade e IMC não são armazenados, são calculados. IMC = peso (kg) / altura (m)².
- TFGe é informada pelo nutricionista no cadastro. Cálculo pela equação CKD-EPI: a definir (exige creatinina, que não está no modelo).
- O login do paciente é único; nomes repetidos recebem sufixo de três dígitos no login.
- Apenas uma métrica diária por paciente por data.
- Senha armazenada somente como hash.
- CRUD conforme a necessidade de cada funcionalidade.
- A tabela `prompt` é apenas para análise interna da equipe; não há tela de consulta.
