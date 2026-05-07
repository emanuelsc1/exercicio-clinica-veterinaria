package org.example.repositories.h2;

import org.example.models.Tutor;
import org.example.repositories.db_connection.ConexaoH2;
import org.example.repositories.interfaces.TutorRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class TutorRepositoryH2 implements TutorRepository {
    @Override
    public Optional<Tutor> buscarPorId(Long id) {

        String sql = "SELECT id, nome FROM tutor WHERE id = ? ";
        try(Connection connection = ConexaoH2.conectar()){
            PreparedStatement statement =  connection.prepareStatement(sql);

            statement.setLong(1, id);

            ResultSet resultSet = statement.executeQuery();

            if(resultSet.next()){
                Tutor tutor = new Tutor(
                        resultSet.getLong("id"),
                        resultSet.getString("nome")
                );
                return Optional.of(tutor);
            }
            return Optional.empty();

        }catch (Exception e){
            throw new RuntimeException("Erro ao buscar tutor", e);
        }

    }

    @Override
    public void salvar(Tutor tutor) {
        String sql = "INSERT INTO tutor (id, nome) VALUES (?, ?)";

        try(Connection connection = ConexaoH2.conectar();
            PreparedStatement statement =  connection.prepareStatement(sql)) {

            statement.setLong(1, tutor.getId());
            statement.setString(2, tutor.getNome());

            statement.executeUpdate();
        }catch (Exception e){
            throw new RuntimeException("Erro ao salvar tutor", e);
        }

    }

}