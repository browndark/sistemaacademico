package com.universidade.crud.dao;
import com.universidade.crud.model.Professor;

public class ProfessorDAO extends GenericDAO<Professor> {
    public ProfessorDAO() {
        super(Professor.class);
    }
}

