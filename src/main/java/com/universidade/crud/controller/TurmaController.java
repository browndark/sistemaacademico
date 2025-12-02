package com.universidade.crud.controller;

import com.universidade.crud.dao.CursoDAO;
import com.universidade.crud.dao.DisciplinaDAO;
import com.universidade.crud.dao.ProfessorDAO;
import com.universidade.crud.dao.TurmaDAO;
import com.universidade.crud.model.Curso;
import com.universidade.crud.model.Disciplina;
import com.universidade.crud.model.Professor;
import com.universidade.crud.model.Turma;
import com.universidade.crud.utils.AlertUtil;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;

public class TurmaController {

    // ---- TABELA ----
    @FXML
    private TableView<Turma> tabelaTurmas;

    @FXML
    private TableColumn<Turma, Long> colId;

    @FXML
    private TableColumn<Turma, String> colCodigo;

    @FXML
    private TableColumn<Turma, String> colCurso;

    @FXML
    private TableColumn<Turma, String> colDisciplina;

    @FXML
    private TableColumn<Turma, String> colProfessor;

    // ---- FORM ----
    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<Curso> comboCurso;

    @FXML
    private ComboBox<Disciplina> comboDisciplina;

    @FXML
    private ComboBox<Professor> comboProfessor;

    private CursoDAO cursoDAO;
    private DisciplinaDAO disciplinaDAO;
    private ProfessorDAO professorDAO;
    private TurmaDAO turmaDAO;

    private final ObservableList<Turma> turmas = FXCollections.observableArrayList();
    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();
    private final ObservableList<Disciplina> disciplinas = FXCollections.observableArrayList();
    private final ObservableList<Professor> professores = FXCollections.observableArrayList();

    private Turma turmaSelecionada;

    @FXML
    public void initialize() {
        configurarTabela();
        configurarComboCurso();
        configurarComboDisciplina();
        configurarComboProfessor();

        try {
            cursoDAO = new CursoDAO();
            disciplinaDAO = new DisciplinaDAO();
            professorDAO = new ProfessorDAO();
            turmaDAO = new TurmaDAO(); // Inicializando o TurmaDAO

            // Carregar os dados do banco
            carregarCursos();
            carregarDisciplinas();
            carregarProfessores();
            carregarTurmas();
        } catch (Throwable e) {
            e.printStackTrace();
            AlertUtil.erro("Erro", "Erro ao inicializar acesso ao banco:\n" + e.getMessage());
        }
    }

