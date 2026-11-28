# Especificação
- Nome: Cadastro dos pacientes
- Descrição: Esta especificação trata do cadastro de pacientes feito por um nutricionista
- Status: implementada
- Requisitos relacionados: `RF03` e `RNF01`

No painel do nutricionista, ao selecionar `cadastrar paciente`, ele preenche os `Dados necessários` e clica em `salvar`. Os dados são salvos no banco de dados e uma senha de 8 letras aleatórias (maiúsculas e minúsculas) é gerada e informada ao paciente pelo nutricionista.

O login do paciente é formado pelo primeiro e pelo último nome, sem espaços (ex.: Alberto Silva Santos = AlbertoSantos).

> Em caso de nomes duplicados, adicione um sufixo de três dígitos ao final do login antes de salvar (ex.: AlbertoSantos001, AlbertoSantos002).

No login, acentos e caracteres que não são letras são removidos e cada nome começa com letra maiúscula (ex.: joão d'ávila pereira = JoaoPereira). A senha gerada aparece uma única vez para o nutricionista, logo após salvar; no banco fica apenas o hash.

## Dados necessários

### Identificação
- Nome completo: identifica o paciente.
- Data de nascimento / idade: a idade influencia a necessidade proteica e energética, e permite sinalizar pacientes com mais de 60 anos.
- Sexo: entra nos cálculos de TFGe e de necessidade energética.

### Clínico e tratamento
- Estágio da doença renal: G1 a G5; define o nível de restrição alimentar.
- Modalidade de tratamento: conservador, hemodiálise, diálise peritoneal ou pós-transplante. Muda totalmente as regras (por exemplo, pacientes em diálise precisam de mais proteína).
- Outras doenças associadas: principalmente diabetes e hipertensão, que alteram o plano alimentar.
- Alergias e intolerâncias alimentares: evita recomendações perigosas.

### Antropometria atual
- Peso atual: base para calcular proteínas e calorias por kg.
- Altura: com o peso, gera o IMC automaticamente, sem coleta extra.

### Exames laboratoriais atuais
- Potássio: risco de hipercalemia, muito relevante na DRC.
- Fósforo: controle de alimentos ricos em fósforo.
- TFGe: confirma e acompanha o estágio da doença.

### Prescrição nutricional
- Limites diários de proteína, sódio, potássio e fósforo: são o núcleo das regras do sistema.
- Restrição hídrica diária: essencial principalmente em diálise.

### Preferências
- Alimentos que não consome e preferências alimentares: torna o plano realista e aumenta a adesão.
- Medicamentos em uso: complementa o contexto clínico do paciente.
