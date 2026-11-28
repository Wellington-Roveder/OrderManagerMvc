package com.ordermanagermvc.model.DTOS;

import com.ordermanagermvc.business.frete.TiposFrete;

public record TransportadoraResponseDTO(
        String uuId,
        String nome,
        String cnpj,
        TiposFrete tipoFrete
) {
}
