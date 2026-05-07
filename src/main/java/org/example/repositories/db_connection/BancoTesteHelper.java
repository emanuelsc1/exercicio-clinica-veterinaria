package org.example.repositories.db_connection;

import java.sql.Connection;
import java.sql.Statement;

public class BancoTesteHelper {
    public static void criarTabelas(){

        try (Connection connection = ConexaoH2.conectar()) {

            Statement statement = connection.createStatement();

            String sqlTutor = """
                    CREATE TABLE IF NOT EXISTS tutor (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(255) NOT NULL
                    )
            """;
            String sqlPet = """
                    CREATE TABLE IF NOT EXISTS pet (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        nome VARCHAR(255) NOT NULL,
                        tutor_id BIGINT NOT NULL,
                        FOREIGN KEY (tutor_id) REFERENCES tutor(id)
                    )
            """;
            String sqlConsulta = """
                    CREATE TABLE IF NOT EXISTS consulta (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        tutor_id BIGINT NOT NULL,
                        pet_id BIGINT NOT NULL,
                        data_hora TIMESTAMP NOT NULL,
                        valor DOUBLE NOT NULL,
                        FOREIGN KEY (tutor_id) REFERENCES tutor(id),
                        FOREIGN KEY (pet_id) REFERENCES pet(id)
                    )
            """;

            statement.execute(sqlTutor);
            statement.execute(sqlPet);
            statement.execute(sqlConsulta);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar tabelas", e);
        }
    }

    public static void limparTabelas() {
        try (Connection connection = ConexaoH2.conectar();
             Statement statement = connection.createStatement()) {

            statement.execute("DELETE FROM tutor");
            statement.execute("DELETE FROM pet");
            statement.execute("DELETE FROM consulta");

        } catch (Exception e) {
            throw new RuntimeException("Erro ao limpar tabelas", e);
        }

    }

}
