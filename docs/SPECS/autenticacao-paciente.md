# Especificação
- Nome: Autenticação do paciente
- Descrição: Esta especificação trata do login do paciente com as credenciais geradas no cadastro
- Status: implementada
- Requisitos relacionados: `RF01` e `RNF01`

O paciente faz login com o `login` gerado no cadastro (primeiro e último nome, sem espaços, com sufixo de três dígitos quando repetido) e a senha de 8 letras aleatórias informada pelo nutricionista.

A senha é armazenada como hash e não aparece em texto puro no sistema.

> Recuperação de senha: a definir.
