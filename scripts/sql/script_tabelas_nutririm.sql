-- Tabelas do NutriRim (PostgreSQL)
-- Rodar dentro do banco ja criado. No Neon o banco e criado pelo painel.

CREATE TABLE nutricionista (
    id_nutricionista SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(60) NOT NULL
);

CREATE TABLE paciente (
    id_paciente SERIAL PRIMARY KEY,
    id_nutricionista INTEGER NOT NULL REFERENCES nutricionista (id_nutricionista),

    -- identificacao
    login VARCHAR(60) NOT NULL UNIQUE,
    nome_completo VARCHAR(120) NOT NULL,
    data_nascimento DATE NOT NULL,
    sexo CHAR(1) NOT NULL CHECK (sexo IN ('M', 'F')),
    senha_hash VARCHAR(60) NOT NULL,

    -- clinico e tratamento
    estagio_doenca VARCHAR(3) NOT NULL
        CHECK (estagio_doenca IN ('G1', 'G2', 'G3a', 'G3b', 'G4', 'G5')),
    modalidade_tratamento VARCHAR(20) NOT NULL
        CHECK (modalidade_tratamento IN ('CONSERVADOR', 'HEMODIALISE', 'DIALISE_PERITONEAL', 'POS_TRANSPLANTE')),
    outras_doencas VARCHAR(255),
    alergia_intolerancia VARCHAR(255),
    preferencias_alimentares VARCHAR(255),
    medicamentos VARCHAR(255),

    -- antropometria atual
    peso_kg NUMERIC(5, 2) NOT NULL,
    altura_cm NUMERIC(5, 2) NOT NULL,
    data_medicao DATE NOT NULL,

    -- exame atual
    potassio NUMERIC(5, 2) NOT NULL,   -- mEq/L
    fosforo NUMERIC(5, 2) NOT NULL,    -- mg/dL
    tfge NUMERIC(6, 2) NOT NULL,       -- mL/min/1,73 m2
    data_exame DATE NOT NULL,

    -- prescricao vigente
    limite_proteina NUMERIC(7, 2) NOT NULL,  -- g
    limite_sodio NUMERIC(8, 2) NOT NULL,     -- mg
    limite_potassio NUMERIC(8, 2) NOT NULL,  -- mg
    limite_fosforo NUMERIC(8, 2) NOT NULL,   -- mg
    limite_liquidos NUMERIC(7, 2),           -- mL, opcional
    data_inicio_prescricao DATE NOT NULL
);

CREATE TABLE refeicao (
    id_refeicao SERIAL PRIMARY KEY,
    id_paciente INTEGER NOT NULL REFERENCES paciente (id_paciente),
    descricao VARCHAR(300) NOT NULL,
    calorias NUMERIC(8, 2) NOT NULL,  -- kcal
    proteina NUMERIC(8, 2) NOT NULL,  -- g
    sodio NUMERIC(8, 2) NOT NULL,     -- mg
    potassio NUMERIC(8, 2) NOT NULL,  -- mg
    fosforo NUMERIC(8, 2) NOT NULL,   -- mg
    data_hora TIMESTAMP NOT NULL
);

CREATE INDEX idx_refeicao_paciente_data ON refeicao (id_paciente, data_hora);

CREATE TABLE metrica_diaria (
    id_metrica SERIAL PRIMARY KEY,
    id_paciente INTEGER NOT NULL REFERENCES paciente (id_paciente),
    data DATE NOT NULL,
    total_proteina NUMERIC(10, 2) NOT NULL DEFAULT 0,
    total_sodio NUMERIC(10, 2) NOT NULL DEFAULT 0,
    total_potassio NUMERIC(10, 2) NOT NULL DEFAULT 0,
    total_fosforo NUMERIC(10, 2) NOT NULL DEFAULT 0,
    UNIQUE (id_paciente, data)  -- uma metrica por paciente por dia
);

CREATE TABLE prompt (
    id SERIAL PRIMARY KEY,
    data_horario TIMESTAMP NOT NULL,
    tipo CHAR(1) NOT NULL CHECK (tipo IN ('R', 'D')),
    prompt_usuario TEXT NOT NULL,
    resposta_modelo TEXT,
    id_paciente INT NOT NULL REFERENCES paciente (id_paciente)
);