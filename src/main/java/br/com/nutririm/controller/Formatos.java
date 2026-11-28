package br.com.nutririm.controller;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatação de números e datas para exibir nas telas (padrão brasileiro).
 */
final class Formatos {

    private static final Locale BRASIL = Locale.of("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatos() {
    }

    // até 'casas' casas decimais, sem zeros sobrando: 70.5 -> "70,5", 2000.0 -> "2.000"
    static String numero(double valor, int casas) {
        NumberFormat formato = NumberFormat.getNumberInstance(BRASIL);
        formato.setMaximumFractionDigits(casas);
        return formato.format(valor);
    }

    // sempre com o mesmo número de casas: 23.02 -> "23,0"
    static String numeroFixo(double valor, int casas) {
        NumberFormat formato = NumberFormat.getNumberInstance(BRASIL);
        formato.setMinimumFractionDigits(casas);
        formato.setMaximumFractionDigits(casas);
        return formato.format(valor);
    }

    static String numero(double valor, int casas, String unidade) {
        return numero(valor, casas) + " " + unidade;
    }

    static String data(LocalDate data) {
        return data == null ? "—" : DATA.format(data);
    }

    // texto opcional: mostra um traço quando não foi preenchido
    static String texto(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }
}
