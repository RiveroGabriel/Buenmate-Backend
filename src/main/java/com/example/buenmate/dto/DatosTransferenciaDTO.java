package com.example.buenmate.dto;

import com.example.buenmate.Model.DatosTransferencia;
import lombok.Data;

@Data
public class DatosTransferenciaDTO {

    private Long id;
    private String cbu;
    private String alias;
    private String numeroWhatsapp;
    private String titular;


    public static DatosTransferenciaDTO from(DatosTransferencia datosTransferencia){
        DatosTransferenciaDTO dto = new DatosTransferenciaDTO();
        dto.setId(datosTransferencia.getId());
        dto.setCbu(datosTransferencia.getCbu());
        dto.setAlias(datosTransferencia.getAlias());
        dto.setNumeroWhatsapp(datosTransferencia.getNumeroWhatsapp());
        dto.setTitular(datosTransferencia.getTitular());
        return dto;
    }
}
