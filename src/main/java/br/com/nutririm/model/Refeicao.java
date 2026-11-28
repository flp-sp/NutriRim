package br.com.nutririm.model;

import java.time.LocalDateTime;

/**
 * Refeição registrada pelo paciente, com os valores nutricionais vindos do chatbot.
 */
public class Refeicao {

    private int id;
    private int idPaciente;
    private String descricao;
    private double calorias;  // kcal
    private double proteina;  // g
    private double sodio;     // mg
    private double potassio;  // mg
    private double fosforo;   // mg
    private LocalDateTime dataHora;

    public Refeicao() {
    }

    // usado ao montar a refeição a partir da resposta do chatbot (id do paciente e data entram depois)
    public Refeicao(String descricao, double calorias, double proteina, double sodio, double potassio, double fosforo) {
        this.descricao = descricao;
        this.calorias = calorias;
        this.proteina = proteina;
        this.sodio = sodio;
        this.potassio = potassio;
        this.fosforo = fosforo;
    }

    // usado ao ler do banco
    public Refeicao(int id, int idPaciente, String descricao, double calorias, double proteina,
                    double sodio, double potassio, double fosforo, LocalDateTime dataHora) {
        this(descricao, calorias, proteina, sodio, potassio, fosforo);
        this.id = id;
        this.idPaciente = idPaciente;
        this.dataHora = dataHora;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getCalorias() {
        return calorias;
    }

    public void setCalorias(double calorias) {
        this.calorias = calorias;
    }

    public double getProteina() {
        return proteina;
    }

    public void setProteina(double proteina) {
        this.proteina = proteina;
    }

    public double getSodio() {
        return sodio;
    }

    public void setSodio(double sodio) {
        this.sodio = sodio;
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

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
