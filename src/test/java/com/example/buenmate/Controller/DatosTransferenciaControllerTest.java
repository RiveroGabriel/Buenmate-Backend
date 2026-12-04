package com.example.buenmate.Controller;

import com.example.buenmate.Model.DatosTransferencia;
import com.example.buenmate.Service.DatosTransferenciaService;
import com.example.buenmate.dto.DatosTransferenciaDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatosTransferenciaControllerTest {

    @Mock
    private DatosTransferenciaService datosTransferenciaService;

    @InjectMocks
    private DatosTransferenciaController controller;

    @Test
    void obtenerDatosTransferencia_devuelveLosDatosDelServicio() {
        DatosTransferenciaDTO datos = new DatosTransferenciaDTO();
        when(datosTransferenciaService.obtenerDatosTransferencia()).thenReturn(datos);

        assertSame(datos, controller.obtenerDatosTransferencia());
    }

    @Test
    void guardarDatosTransferencia_devuelveLosDatosGuardados() {
        DatosTransferencia recibidos = new DatosTransferencia();
        DatosTransferenciaDTO guardados = new DatosTransferenciaDTO();
        guardados.setId(1L);
        when(datosTransferenciaService.guardar(recibidos)).thenReturn(guardados);

        assertSame(guardados, controller.guardarDatosTransferencia(recibidos));
    }
}
