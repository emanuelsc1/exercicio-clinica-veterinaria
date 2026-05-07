package org.example.repositories.interfaces;

import org.example.models.Consulta;

import java.util.Collection;
import java.util.Optional;

public interface ConsultaRepository {

    Optional<Consulta> buscarPorId(Long id);

    void salvar(Consulta consulta);

    Collection<Consulta> listarTodas();
}
