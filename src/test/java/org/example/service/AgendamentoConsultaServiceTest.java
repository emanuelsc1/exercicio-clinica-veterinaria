package org.example.service;

import org.example.models.Consulta;
import org.example.models.Pet;
import org.example.models.Tutor;
import org.example.repositories.in_memorie.ConsultaRepositoryEmMemoria;
import org.example.repositories.in_memorie.PetRepositoryEmMemoria;
import org.example.repositories.in_memorie.TutorRepositoryEmMemoria;
import org.example.repositories.interfaces.*;
import org.example.services.AgendamentoConsultaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgendamentoConsultaServiceTest {


    @Mock
    private TutorRepositoryEmMemoria tutorRepository;
    @Mock
    private PetRepositoryEmMemoria petRepository;
    @Mock
    private ConsultaRepositoryEmMemoria consultaRepository;

    @Mock
    private AgendaVeterinarioService agendaVeterinarioService;
    @Mock
    private PagamentoConsultaService pagamentoConsultaService;

    @Mock
    private AgendamentoConsultaService agendamentoConsultaService;

    private LocalDateTime dataHora;

    @BeforeEach
    void setup(){
        tutorRepository = new TutorRepositoryEmMemoria();
        petRepository = new PetRepositoryEmMemoria();
        consultaRepository = new ConsultaRepositoryEmMemoria();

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
    void deveAgendarConsultaComSucesso(){

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(dataHora)).thenReturn(true);
        when(pagamentoConsultaService.aprovarPagamento(tutor, 150.0)).thenReturn(true);

        agendamentoConsultaService.agendar(
                tutor.getId(),
                pet.getId(),
                dataHora,
                150.0
        );

        assertEquals(1, consultaRepository.listarTodas().size());

        Consulta consulta = consultaRepository.listarTodas().iterator().next();

        assertNotNull(consulta.getId());
        assertEquals(tutor, consulta.getTutor());
        assertEquals(pet, consulta.getPet());
        assertEquals(dataHora, consulta.getDataHora());
        assertEquals(150.0, consulta.getValor());

        verify(agendaVeterinarioService).veterinarioDisponivel(dataHora);
        verify(pagamentoConsultaService).aprovarPagamento(tutor, 150.0);

    }

    @Test
    void naoDeveAgendarSeOVeterinarioEstiverIndisponivel(){

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(dataHora))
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
    }

    @Test
    void naoDeveAgendarSeOPagamentoForRecusado (){

        Tutor tutor = new Tutor(1L, "Tutor teste");
        Pet pet = new Pet(1L, "Cachorrinho", tutor.getId());

        tutorRepository.salvar(tutor);
        petRepository.salvar(pet);

        when(agendaVeterinarioService.veterinarioDisponivel(dataHora)).thenReturn(true);
        when(pagamentoConsultaService.aprovarPagamento(tutor, 150.0)).thenReturn(false);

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

        Pet pet = new Pet(10L, "Cachorrinho", 1L);

        petRepository.salvar(pet);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> agendamentoConsultaService.agendar(
                1L,
                pet.getId(),
                dataHora,
                150.0
        ));

        assertEquals("Tutor não encontrado", exception.getMessage());
        assertEquals(0, consultaRepository.listarTodas().size());

        verify(agendaVeterinarioService, never())
                .veterinarioDisponivel(any());

        verify(pagamentoConsultaService, never())
                .aprovarPagamento(any(), anyDouble());


    }
}
