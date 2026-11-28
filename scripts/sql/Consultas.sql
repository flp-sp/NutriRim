-- Consultas complexas usadas no NutriRim (PostgreSQL)
-- No sistema os valores entram como parâmetros (?) nos DAOs; aqui estão com valores de exemplo
-- (paciente 1, dia 28/11/2026) para poderem ser executadas direto no banco.


-- 1) Recalcular a métrica do dia a partir das refeições (SUM)
--    MetricaDiariaDAO.recalcularDoDia: roda sempre que uma refeição é registrada e ao abrir o dashboard.
--    Cria a linha do dia ou atualiza a que já existe (uma métrica por paciente por dia).
INSERT INTO metrica_diaria (id_paciente, data, total_proteina, total_sodio, total_potassio, total_fosforo)
SELECT 1, DATE '2026-11-28',
       COALESCE(SUM(proteina), 0),
       COALESCE(SUM(sodio), 0),
       COALESCE(SUM(potassio), 0),
       COALESCE(SUM(fosforo), 0)
FROM refeicao
WHERE id_paciente = 1
  AND data_hora >= TIMESTAMP '2026-11-28 00:00'
  AND data_hora < TIMESTAMP '2026-11-29 00:00'
ON CONFLICT (id_paciente, data) DO UPDATE SET
    total_proteina = EXCLUDED.total_proteina,
    total_sodio = EXCLUDED.total_sodio,
    total_potassio = EXCLUDED.total_potassio,
    total_fosforo = EXCLUDED.total_fosforo
RETURNING id_metrica, id_paciente, data, total_proteina, total_sodio, total_potassio, total_fosforo;


-- 2) Consumo do dia comparado com a prescrição vigente (INNER JOIN)
--    MetricaDiariaDAO.compararComPrescricao: alimenta os cartões do dashboard.
SELECT m.total_proteina, m.total_sodio, m.total_potassio, m.total_fosforo,
       p.limite_proteina, p.limite_sodio, p.limite_potassio, p.limite_fosforo
FROM metrica_diaria m
INNER JOIN paciente p ON p.id_paciente = m.id_paciente
WHERE m.id_paciente = 1
  AND m.data = DATE '2026-11-28';


-- 3) Quantidade de refeições e calorias do dia (COUNT, SUM e GROUP BY)
--    RefeicaoDAO.resumirDia: linha de resumo do dashboard.
SELECT CAST(data_hora AS DATE) AS dia,
       COUNT(id_refeicao) AS quantidade,
       SUM(calorias) AS calorias
FROM refeicao
WHERE id_paciente = 1
  AND data_hora >= TIMESTAMP '2026-11-28 00:00'
  AND data_hora < TIMESTAMP '2026-11-29 00:00'
GROUP BY CAST(data_hora AS DATE);


-- 4) Logins já usados com a mesma base (LIKE sem diferenciar maiúsculas)
--    PacienteDAO.buscarLoginsComBase: usado para escolher o sufixo 001, 002... no cadastro do paciente.
SELECT login
FROM paciente
WHERE lower(login) LIKE lower('AlbertoSantos%') ESCAPE '\';
