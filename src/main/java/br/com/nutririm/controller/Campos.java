package br.com.nutririm.controller;

import br.com.nutririm.exception.ValidacaoException;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Leitura dos campos de formulário (números com vírgula e datas dd/mm/aaaa).
 */
final class Campos {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Campos() {
    }

    // número obrigatório; nome no formato "o peso", "a altura"...
    static double numero(TextField campo, String nome) throws ValidacaoException {
        Double valor = numeroOpcional(campo, nome);
        if (valor == null) {
            throw new ValidacaoException("Informe " + nome + ".");
        }
        return valor;
    }

    // campo vazio vira 0; quem decide se 0 é aceito é o service (assim os erros saem na ordem do formulário)
    static double numeroOuZero(TextField campo, String nome) throws ValidacaoException {
        Double valor = numeroOpcional(campo, nome);
        return valor == null ? 0 : valor;
    }

    // aceita 70,5 / 70.5 / 2000 / 2.000,5; campo vazio devolve null
    static Double numeroOpcional(TextField campo, String nome) throws ValidacaoException {
        String texto = campo.getText() == null ? "" : campo.getText().strip();
        if (texto.isEmpty()) {
            return null;
        }
        if (!texto.matches("[0-9.,]+")) {
            throw new ValidacaoException("Valor inválido para " + nome + ".");
        }
        if (texto.contains(",")) {
            texto = texto.replace(".", "").replace(",", ".");   // 2.000,5 -> 2000.5
        } else if (texto.matches("\\d{1,3}(\\.\\d{3})+")) {
            // "2.000" pode ser dois mil ou dois; melhor pedir para digitar de novo do que gravar errado
            throw new ValidacaoException("Valor ambíguo para " + nome
                    + ". Escreva sem ponto de milhar (ex.: 2000) e use vírgula nos decimais (ex.: 12,5).");
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor inválido para " + nome + ".");
        }
    }

    // lê o texto digitado (mesmo sem apertar Enter no DatePicker); campo vazio devolve null
    static LocalDate data(DatePicker campo, String nome) throws ValidacaoException {
        String texto = campo.getEditor().getText();
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            LocalDate data = LocalDate.parse(texto.strip(), FORMATO_DATA);
            campo.setValue(data);
            return data;
        } catch (DateTimeParseException e) {
            throw new ValidacaoException("Data inválida para " + nome + ". Use dd/mm/aaaa.");
        }
    }

    // faz o DatePicker mostrar e aceitar datas no formato dd/mm/aaaa
    static void configurarData(DatePicker campo) {
        campo.setPromptText("dd/mm/aaaa");
        campo.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate data) {
                return data == null ? "" : FORMATO_DATA.format(data);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.strip(), FORMATO_DATA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }
}
