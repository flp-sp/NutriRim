package br.com.nutririm.model;

import java.time.LocalDateTime;

/**
 * Registro interno de uma mensagem enviada ao chatbot e da resposta mostrada ao paciente.
 * Serve para a equipe de desenvolvimento analisar o uso do modelo; não há tela para consulta.
 */
public class Prompt {

    private int id;
    private int idPaciente;
    private LocalDateTime dataHorario;
    private TipoPrompt tipo;
    private String promptUsuario;
    private String respostaModelo;

    public Prompt() {
    }

    // usado antes de salvar (o id é gerado pelo banco)
    public Prompt(int idPaciente, LocalDateTime dataHorario, TipoPrompt tipo,
                  String promptUsuario, String respostaModelo) {
        this.idPaciente = idPaciente;
        this.dataHorario = dataHorario;
        this.tipo = tipo;
        this.promptUsuario = promptUsuario;
        this.respostaModelo = respostaModelo;
    }

    // usado ao ler do banco
    public Prompt(int id, int idPaciente, LocalDateTime dataHorario, TipoPrompt tipo,
                  String promptUsuario, String respostaModelo) {
        this(idPaciente, dataHorario, tipo, promptUsuario, respostaModelo);
        this.id = id;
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

    public LocalDateTime getDataHorario() {
        return dataHorario;
    }

    public void setDataHorario(LocalDateTime dataHorario) {
        this.dataHorario = dataHorario;
    }

    public TipoPrompt getTipo() {
        return tipo;
    }

    public void setTipo(TipoPrompt tipo) {
        this.tipo = tipo;
    }

    public String getPromptUsuario() {
        return promptUsuario;
    }

    public void setPromptUsuario(String promptUsuario) {
        this.promptUsuario = promptUsuario;
    }

    public String getRespostaModelo() {
        return respostaModelo;
    }

    public void setRespostaModelo(String respostaModelo) {
        this.respostaModelo = respostaModelo;
    }

    @Override
    public String toString() {
        return promptUsuario;
    }
}
