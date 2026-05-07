package org.example.repositories.interfaces;

import java.time.LocalDateTime;

public interface AgendaVeterinarioService {
    boolean veterinarioDisponivel(LocalDateTime dataHora);
}
