package com.igreja.financeiro.domain.util;

/** Validação de dígitos verificadores do CPF (com ou sem máscara). */
public final class CpfValidator {

    private CpfValidator() {
    }

    public static String apenasDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean isValido(String valor) {
        String cpf = apenasDigitos(valor);
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int resto = soma % 11;
        int dv1 = (resto < 2) ? 0 : 11 - resto;
        if (dv1 != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        resto = soma % 11;
        int dv2 = (resto < 2) ? 0 : 11 - resto;
        return dv2 == Character.getNumericValue(cpf.charAt(10));
    }
}
