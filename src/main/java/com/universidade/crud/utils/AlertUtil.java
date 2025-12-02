package com.universidade.crud.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public class AlertUtil {

    public static void info(String titulo, String msg) {
        criarAlerta(Alert.AlertType.INFORMATION, titulo, msg).showAndWait();
    }

    public static void erro(String titulo, String msg) {
        criarAlerta(Alert.AlertType.ERROR, titulo, msg).showAndWait();
    }

    public static void aviso(String titulo, String msg) {
        criarAlerta(Alert.AlertType.WARNING, titulo, msg).showAndWait();
    }

    /**
     * Mostra um alerta de confirmação e retorna true se o usuário clicar em OK.
     */
    public static boolean confirmacao(String titulo, String msg) {
        Alert alert = criarAlerta(Alert.AlertType.CONFIRMATION, titulo, msg);
        Optional<ButtonType> resultado = alert.showAndWait();

        // Só retorna true se o usuário clicou explicitamente em OK
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    /**
     * Método privado para evitar repetição de código ao criar alertas.
     */
    private static Alert criarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        return alert;
    }
}
