package com.universidade.crud.controller;

import com.universidade.crud.dao.CursoDAO;
import com.universidade.crud.model.Curso;
import com.universidade.crud.utils.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class CursoController {

    @FXML
    private TableView<Curso> tabelaCursos;
    @FXML
    private TableColumn<Curso, Long> colId;
    @FXML
    private TableColumn<Curso, String> colNome;
    @FXML
    private TableColumn<Curso, Integer> colCargaHoraria;

    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtCargaHoraria;

    private CursoDAO cursoDAO;
    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();
    private Curso cursoSelecionado;

    @FXML
    public void initialize() {
        configurarTabela();

        try {
            cursoDAO = new CursoDAO();
            carregarCursos();
        } catch (Throwable e) {
            e.printStackTrace();
            AlertUtil.erro("Erro",
                    "Erro ao inicializar acesso ao banco:\n" + e.getMessage());
        }
    }

    private void configurarTabela() {
        colId.setCellValueFactory(data ->
                new SimpleLongProperty(
                        data.getValue().getId() != null ? data.getValue().getId() : 0L
                ).asObject());

        colNome.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getNome() != null ? data.getValue().getNome() : ""
                ));

        colCargaHoraria.setCellValueFactory(data ->
                new SimpleIntegerProperty(
                        data.getValue().getCargaHoraria() != null
                                ? data.getValue().getCargaHoraria()
                                : 0
                ).asObject());

        tabelaCursos.setItems(cursos);

        tabelaCursos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, novo) -> selecionarCurso(novo));
    }

    private void carregarCursos() {
        if (cursoDAO != null) {
            cursos.setAll(cursoDAO.findAll());
        }
    }

    private void selecionarCurso(Curso curso) {
        cursoSelecionado = curso;
        if (curso != null) {
            txtNome.setText(curso.getNome() != null ? curso.getNome() : "");
            txtCargaHoraria.setText(
                    curso.getCargaHoraria() != null
                            ? curso.getCargaHoraria().toString()
                            : ""
            );
        } else {
            txtNome.clear();
            txtCargaHoraria.clear();
        }
    }

    @FXML
    private void novo() {
        selecionarCurso(null);
        tabelaCursos.getSelectionModel().clearSelection();
    }

    @FXML
    private void salvar() {
        try {
            String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
            String cargaStr = txtCargaHoraria.getText() != null ? txtCargaHoraria.getText().trim() : "";

            if (nome.isEmpty() || cargaStr.isEmpty()) {
                AlertUtil.aviso("Campos obrigatórios",
                        "Preencha o nome e a carga horária.");
                return;
            }

            Integer carga;
            try {
                carga = Integer.valueOf(cargaStr);
                if (carga <= 0) {
                    AlertUtil.aviso("Valor inválido",
                            "A carga horária deve ser maior que zero.");
                    return;
                }
            } catch (NumberFormatException e) {
                AlertUtil.aviso("Valor inválido",
                        "Informe um número inteiro válido para a carga horária.");
                return;
            }

            if (cursoDAO == null) {
                AlertUtil.erro("Erro", "DAO não inicializado.");
                return;
            }

            if (cursoSelecionado == null) {
                Curso c = new Curso();
                c.setNome(nome);
                c.setCargaHoraria(carga);
                cursoDAO.create(c);
                AlertUtil.info("Sucesso", "Curso cadastrado com sucesso!");
            } else {
                cursoSelecionado.setNome(nome);
                cursoSelecionado.setCargaHoraria(carga);
                cursoDAO.update(cursoSelecionado);
                AlertUtil.info("Sucesso", "Curso atualizado com sucesso!");
            }

            carregarCursos();
            novo();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao salvar curso",
                    "Ocorreu um erro ao salvar o curso:\n" + e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (cursoSelecionado == null) {
            AlertUtil.aviso("Nenhum curso selecionado",
                    "Selecione um curso na tabela para excluir.");
            return;
        }

        boolean confirmar = AlertUtil.confirmacao(
                "Confirmação",
                "Deseja realmente excluir o curso \"" + cursoSelecionado.getNome() + "\"?"
        );

        if (!confirmar) {
            return;
        }

        try {
            if (cursoDAO == null) {
                AlertUtil.erro("Erro", "DAO não inicializado.");
                return;
            }

            cursoDAO.delete(cursoSelecionado);
            AlertUtil.info("Sucesso", "Curso excluído com sucesso!");
            carregarCursos();
            novo();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao excluir curso",
                    "Ocorreu um erro ao excluir o curso:\n" + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        novo();
    }
}
