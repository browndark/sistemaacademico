package com.universidade.crud.dao;

import com.universidade.crud.model.Turma;
import com.universidade.crud.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class TurmaDAO extends GenericDAO<Turma> {

    public TurmaDAO() {
        super(Turma.class);
    }

    // Método para buscar todas as turmas com as associações (Curso, Disciplina, Professor) carregadas
    public List<Turma> findAllWithAssociations() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // A consulta com JOIN FETCH para garantir que as associações (Curso, Disciplina, Professor) sejam carregadas
            String jpql = "SELECT t FROM Turma t " +
                    "JOIN FETCH t.curso " +
                    "JOIN FETCH t.disciplina " +
                    "JOIN FETCH t.professor";
            TypedQuery<Turma> query = em.createQuery(jpql, Turma.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
