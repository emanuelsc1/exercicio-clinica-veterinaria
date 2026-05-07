package org.example.models;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Consulta {
    private Long id;
    private Tutor tutor;
    private Pet pet;
    private LocalDateTime dataHora;
    private double valor;
}