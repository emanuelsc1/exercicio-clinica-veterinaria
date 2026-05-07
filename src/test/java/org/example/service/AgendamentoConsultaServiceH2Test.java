package org.example.service;

import org.example.models.Consulta;
import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.db_connection.BancoTesteHelper;
import org.example.repositories.h2.ConsultaRepositoryH2;
import org.example.repositories.h2.PetRepositoryH2;
import org.example.repositories.h2.TutorRepositoryH2;
import org.example.repositories.interfaces.*;
import org.example.services.AgendamentoConsultaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AgendamentoConsultaServiceH2Test {


    private TutorRepository tutorRepository;
    private PetRepository petRepository;
    private ConsultaRepository consultaRepository;

    private AgendaVeterinarioService agendaVeterinarioService;
    private PagamentoConsultaService pagamentoConsultaService;

    private AgendamentoConsultaService agendamentoConsultaService;

    private LocalDateTime dataHora;

    @BeforeEach
    void setup() {
        BancoTesteHelper.criarTabelas();
        BancoTesteHelper.limparTabelas();

        tutorRepository = new TutorRepositoryH2();
        petRepository = new PetRepositoryH2(tutorRepository);
        consultaRepository = new ConsultaRepositoryH2(tutorRepository, petRepository);

        agendaVeterinarioService = mock(AgendaVeterinarioService.class);
        pagamentoConsultaService = mock(PagamentoConsultaService.class);

        agendamentoConsultaService = new AgendamentoConsultaService(
                tutorRepository,
                petRepository,
                consultaRepository,
                agendaVeterinarioService,
                pagamentoConsultaService
        );

        dataHora = LocalDateTime.now();
    }

    @Test
    void deveAgendarConsultaComSucesso() {

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(any())).thenReturn(true);
        when(pagamentoConsultaService.aprovarPagamento(any(), anyDouble())).thenReturn(true);

        agendamentoConsultaService.agendar(
                tutor.getId(),
                pet.getId(),
                dataHora,
                150.0
        );

        assertEquals(1, consultaRepository.listarTodas().size());

        Consulta consulta = consultaRepository.listarTodas().iterator().next();

        assertNotNull(consulta.getId());
        assertEquals("Tutor teste", consulta.getTutor().getNome());
        assertEquals("Cachorrinho", consulta.getPet().getNome());
        assertEquals(150.0, consulta.getValor());

        verify(agendaVeterinarioService).veterinarioDisponivel(dataHora);
        verify(pagamentoConsultaService).aprovarPagamento(any(Tutor.class), eq(150.0));
    }

    @Test
    void naoDeveAgendarSeOVeterinarioEstiverIndisponivel(){

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(any()))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> agendamentoConsultaService.agendar(
                        tutor.getId(),
                        pet.getId(),
                        dataHora,
                        150.0
                )
        );

        assertEquals("Veterinário indisponível", exception.getMessage());
        assertEquals(0, consultaRepository.listarTodas().size());
        verify(pagamentoConsultaService, never()) .aprovarPagamento(any(), anyDouble());
    }

    @Test
    void naoDeveAgendarSeOPagamentoForRecusado (){

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(any()))
                .thenReturn(true);
        when(pagamentoConsultaService.aprovarPagamento(
                any(Tutor.class),
                eq(150.0)
        )).thenReturn(false);


        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> agendamentoConsultaService.agendar(
                        tutor.getId(),
                        pet.getId(),
                        dataHora,
                        150.0
                )
        );

        assertEquals("Pagamento recusado", exception.getMessage());
        assertEquals(0, consultaRepository.listarTodas().size());

        verify(agendaVeterinarioService).veterinarioDisponivel(dataHora);
        verify(pagamentoConsultaService).aprovarPagamento(any(Tutor.class), eq(150.0));


    }

    @Test
    void naoDeveAgendarPetDeOutroTutor (){

        Tutor tutorA = new Tutor(1L, "Tutor teste A");
        Tutor tutorB = new Tutor(2L, "Tutor teste B");
        Pet pet = new Pet(1L, "Cachorrinho", tutorA.getId());

        tutorRepository.salvar(tutorA);
        tutorRepository.salvar(tutorB);
        petRepository.salvar(pet);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> agendamentoConsultaService.agendar(
                        tutorB.getId(),
                        pet.getId(),
                        dataHora,
                        100.0
                ));

        assertEquals("Pet não pertence ao tutor", exception.getMessage());
        assertEquals(0, consultaRepository.listarTodas().size());
    }

    @Test
    void naoDeveAgendarTutorInexistente(){

        Pet pet = new Pet(null, "Cachorrinho", 1L);

//        petRepository.salvar(pet);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> agendamentoConsultaService.agendar(
                        1L,
                        pet.getId(),
                        dataHora,
                        150.0
                ));
        System.out.println("pet.getID: "+pet.getId());
        assertEquals("Tutor não encontrado", exception.getMessage());
        assertEquals(0, consultaRepository.listarTodas().size());

        verify(agendaVeterinarioService, never())
                .veterinarioDisponivel(any());

        verify(pagamentoConsultaService, never())
                .aprovarPagamento(any(), anyDouble());

    }
}
