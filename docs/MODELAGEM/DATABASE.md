# Entidades

## Nutricionista
Profissional responsável pelo acompanhamento dos pacientes. É quem acessa o sistema, cadastra pacientes e define as prescrições.

id_nutricionista - PK: identificador único do nutricionista
nome: nome completo do profissional
email - único: e-mail usado para login e contato
senha_hash: senha armazenada de forma criptografada (nunca a senha pura)

## Paciente
Pessoa com doença renal acompanhada por um nutricionista. Reúne os dados de identificação e o perfil clínico base.

id_paciente - PK: identificador único do paciente
id_nutricionista - FK: nutricionista responsável pelo paciente
nome_completo: nome completo do paciente
data_nascimento: usada para calcular a idade
sexo - M ou F: usado nos cálculos de TFGe e necessidade energética

### Clínico
Dados da condição renal que definem o nível de restrição alimentar.

estagio_doenca - G1, G2, G3a, G3b, G4 ou G5: estágio da doença renal crônica
modalidade_tratamento - CONSERVADOR, HEMODIALISE, DIALISE_PERITONEAL ou POS_TRANSPLANTE: tipo de tratamento atual, que altera as regras nutricionais
outras_doencas: doenças associadas, como diabetes e hipertensão
alergia_intolerancia: alergias e intolerâncias alimentares, para evitar recomendações perigosas

### Antropometria
Histórico de medidas corporais do paciente. Cada registro representa uma pesagem/medição em uma data.

id_antropometria - PK: identificador único do registro
id_paciente - FK: paciente ao qual a medição pertence
peso_kg: peso do paciente em quilos
altura_cm: altura do paciente em centímetros
data_registro: data em que as medidas foram coletadas

### Exame
Histórico de exames laboratoriais relevantes para o controle da doença renal.

id_exame - PK: identificador único do exame
id_paciente - FK: paciente ao qual o exame pertence
potassio: nível de potássio no sangue (mEq/L); indica risco de hipercalemia
fosforo: nível de fósforo no sangue (mg/dL)
tfge: taxa de filtração glomerular estimada (mL/min/1,73 m²); acompanha a função renal
data_exame: data de realização do exame

### Prescricao
Limites diários de nutrientes definidos pelo nutricionista. É a base das regras e alertas do sistema.

id_prescricao - PK: identificador único da prescrição
id_paciente - FK: paciente ao qual a prescrição se aplica
limite_proteina: máximo de proteína por dia (g)
limite_sodio: máximo de sódio por dia (mg)
limite_potassio: máximo de potássio por dia (mg)
limite_fosforo: máximo de fósforo por dia (mg)
limite_liquidos: restrição hídrica diária (mL), opcional
data_inicio: data em que a prescrição passou a valer
ativa: indica se é a prescrição vigente

## Refeicao
Registro de cada refeição consumida pelo paciente, com seus valores nutricionais.

id_refeicao - PK: identificador único da refeição
id_paciente - FK: paciente que consumiu a refeição
descricao: o que foi consumido
calorias: energia da refeição (kcal)
proteina: proteína da refeição (g)
sodio: sódio da refeição (mg)
potassio: potássio da refeição (mg)
fosforo: fósforo da refeição (mg)
data_hora: data e hora da refeição

## Metrica_diaria
Consolidado diário dos nutrientes consumidos, somando as refeições do dia. É comparado com a prescrição para gerar alertas.

id_metrica - PK: identificador único da métrica
id_paciente - FK: paciente ao qual a métrica pertence
data: dia a que o consolidado se refere
total_proteina: soma de proteína no dia (g)
total_sodio: soma de sódio no dia (mg)
total_potassio: soma de potássio no dia (mg)
total_fosforo: soma de fósforo no dia (mg)

# Relacionamentos

Nutricionista 1 --- N Paciente: um nutricionista acompanha vários pacientes
Paciente 1 --- N Antropometria: um paciente tem vários registros de medidas ao longo do tempo
Paciente 1 --- N Exame: um paciente tem vários exames ao longo do tempo
Paciente 1 --- N Prescricao: um paciente pode ter várias prescrições ao longo do tempo (só uma ativa)
Paciente 1 --- N Refeicao: um paciente registra várias refeições
Paciente 1 --- N Metrica_diaria: um paciente tem uma métrica por dia

# Regras

- Idade e IMC não são armazenados, são calculados
- Apenas uma prescrição ativa por paciente
- Apenas uma métrica diária por paciente por data
- Senha armazenada somente como hash