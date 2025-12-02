package com.universidade.crud.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    private static EntityManagerFactory emf;
    private static final String PU_NAME = "sistemaPU";

    private static EntityManagerFactory getFactory() {
        if (emf == null) {
            try {
                emf = Persistence.createEntityManagerFactory(PU_NAME);
            } catch (Exception e) {
                System.err.println("Erro ao inicializar JPA (ver persistence.xml e banco de dados):");
                e.printStackTrace();
                throw new IllegalStateException(
                        "Não foi possível inicializar o acesso ao banco de dados. " +
                                "Verifique URL, usuário, senha, driver JDBC e se o banco está rodando.",
                        e
                );
            }
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    // >>> AQUI O MÉTODO DE TESTE <<<
    public static void testarConexao() {
        EntityManager em = getEntityManager();
        try {
            em.getTransaction().begin();
            System.out.println("Conexão com o banco de dados estabelecida com sucesso!");
            em.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erro ao tentar se conectar com o banco de dados!");
        } finally {
            em.close();
        }
    }
}
