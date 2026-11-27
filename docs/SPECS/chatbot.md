# Especificação
- Nome: Chatbot para dúvidas e registro de alimento
- Descrição: Essa especificação vai ser responsável pelo chatbot de IA para dúvidas sobre a rotina alimentar e tratamento do registro da alimentação
- Status: não iniciada
- Requisitos relacionados: `RF03` e `RNF01`

## Como funciona
API gratuita do gemini, chave guardada no .env.

## Registro de alimento
Um prompt deve ser injetado na API com a entrada do usuário descrevendo sua refeição e falando como deve ser a saída, tem que ser uma saída estruturada específica para funcionar com o slicing de strings para mandar pro banco de dados, a resposta para o sistema deve ser um json seguindo o exemplo:
```json
{
  "id_paciente": 1, // Sujeito a alteração caso seja melhor o sistema passar o id do paciente do que o modelo
  "descricao": "Arroz branco, frango grelhado e salada de alface",
  "calorias": 520.0,
  "proteina": 32.5,
  "sodio": 480.0,
  "potassio": 610.0,
  "fosforo": 340.0
}
```
O sistema trata isso e salva em um registro na tabela refeição

## Tirar dúvidas
Prompts do usuário normais com dúvidas devem receber os dados completos do, incluindo metrica diária como contexto para o modelo. Além de manter 5 mensagens anteriores no contexto para memória.