package org.ecommerce.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class InicializadorBancoDados {
    private InicializadorBancoDados() {
    }

    public static void executar() throws IOException, SQLException {
        InputStream recurso = InicializadorBancoDados.class.getClassLoader()
                .getResourceAsStream("inicializar.sql");

        if (recurso == null) {
            throw new IOException("O recurso inicializar.sql não foi encontrado no classpath.");
        }

        String sql;
        try (InputStream entrada = recurso;
             BufferedReader leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            sql = leitor.lines().collect(Collectors.joining("\n"));
        }

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             Statement instrucao = conexao.createStatement()) {
            for (String comando : splitSql(sql)) {
                String comandoLimpo = comando.trim();
                if (!comandoLimpo.isEmpty()) {
                    instrucao.execute(comandoLimpo);
                }
            }
        }
    }

    private static List<String> splitSql(String sql) {
        List<String> comandos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean dentroDollar = false;

        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);

            if (!dentroDollar && sql.startsWith("$$", i)) {
                dentroDollar = true;
                atual.append("$$");
                i++;
            } else if (dentroDollar && sql.startsWith("$$", i)) {
                dentroDollar = false;
                atual.append("$$");
                i++;
            } else if (!dentroDollar && c == ';') {
                comandos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }

        if (!atual.toString().trim().isEmpty()) comandos.add(atual.toString());
        return comandos;
    }
}
