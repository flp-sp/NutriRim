CREATE DATABASE NutriRim;

CREATE TABLE Nutricionista(
id_nutricionista SERIAL PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
email VARCHAR(100) NOT NULL UNIQUE,
senha VARCHAR(50) NOT NULL
);

CREATE TABLE Paciente(
id_paciente SERIAL PRIMARY KEY,
fk_id_nutricionista INTEGER NOT NULL,
nome_completo VARCHAR(120) NOT NULL,
data_nascimento DATE NOT NULL,
sexo CHAR(1) NOT NULL,
estagio_doenca CHAR(2) NOT NULL,
modalidade_tratamento CHAR(1) NOT NULL,
outras_doencas VARCHAR(120),
alergia_intolerancia VARCHAR(120),
peso_kg DECIMAL(6, 2) NOT NULL,
altura_cm DECIMAL(6, 2) NOT NULL,
data_registro_antoprometria DATE NOT NULL,
potassio_mEgL DECIMAL NOT NULL,
fosforo_mgdL DECIMAL NOT NULL,
tfge_mL_min DECIMAL NOT NULL,
data_exame DATE NOT NULL,
limite_proteina_mg DECIMAL NOT NULL,
limite_sodio_mg DECIMAL NOT NULL,
limite_potassio_mg DECIMAL NOT NULL,
limite_fosforo_mg DECIMAL NOT NULL,
limite_liquidos_mL DECIMAL NOT NULL,
data_inicio_prescricao DATE NOT NULL,
prescricao_ativa BOOLEAN NOT NULL,
FOREIGN KEY (fk_id_nutricionista)
REFERENCES Nutricionista(id_nutricionista)  
);

CREATE TABLE Refeicao(
id_refeicao SERIAL PRIMARY KEY,
fk_id_paciente INTEGER NOT NULL,
descricao VARCHAR(300) NOT NULL,
calorias DECIMAL NOT NULL,
proteina DECIMAL NOT NULL,
sodio DECIMAL NOT NULL,
potassio DECIMAL NOT NULL,
fosforo DECIMAL NOT NULL,
data_hora_refeicao TIMESTAMP NOT NULL,
FOREIGN KEY(fk_id_paciente)
REFERENCES Paciente(id_paciente)
);

CREATE TABLE Metrica_Diaria(
id_metrica SERIAL PRIMARY KEY,
fk_id_paciente INTEGER NOT NULL,
data_metrica DATE NOT NULL,
total_proteina DECIMAL NOT NULL,
total_sodio DECIMAL NOT NULL,
total_potassio DECIMAL NOT NULL,
total_fosforo DECIMAL NOT NULL,
FOREIGN KEY(fk_id_paciente)
REFERENCES Paciente(id_paciente)
);