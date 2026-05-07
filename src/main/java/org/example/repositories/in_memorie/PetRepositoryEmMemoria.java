package org.example.repositories.in_memorie;

import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.interfaces.PetRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class PetRepositoryEmMemoria implements PetRepository {

    private Map<Long, Pet> pets =  new HashMap<>();
    private long sequence = 1L;


    @Override
    public Optional<Pet> buscarPorId(Long id){
        return Optional.ofNullable(pets.get(id));
    }

    @Override
    public void salvar(Pet pet) {
        if (pet.getId() == null) {
            pet.setId(sequence++);
        }
        pets.put(pet.getId(), pet);

    }

}
