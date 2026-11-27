# NutriRim

Sistema para gerenciamento de pacientes por nutricionistas e assistente alimentar para pacientes.

> Projeto com fins acadêmicos. Não deve ser utilizado em situações reais, e os dados gerados não devem ser tratados como verdadeiros.

## Nutricionista cadastra pacientes

| ID | Nome | Descrição |
|----|------|-----------|
| RF01 | Login | O sistema deve permitir que nutricionistas e pacientes realizem login. |
| RF02 | Cadastrar nutricionista | O sistema deve permitir o cadastro de nutricionistas. |
| RF03 | Cadastrar paciente | O sistema deve permitir que o nutricionista cadastre pacientes por meio do seu painel. |
| RNF01 | Credenciais do paciente | O paciente acessa o sistema com o login gerado a partir do primeiro e do último nome (sem espaços) e uma senha de 8 letras aleatórias, gerada pelo sistema e informada pelo nutricionista. |

## Paciente verifica sua refeição

| ID | Nome | Descrição |
|----|------|-----------|
| RF04 | Enviar descrição | O paciente deve poder escrever um prompt com a descrição da sua refeição. |
| RF05 | Processar informação | O modelo de linguagem deve processar a descrição enviada pelo paciente e retornar a resposta em um formato pré-definido. |
| RF06 | Retornar saída | O sistema deve exibir a resposta do modelo de linguagem na saída do chatbot. |
| RF07 | Salvar saída | O sistema deve interpretar a resposta em JSON, extrair as informações e salvá-las no banco de dados, associando o registro ao paciente autenticado. |
| RNF02 | Modelo | Gemini Free (API gratuita), com a chave armazenada em `.env`. |

## Dashboard de consumo diário

| ID | Nome | Descrição |
|----|------|-----------|
| RF08 | Dashboard | O sistema deve exibir ao paciente um dashboard completo, construído a partir dos dados das refeições informados por ele e gerados pelo chatbot. |
