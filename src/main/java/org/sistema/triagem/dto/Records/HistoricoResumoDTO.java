package org.sistema.triagem.dto.Records;

public record HistoricoResumoDTO(
        long totalAtendimentos,
        long pacientesAtendidos,
        long atendimentosNoMes
) {}