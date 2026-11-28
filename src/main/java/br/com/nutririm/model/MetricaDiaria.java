package br.com.nutririm.model;

import java.time.LocalDate;

/**
 * Soma dos nutrientes consumidos pelo paciente em um dia.
 * Existe no máximo uma por paciente por data.
 */
public class MetricaDiaria {

    private int id;
    private int idPaciente;
    private LocalDate data;
    private double totalProteina;  // g
    private double totalSodio;     // mg
    private double totalPotassio;  // mg
    private double totalFosforo;   // mg

    public MetricaDiaria() {
    }

    // métrica de um dia ainda sem refeições (totais zerados)
    public MetricaDiaria(int idPaciente, LocalDate data) {
        this.idPaciente = idPaciente;
        this.data = data;
    }

    // usado ao ler do banco
    public MetricaDiaria(int id, int idPaciente, LocalDate data, double totalProteina,
                         double totalSodio, double totalPotassio, double totalFosforo) {
        this(idPaciente, data);
        this.id = id;
        this.totalProteina = totalProteina;
        this.totalSodio = totalSodio;
        this.totalPotassio = totalPotassio;
        this.totalFosforo = totalFosforo;
    }

    // soma os nutrientes de uma refeição aos totais do dia
    public void adicionar(Refeicao refeicao) {
        totalProteina += refeicao.getProteina();
        totalSodio += refeicao.getSodio();
        totalPotassio += refeicao.getPotassio();
        totalFosforo += refeicao.getFosforo();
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

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public double getTotalProteina() {
        return totalProteina;
    }

    public void setTotalProteina(double totalProteina) {
        this.totalProteina = totalProteina;
    }

    public double getTotalSodio() {
        return totalSodio;
    }

    public void setTotalSodio(double totalSodio) {
        this.totalSodio = totalSodio;
    }

    public double getTotalPotassio() {
        return totalPotassio;
    }

    public void setTotalPotassio(double totalPotassio) {
        this.totalPotassio = totalPotassio;
    }

    public double getTotalFosforo() {
        return totalFosforo;
    }

    public void setTotalFosforo(double totalFosforo) {
        this.totalFosforo = totalFosforo;
    }
}
