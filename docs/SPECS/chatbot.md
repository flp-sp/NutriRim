# Especificação
- Nome: Chatbot para dúvidas e registro de alimento
- Descrição: Esta especificação trata do chatbot de IA para dúvidas sobre a rotina alimentar e do registro da alimentação
- Status: implementada
- Requisitos relacionados: `RF04`, `RF05`, `RF06`, `RF07` e `RNF02`

## Como funciona
API gratuita do Gemini (Gemini Free), com a chave guardada no `.env`. O modelo padrão é `gemini-flash-lite-latest`, definido em `GeminiClient` e configurável por `GEMINI_MODEL`. Esse modelo foi escolhido por responder de forma consistente nos testes com a chave do projeto, sem custo. Se o provedor devolver 503 por alta demanda, basta trocar `GEMINI_MODEL` no `.env` para outro modelo disponível na conta.

## Registro de alimento
Um prompt é enviado à API com a descrição da refeição feita pelo paciente e com a instrução sobre o formato da saída. A resposta deve ser um JSON seguindo o exemplo:

```json
{
  "descricao": "Arroz branco, frango grelhado e salada de alface",
  "calorias": 520.0,
  "proteina": 32.5,
  "sodio": 480.0,
  "potassio": 610.0,
  "fosforo": 340.0
}
```

O sistema interpreta o JSON e salva um registro na tabela `refeicao`, associando-o ao paciente autenticado. O `id_paciente` não faz parte da resposta do modelo: o sistema o informa ao salvar no banco.

## Tirar dúvidas
Dúvidas do paciente devem receber como contexto os dados completos do paciente, incluindo a métrica diária. As 5 mensagens anteriores ficam em memória da sessão.
