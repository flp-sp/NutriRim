# Especificação
- Nome: Prompts e resposta persistente
- Descrição: Esta especificação permite salvar os prompts feitos pelos pacientes, para ser analisado pela equipe de desenvolvimento
- Status: implementada

Há uma nova tabela no banco chamada `prompt`, os dados dela são:
- `id`: Auto incremento feito pelo banco
- `id_paciente`: Id do paciente que enviou o prompt
- `data_horario`: momento em que a mensagem foi enviada
- `tipo`: `R` para prompts do tipo Refeição e `D` para prompts do tipo Dúvidas
- `prompt_usuario`: texto que o usuário enviou pro modelo
- `resposta_modelo`: resposta do modelo ao usuário

## Regras
- Toda mensagem que chega a ser enviada à API é registrada, inclusive quando a chamada falha.
- Mensagens recusadas antes do envio (vazias ou com mais de 2000 caracteres) não são registradas.
- Se a API falhar, der timeout ou devolver uma resposta vazia, o prompt é salvo com `resposta_modelo` nula.
- No modo de registro de refeição, `resposta_modelo` guarda o resumo exibido ao paciente. Se a resposta não puder ser tratada (JSON inválido, refeição não identificada ou erro ao salvar a refeição), o campo fica nulo.
- Se o paciente sair ou outro entrar enquanto o Gemini responde, nada é registrado.
- Se a gravação do prompt falhar, o erro é ignorado silenciosamente para não afetar o chat.
- A tabela serve apenas para análise interna; não precisa ser acessível pelo sistema no momento.

> Confira o novo script de criação de tabelas scripts/sql/script_tabelas_nutririm.sql
