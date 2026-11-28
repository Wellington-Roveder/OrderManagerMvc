package com.ordermanagermvc.model.DTOS;

import com.ordermanagermvc.business.frete.TiposFrete;

public record TransportadoraRequestDTO(
        String nome,
        String cnpj,
        TiposFrete tipoFrete
) {
}

