package org.example.services;

import lombok.AllArgsConstructor;
import org.example.models.Consulta;
import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.interfaces.*;

import java.time.LocalDateTime;


@AllArgsConstructor
public class AgendamentoConsultaService {

    private final TutorRepository tutorRepository;
    private final PetRepository petRepository;
    private final AgendaVeterinarioService agendaVeterinarioService;
    private final PagamentoConsultaService pagamentoConsultaService;
    private final ConsultaRepository consultaRepository;

    public AgendamentoConsultaService(
            TutorRepository tutorRepository,
            PetRepository petRepository,
            ConsultaRepository consultaRepository,
            AgendaVeterinarioService agendaVeterinarioService,
            PagamentoConsultaService pagamentoConsultaService
    ) {

        this.tutorRepository = tutorRepository;
        this.petRepository = petRepository;
        this.consultaRepository = consultaRepository;
        this.agendaVeterinarioService = agendaVeterinarioService;
        this.pagamentoConsultaService = pagamentoConsultaService;

    }


    public void agendar(
            Long tutorId,
            Long petId,
            LocalDateTime dataHora,
            double valor) {

        Tutor tutor = tutorRepository.buscarPorId(tutorId)
                .orElseThrow(() -> new RuntimeException("Tutor não encontrado"));

        Pet pet = petRepository.buscarPorId(petId)
                .orElseThrow(() -> new RuntimeException("Pet não encontrado"));

        if (!pet.getTutorId().equals(tutor.getId())) {
            throw new RuntimeException("Pet não pertence ao tutor");
        }

        if (!agendaVeterinarioService.veterinarioDisponivel(dataHora)) {
            throw new RuntimeException("Veterinário indisponível");
        }

        if (!pagamentoConsultaService.aprovarPagamento(tutor, valor)) {
            throw new RuntimeException("Pagamento recusado");
        }

        Consulta consulta = new Consulta(null, tutor, pet, dataHora, valor);
        consultaRepository.salvar(consulta);
    }
}

