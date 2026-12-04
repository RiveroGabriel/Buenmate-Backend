package com.example.buenmate.Service;

import com.example.buenmate.Model.DatosTransferencia;
import com.example.buenmate.dto.DatosTransferenciaDTO;

public interface DatosTransferenciaService {

    DatosTransferenciaDTO guardar(DatosTransferencia datosTransferencia);

    DatosTransferenciaDTO obtenerDatosTransferencia( );
}