    // ---------- TABELA ----------
    private void configurarTabela() {
        colId.setCellValueFactory(data -> new SimpleLongProperty(data.getValue().getId() != null ? data.getValue().getId() : 0L).asObject());
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colCurso.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDisciplina().getCurso().getNome()));
        colDisciplina.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDisciplina().getNome()));
        colProfessor.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProfessor().getNome()));

        tabelaTurmas.setItems(turmas);

        tabelaTurmas.getSelectionModel().selectedItemProperty().addListener((obs, old, novo) -> selecionarTurma(novo));
    }

    private void carregarTurmas() {
        if (turmaDAO != null) {
            turmas.setAll(turmaDAO.findAll());
        }
    }

    private void selecionarTurma(Turma turma) {
        turmaSelecionada = turma;
        if (turma != null) {
            txtCodigo.setText(turma.getCodigo());
            comboCurso.getSelectionModel().select(turma.getDisciplina().getCurso());
            comboDisciplina.getSelectionModel().select(turma.getDisciplina());
            comboProfessor.getSelectionModel().select(turma.getProfessor());
        } else {
            txtCodigo.clear();
            comboCurso.getSelectionModel().clearSelection();
            comboDisciplina.getSelectionModel().clearSelection();
            comboProfessor.getSelectionModel().clearSelection();
        }
    }

    // ---------- COMBOBOXES ----------
    private void configurarComboCurso() {
        comboCurso.setItems(cursos);
        comboCurso.setConverter(new StringConverter<Curso>() {
            @Override
            public String toString(Curso curso) {
                return curso != null ? curso.getNome() : "";
            }

            @Override
            public Curso fromString(String string) {
                return null; // Não usamos conversão inversa
            }
        });
    }

    private void configurarComboDisciplina() {
        comboDisciplina.setItems(disciplinas);
        comboDisciplina.setConverter(new StringConverter<Disciplina>() {
            @Override
            public String toString(Disciplina disciplina) {
                return disciplina != null ? disciplina.getNome() : "";
            }

            @Override
            public Disciplina fromString(String string) {
                return null; // Não usamos conversão inversa
            }
        });
    }

    private void configurarComboProfessor() {
        comboProfessor.setItems(professores);
        comboProfessor.setConverter(new StringConverter<Professor>() {
            @Override
            public String toString(Professor professor) {
                return professor != null ? professor.getNome() : "";
            }

            @Override
            public Professor fromString(String string) {
                return null; // Não usamos conversão inversa
            }
        });
    }

    // ---------- CARREGAR DADOS DO BANCO ----------
    private void carregarCursos() {
        if (cursoDAO != null) {
            cursos.setAll(cursoDAO.findAll());
        }
    }

    private void carregarDisciplinas() {
        if (disciplinaDAO != null) {
            disciplinas.setAll(disciplinaDAO.findAll());
        }
    }

    private void carregarProfessores() {
        if (professorDAO != null) {
            professores.setAll(professorDAO.findAll());
        }
    }

    // ---------- BOTÕES ----------
    @FXML
    private void novo() {
        selecionarTurma(null);
        tabelaTurmas.getSelectionModel().clearSelection();
    }

    @FXML
    private void salvar() {
        try {
            String codigo = txtCodigo.getText();
            Curso cursoSelecionado = comboCurso.getSelectionModel().getSelectedItem();
            Disciplina disciplinaSelecionada = comboDisciplina.getSelectionModel().getSelectedItem();
            Professor professorSelecionado = comboProfessor.getSelectionModel().getSelectedItem();

            if (codigo.isEmpty() || cursoSelecionado == null || disciplinaSelecionada == null || professorSelecionado == null) {
                AlertUtil.aviso("Campos obrigatórios", "Preencha todos os campos.");
                return;
            }

            if (turmaDAO == null) {
                AlertUtil.erro("Erro", "DAO de Turma não inicializado.");
                return;
            }

            if (turmaSelecionada == null) {
                Turma turma = new Turma();
                turma.setCodigo(codigo);
                turma.setDisciplina(disciplinaSelecionada);
                turma.setProfessor(professorSelecionado);
                turma.setCurso(cursoSelecionado);
                turmaDAO.create(turma);
                AlertUtil.info("Sucesso", "Turma cadastrada com sucesso!");
            } else {
                turmaSelecionada.setCodigo(codigo);
                turmaSelecionada.setDisciplina(disciplinaSelecionada);
                turmaSelecionada.setProfessor(professorSelecionado);
                turmaSelecionada.setCurso(cursoSelecionado);
                turmaDAO.update(turmaSelecionada);
                AlertUtil.info("Sucesso", "Turma atualizada com sucesso!");
            }

            carregarTurmas();
            novo();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao salvar turma", "Ocorreu um erro ao salvar a turma:\n" + e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (turmaSelecionada == null) {
            AlertUtil.aviso("Nenhuma turma selecionada", "Selecione uma turma para excluir.");
            return;
        }

        boolean confirmar = AlertUtil.confirmacao("Confirmação", "Deseja realmente excluir a turma?");
        if (!confirmar) return;

        try {
            turmaDAO.delete(turmaSelecionada);
            AlertUtil.info("Sucesso", "Turma excluída com sucesso!");
            carregarTurmas();
            novo();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.erro("Erro ao excluir turma", "Ocorreu um erro ao excluir a turma:\n" + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        novo();
    }
}
