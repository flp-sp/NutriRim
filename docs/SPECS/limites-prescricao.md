# Especificação
- Nome: Limites e prescrição nutricional
- Descrição: Esta especificação trata dos limites diários definidos pelo nutricionista e usados nas regras do sistema
- Status: implementada (regras de cálculo e alertas a definir)
- Requisitos relacionados: `RF03` e `RF08`

A prescrição fica junto dos dados do paciente e é preenchida no cadastro. Existe uma prescrição vigente por paciente.

## Limites
- Proteína (g)
- Sódio (mg)
- Potássio (mg)
- Fósforo (mg)
- Restrição hídrica diária (mL), opcional

Os limites são usados para comparar com a métrica diária e gerar alertas no dashboard.

> Regras de cálculo por estágio da doença ou modalidade de tratamento: a definir.
