package br.com.nutririm.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Paciente renal acompanhado por um nutricionista.
 * Guarda só a situação atual: antropometria, último exame e prescrição vigente (sem histórico).
 * O nome herdado de Usuario corresponde à coluna nome_completo.
 */
public class Paciente extends Usuario {

    // identificação
    private int idNutricionista;
    private String login;
    private LocalDate dataNascimento;
    private Sexo sexo;

    // clínico e tratamento
    private EstagioDoenca estagioDoenca;
    private ModalidadeTratamento modalidadeTratamento;
    private String outrasDoencas;
    private String alergiaIntolerancia;
    private String preferenciasAlimentares;
    private String medicamentos;

    // antropometria atual
    private double pesoKg;
    private double alturaCm;
    private LocalDate dataMedicao;

    // exame atual
    private double potassio;   // mEq/L
    private double fosforo;    // mg/dL
    private double tfge;       // mL/min/1,73 m²
    private LocalDate dataExame;

    // prescrição vigente
    private double limiteProteina;   // g
    private double limiteSodio;      // mg
    private double limitePotassio;   // mg
    private double limiteFosforo;    // mg
    private Double limiteLiquidos;   // mL, opcional (null quando não há restrição)
    private LocalDate dataInicioPrescricao;

    public Paciente() {
    }

    public Paciente(int idNutricionista, String nomeCompleto, LocalDate dataNascimento, Sexo sexo) {
        super(nomeCompleto);
        this.idNutricionista = idNutricionista;
        this.dataNascimento = dataNascimento;
        this.sexo = sexo;
    }

    @Override
    public String getIdentificadorLogin() {
        return login;
    }

    @Override
    public String getDescricaoPapel() {
        return "Paciente";
    }

    // idade na data de hoje
    public int calcularIdade() {
        return calcularIdade(LocalDate.now());
    }

    // idade em uma data específica
    public int calcularIdade(LocalDate referencia) {
        if (dataNascimento == null) {
            throw new IllegalStateException("Data de nascimento não informada");
        }
        return Period.between(dataNascimento, referencia).getYears();
    }

    // IMC = peso (kg) / altura (m)²
    public double calcularImc() {
        if (pesoKg <= 0 || alturaCm <= 0) {
            throw new IllegalStateException("Peso e altura precisam ser maiores que zero");
        }
        double alturaM = alturaCm / 100.0;
        return pesoKg / (alturaM * alturaM);
    }

    public boolean temRestricaoHidrica() {
        return limiteLiquidos != null;
    }

    public int getIdNutricionista() {
        return idNutricionista;
    }

    public void setIdNutricionista(int idNutricionista) {
        this.idNutricionista = idNutricionista;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public EstagioDoenca getEstagioDoenca() {
        return estagioDoenca;
    }

    public void setEstagioDoenca(EstagioDoenca estagioDoenca) {
        this.estagioDoenca = estagioDoenca;
    }

    public ModalidadeTratamento getModalidadeTratamento() {
        return modalidadeTratamento;
    }

    public void setModalidadeTratamento(ModalidadeTratamento modalidadeTratamento) {
        this.modalidadeTratamento = modalidadeTratamento;
    }

    public String getOutrasDoencas() {
        return outrasDoencas;
    }

    public void setOutrasDoencas(String outrasDoencas) {
        this.outrasDoencas = outrasDoencas;
    }

    public String getAlergiaIntolerancia() {
        return alergiaIntolerancia;
    }

    public void setAlergiaIntolerancia(String alergiaIntolerancia) {
        this.alergiaIntolerancia = alergiaIntolerancia;
    }

    public String getPreferenciasAlimentares() {
        return preferenciasAlimentares;
    }

    public void setPreferenciasAlimentares(String preferenciasAlimentares) {
        this.preferenciasAlimentares = preferenciasAlimentares;
    }

    public String getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(String medicamentos) {
        this.medicamentos = medicamentos;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public double getAlturaCm() {
        return alturaCm;
    }

    public void setAlturaCm(double alturaCm) {
        this.alturaCm = alturaCm;
    }

    public LocalDate getDataMedicao() {
        return dataMedicao;
    }

    public void setDataMedicao(LocalDate dataMedicao) {
        this.dataMedicao = dataMedicao;
    }

    public double getPotassio() {
        return potassio;
    }

    public void setPotassio(double potassio) {
        this.potassio = potassio;
    }

    public double getFosforo() {
        return fosforo;
    }

    public void setFosforo(double fosforo) {
        this.fosforo = fosforo;
    }

    public double getTfge() {
        return tfge;
    }

    public void setTfge(double tfge) {
        this.tfge = tfge;
    }

    public LocalDate getDataExame() {
        return dataExame;
    }

    public void setDataExame(LocalDate dataExame) {
        this.dataExame = dataExame;
    }

    public double getLimiteProteina() {
        return limiteProteina;
    }

    public void setLimiteProteina(double limiteProteina) {
        this.limiteProteina = limiteProteina;
    }

    public double getLimiteSodio() {
        return limiteSodio;
    }

    public void setLimiteSodio(double limiteSodio) {
        this.limiteSodio = limiteSodio;
    }

    public double getLimitePotassio() {
        return limitePotassio;
    }

    public void setLimitePotassio(double limitePotassio) {
        this.limitePotassio = limitePotassio;
    }

    public double getLimiteFosforo() {
        return limiteFosforo;
    }

    public void setLimiteFosforo(double limiteFosforo) {
        this.limiteFosforo = limiteFosforo;
    }

    public Double getLimiteLiquidos() {
        return limiteLiquidos;
    }

    public void setLimiteLiquidos(Double limiteLiquidos) {
        this.limiteLiquidos = limiteLiquidos;
    }

    public LocalDate getDataInicioPrescricao() {
        return dataInicioPrescricao;
    }

    public void setDataInicioPrescricao(LocalDate dataInicioPrescricao) {
        this.dataInicioPrescricao = dataInicioPrescricao;
    }
}
