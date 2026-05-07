package org.example.repositories.h2;

import org.example.models.Consulta;
import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.db_connection.ConexaoH2;
import org.example.repositories.interfaces.ConsultaRepository;
import org.example.repositories.interfaces.PetRepository;
import org.example.repositories.interfaces.TutorRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class ConsultaRepositoryH2 implements ConsultaRepository {

    private final TutorRepository tutorRepository;
    private final PetRepository petRepository;

    public ConsultaRepositoryH2(
            TutorRepository tutorRepository,
            PetRepository petRepository
    ) {
        this.tutorRepository = tutorRepository;
        this.petRepository = petRepository;
    }



    @Override
    public Optional<Consulta> buscarPorId(Long id) {

        String sql =
                "SELECT id, tutor_id, pet_id, data_hora, valor " +
                        "FROM consulta WHERE id = ? ";
        try(Connection connection = ConexaoH2.conectar()){
            PreparedStatement statement =  connection.prepareStatement(sql);
            statement.setLong(1, id);
            ResultSet rs = statement.executeQuery();

            if (!rs.next()) {
                return Optional.empty();
            }

            Long tutorId = rs.getLong("tutor_id");
            Long petId = rs.getLong("pet_id");

            Tutor tutor = tutorRepository.buscarPorId(tutorId)
                    .orElseThrow(() -> new RuntimeException("Tutor não encontrado"));

            Pet pet = petRepository.buscarPorId(petId)
                    .orElseThrow(() -> new RuntimeException("Pet não encontrado"));

            Consulta consulta = new Consulta(
                    rs.getLong("id"),
                    tutor,
                    pet,
                    rs.getObject("data_hora", java.time.LocalDateTime.class),
                    rs.getDouble("valor")
            );

            return Optional.of(consulta);

        }catch (Exception e){
            throw new RuntimeException("Erro ao buscar consulta", e);
        }

    }

    @Override
    public void salvar(Consulta consulta) {

        String sql =
            "INSERT INTO consulta (tutor_id, pet_id, data_hora, valor)" +
            "VALUES (?, ?, ?, ?)";

        try (Connection connection = ConexaoH2.conectar();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, consulta.getTutor().getId());
            statement.setLong(2, consulta.getPet().getId());
            statement.setObject(3, consulta.getDataHora());
            statement.setDouble(4, consulta.getValor());

            statement.executeUpdate();


            try (var rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    consulta.setId(rs.getLong(1));
                }
            }


        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar consulta", e);
        }


    }

    @Override
    public Collection<Consulta> listarTodas() {

        String sql = "SELECT id FROM consulta";

        List<Consulta> consultas = new ArrayList<>();

        try (Connection connection = ConexaoH2.conectar();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Long id = rs.getLong("id");

                buscarPorId(id).ifPresent(consultas::add);
            }

            return consultas;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar consultas", e);
        }

    }

}
