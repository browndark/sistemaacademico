package com.universidade.crud;
import com.universidade.crud.utils.JPAUtil;

public class TesteConexaoBD {

    public static void main(String[] args) {
        System.out.println("=== TESTANDO CONEXÃO COM O BANCO ===");
        JPAUtil.testarConexao();
        System.out.println("=== FIM DO TESTE ===");
    }
}
