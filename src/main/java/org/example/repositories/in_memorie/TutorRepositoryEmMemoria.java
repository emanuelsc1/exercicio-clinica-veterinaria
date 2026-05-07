package org.example.repositories.in_memorie;

import org.example.models.Tutor;
import org.example.repositories.interfaces.TutorRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TutorRepositoryEmMemoria implements TutorRepository {
    private Map<Long, Tutor> tutores =  new HashMap<>();
    private long sequence = 1L;


    @Override
    public Optional<Tutor> buscarPorId(Long id){
        return Optional.ofNullable(tutores.get(id));
    }

    @Override
    public void salvar(Tutor tutor) {

        if (tutor.getId() == null) {
            tutor.setId(sequence++);
        }
        tutores.put(tutor.getId(), tutor);

    }

}
