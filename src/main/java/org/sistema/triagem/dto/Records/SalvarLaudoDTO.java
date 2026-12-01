package org.sistema.triagem.dto.Records;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SalvarLaudoDTO(
        @NotNull(message = "O texto do laudo é obrigatório.")
                              @Size(max = 10000, message = "O laudo pode ter no máximo 10000 caracteres.")
                              String texto,
                             boolean finalizar
) { }
