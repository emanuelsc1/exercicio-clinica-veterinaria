package org.example.repositories.h2;

import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.db_connection.ConexaoH2;
import org.example.repositories.interfaces.PetRepository;
import org.example.repositories.interfaces.TutorRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class PetRepositoryH2 implements PetRepository {

    private final TutorRepository tutorRepository;

    public PetRepositoryH2(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    @Override
    public Optional<Pet> buscarPorId(Long id) {

        String sql = "SELECT id, nome, tutor_id FROM pet WHERE id = ? ";
        try(Connection connection = ConexaoH2.conectar()){
            PreparedStatement statement =  connection.prepareStatement(sql);
            statement.setLong(1, id);
            ResultSet rs = statement.executeQuery();

            if (!rs.next()) {
                return Optional.empty();
            }

            Long tutorId = rs.getLong("tutor_id");

            Tutor tutor = tutorRepository.buscarPorId(tutorId)
                    .orElseThrow(() -> new RuntimeException("Tutor não encontrado"));


            Pet pet = new Pet(
                    rs.getLong("id"),
                    rs.getString("nome"),
                    tutor.getId()
            );
            return Optional.of(pet);


        }catch (Exception e){
            throw new RuntimeException("Erro ao buscar pet", e);
        }

    }

    @Override
    public void salvar(Pet pet) {
        String sql = "INSERT INTO pet (nome, tutor_id) VALUES (? ,?)";

        try(Connection connection = ConexaoH2.conectar();
            PreparedStatement statement =  connection.prepareStatement(sql)) {

            statement.setString(1, pet.getNome());
            statement.setLong(2, pet.getTutorId());

            statement.executeUpdate();
            try (var rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    pet.setId(rs.getLong(1));
                }
            }
        }catch (Exception e){
            throw new RuntimeException("Erro ao salvar pet", e);
        }

    }

}
