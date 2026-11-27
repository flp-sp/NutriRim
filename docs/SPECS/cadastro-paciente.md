# Especificação
- Nome: Cadastro dos `pacientes`
- Descrição: Essa especificação vai tratar do cadastro dos pacientes feitos por um nutricionista
- Status: não iniciada
- Requisitos relacionados: `RF03` e `RNF01`

No painel do nutricionista ele vai poder gerenciar os pacientes, ao selecionar `cadastrar paciente` ele deve preencher os `Dados necessários`. Após isso ele clica em `salvar`, os dados são salvos no banco de dados e uma senha é gerada aleatoriamente. O acesso é feito com o nome do paciente(Primeiro e último sem espaço, ex.: Alberto Silva Santos = AlbertoSantos) e a senha gerada fornecida ao paciente pelo nutricionista.

> Em caso de nomes duplicados adicione um número de três dígitos ao final do nome antes de salva-lo

## Dados necessários
- Identificação
Nome completo: identifica o paciente.

Data de nascimento / idade: a idade influencia a necessidade proteica e energética, e permite sinalizar pacientes com mais de 60 anos.

Sexo: entra nos cálculos de TFGe e de necessidade energética.

- Clínico e tratamento
Estágio da doença renal: G1 a G5; define o nível de restrição alimentar.

Modalidade de tratamento: conservador, hemodiálise, diálise peritoneal ou pós-transplante. Muda totalmente as regras (por exemplo, pacientes em diálise precisam de mais proteína).

Outras doenças associadas: principalmente diabetes e hipertensão, que alteram o plano alimentar.

Alergias e intolerâncias alimentares : evita recomendações perigosas.

- Antropometria
Peso atual: base para calcular proteínas e calorias por kg.

Altura: com o peso, gera o IMC automaticamente, sem coleta extra.

Exames laboratoriais
Potássio: risco de hipercalemia, muito relevante na DRC.

Fósforo: controle de alimentos ricos em fósforo.

TFGe: confirma e acompanha o estágio da doença.

- Prescrição nutricional
Limites diários de proteína, sódio, potássio e fósforo: são o núcleo das regras do sistema.

Restrição hídrica diária: essencial principalmente em diálise.

- Preferências
Alimentos que não consome / preferências alimentares: torna o plano realista e aumenta a adesão.