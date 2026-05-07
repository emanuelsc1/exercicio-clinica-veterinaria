package org.example.repositories.in_memorie;

import org.example.models.Consulta;
import org.example.repositories.interfaces.ConsultaRepository;

import java.util.*;

public class ConsultaRepositoryEmMemoria implements ConsultaRepository {
    private Map<Long, Consulta> consultas =  new HashMap<>();
    private long sequence = 1L;


    @Override
    public Optional<Consulta> buscarPorId(Long id){

        return Optional.ofNullable(consultas.get(id));

    }

    @Override
    public void salvar(Consulta consulta) {

        if (consulta.getId() == null) {
            consulta.setId(sequence++);
        }
        consultas.put(consulta.getId(), consulta);


    }

    public Collection<Consulta> listarTodas() {
        return consultas.values();
    }
}
