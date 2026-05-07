package org.example.repositories.interfaces;

import org.example.models.Tutor;

public interface PagamentoConsultaService {
    boolean aprovarPagamento(Tutor tutor, double valor);
}
