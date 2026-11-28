# Especificação
- Nome: Dashboard de consumo diário
- Descrição: Esta especificação trata da tela de acompanhamento do consumo do paciente
- Status: implementada (alertas de limite a definir)
- Requisitos relacionados: `RF08`

O dashboard do paciente reúne as refeições registradas no dia e a métrica diária correspondente.

## Informações exibidas
- Total de proteína, sódio, potássio e fósforo consumidos no dia.
- Limites da prescrição vigente para comparação.
- Quantidade de refeições e calorias do dia, e a lista das refeições com seus nutrientes.

A métrica diária é recalculada (soma das refeições do dia) sempre que uma refeição é registrada e ao abrir o dashboard. Enquanto os alertas não forem definidos, o dashboard mostra o valor consumido, o limite, a porcentagem do limite e quanto ainda resta, sem destaque de cor.

> Regras e aparência dos alertas de limite: a definir.
