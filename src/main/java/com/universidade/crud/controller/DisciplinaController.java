package com.universidade.crud.controller;

import com.universidade.crud.dao.CursoDAO;
import com.universidade.crud.dao.DisciplinaDAO;
import com.universidade.crud.model.Curso;
import com.universidade.crud.model.Disciplina;
import com.universidade.crud.utils.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;

public class DisciplinaController {

    // ---- TABELA ----
    @FXML
    private TableView<Disciplina> tabelaDisciplinas;

    @FXML
    private TableColumn<Disciplina, Long> colId;

    @FXML
    private TableColumn<Disciplina, String> colNome;

    @FXML
    private TableColumn<Disciplina, Integer> colCargaHoraria;

    @FXML
    private TableColumn<Disciplina, String> colCurso;

    // ---- FORM ----
    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtCargaHoraria;

    @FXML
    private ComboBox<Curso> comboCurso;

    private DisciplinaDAO disciplinaDAO;
    private CursoDAO cursoDAO;

    private final ObservableList<Disciplina> disciplinas = FXCollections.observableArrayList();
    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();

    private Disciplina disciplinaSelecionada;

    @FXML
    public void initialize() {
        configurarTabela();
        configurarComboCurso();

        try {
            disciplinaDAO = new DisciplinaDAO();
            cursoDAO = new CursoDAO();

            carregarCursos();
            carregarDisciplinas();
        } catch (Throwable e) {
            e.printStackTrace();
            AlertUtil.erro("Erro",
                    "Erro ao inicializar acesso ao banco:\n" + e.getMessage());
        }
    }

    // ---------- TABELA ----------

    private void configurarTabela() {
        colId.setCellValueFactory(data ->
                new SimpleLongProperty(
                        data.getValue().getId() != null ? data.getValue().getId() : 0L
                ).asObject()
        );

        colNome.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getNome() != null ? data.getValue().getNome() : ""
                )
        );

        colCargaHoraria.setCellValueFactory(data ->
                new SimpleIntegerProperty(
                        data.getValue().getCargaHoraria() != null
                                ? data.getValue().getCargaHoraria()
                                : 0
                ).asObject()
        );

        colCurso.setCellValueFactory(data -> {
            Curso c = data.getValue().getCurso();
            return new SimpleStringProperty(c != null ? c.getNome() : "");
        });

        tabelaDisciplinas.setItems(disciplinas);

        tabelaDisciplinas.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, novo) -> selecionarDisciplina(novo));
    }

    private void carregarDisciplinas() {
        if (disciplinaDAO != null) {
            disciplinas.setAll(disciplinaDAO.findAll());
        }
    }

    private void selecionarDisciplina(Disciplina d) {
        disciplinaSelecionada = d;
        if (d != null) {
            txtNome.setText(d.getNome() != null ? d.getNome() : "");
            txtCargaHoraria.setText(
                    d.getCargaHoraria() != null ? d.getCargaHoraria().toString() : ""
            );
            comboCurso.getSelectionModel().select(d.getCurso());
        } else {
            txtNome.clear();
            txtCargaHoraria.clear();
            comboCurso.getSelectionModel().clearSelection();
        }
    }

    // ---------- COMBOBOX DE CURSOS ----------

    private void configurarComboCurso() {
        comboCurso.setItems(cursos);

        comboCurso.setConverter(new StringConverter<Curso>() {
            @Override
            public String toString(Curso curso) {
                return curso == null ? "" : curso.getNome();
            }

            @Override
            public Curso fromString(String string) {
                return null; // não usamos conversão inversa
            }
        });
    }

    private void carregarCursos() {
        if (cursoDAO != null) {
            List<Curso> lista = cursoDAO.findAll();
            cursos.setAll(lista);
        }
    }

    // ---------- BOTÕES ----------

    @FXML
    private void novo() {
        selecionarDisciplina(null);              // limpa campos
        tabelaDisciplinas.getSelectionModel()
                .clearSelection();      // limpa seleção
    }

    @FXML
    private void salvar() {
        try {
            String nome = txtNome.getText() != null ? txtNome.getText().trim() : "";
            String cargaStr = txtCargaHoraria.getText() != null ? txtCargaHoraria.getText().trim() : "";
            Curso cursoSelecionado = comboCurso.getSelectionModel().getSelectedItem();

            // DEBUG: mostra no console o que está chegando
            System.out.println("=== SALVAR DISCIPLINA ===");
            System.out.println("Nome: [" + nome + "]");
            System.out.println("Carga: [" + cargaStr + "]");
            System.out.println("Curso selecionado: " + (cursoSelecionado != null ? cursoSelecionado.getNome() : "null"));

            // 1) VALIDAÇÃO DE CAMPOS
            if (nome.isEmpty()) {
                AlertUtil.aviso("Campos obrigatórios",
                        "O campo NOME da disciplina está vazio.");
                return;
            }

            if (cargaStr.isEmpty()) {
                AlertUtil.aviso("Campos obrigatórios",
                        "O campo CARGA HORÁRIA está vazio.");
                return;
            }

            if (cursoSelecionado == null) {
                AlertUtil.aviso("Campos obrigatórios",
                        "Selecione um CURSO no combo.");
                return;
            }

            // 2) VALIDAÇÃO DA CARGA HORÁRIA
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

            if (disciplinaDAO == null) {
                AlertUtil.erro("Erro", "DAO de Disciplina não inicializado.");
                return;
            }

            // 3) INSERT / UPDATE DE FATO
            if (disciplinaSelecionada == null) {
                // NOVA disciplina
                Disciplina d = new Disciplina();
                d.setNome(nome);
                d.setCargaHoraria(carga);
                d.setCurso(cursoSelecionado);

                System.out.println("Chamando disciplinaDAO.create(d)...");
                disciplinaDAO.create(d);
                System.out.println("Create OK.");

                AlertUtil.info("Sucesso", "Disciplina cadastrada com sucesso!");
            } else {
                // EDIÇÃO
                disciplinaSelecionada.setNome(nome);
                disciplinaSelecionada.setCargaHoraria(carga);
                disciplinaSelecionada.setCurso(cursoSelecionado);

                System.out.println("Chamando disciplinaDAO.update(disciplinaSelecionada)...");
                disciplinaDAO.update(disciplinaSelecionada);
                System.out.println("Update OK.");

                AlertUtil.info("Sucesso", "Disciplina atualizada com sucesso!");
            }

            carregarDisciplinas(); // atualiza tabela
            novo();                // limpa formulário

        } catch (Exception e) {
            e.printStackTrace();  // aparece o erro completo no console
            AlertUtil.erro("Erro ao salvar disciplina",
                    "Ocorreu um erro ao salvar a disciplina:\n" + e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (disciplinaSelecionada == null) {
            AlertUtil.aviso("Nenhuma disciplina selecionada",
                    "Selecione uma disciplina na tabela para excluir.");
            return;
        }

        boolean confirmar = AlertUtil.confirmacao(
                "Confirmação",
                "Deseja realmente excluir a disciplina \"" + disciplinaSelecionada.getNome() + "\"?"
        );

        if (!confirmar) {
            return;
        }

        try {
            if (disciplinaDAO == null) {
                AlertUtil.erro("Erro", "DAO de Disciplina não inicializado.");
                return;
            }

            disciplinaDAO.delete(disciplinaSelecionada);
            AlertUtil.info("Sucesso", "Disciplina excluída com sucesso!");

            carregarDisciplinas();
            novo();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao excluir disciplina",
                    "Ocorreu um erro ao excluir a disciplina:\n" + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        novo();
    }
}
