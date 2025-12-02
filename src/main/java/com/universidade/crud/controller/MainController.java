package com.universidade.crud.controller;

import com.universidade.crud.utils.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

public class MainController {

    @FXML
    private StackPane conteudoCentro;

    private void carregarConteudo(String fxml) {
        try {
            String caminho = "/view/" + fxml;
            URL resource = getClass().getResource(caminho);

            if (resource == null) {
                throw new IllegalStateException("FXML não encontrado no classpath: " + caminho);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Node node = loader.load();

            conteudoCentro.getChildren().setAll(node);

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao carregar tela",
                    "Não foi possível carregar o arquivo FXML.\n" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro inesperado",
                    "Ocorreu um erro ao trocar o conteúdo da tela.\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirCursos() {
        carregarConteudo("CursoView.fxml");
    }

    @FXML
    private void abrirDisciplinas() {
        carregarConteudo("DisciplinaView.fxml");
    }

    @FXML
    private void abrirProfessores() {
        carregarConteudo("ProfessorView.fxml");
    }

    @FXML
    private void abrirTurmas() {
        carregarConteudo("TurmaView.fxml");
    }
}
