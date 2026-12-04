package com.example.buenmate.Controller;

import com.example.buenmate.Model.DatosTransferencia;
import com.example.buenmate.Service.DatosTransferenciaService;
import com.example.buenmate.dto.DatosTransferenciaDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

        ResponseEntity<DatosTransferenciaDTO> respuesta = controller.obtenerDatosTransferencia();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(datos, respuesta.getBody());
    }

    @Test
    void guardarDatosTransferencia_devuelveLosDatosGuardados() {
        DatosTransferencia recibidos = new DatosTransferencia();
        DatosTransferenciaDTO guardados = new DatosTransferenciaDTO();
        guardados.setId(1L);
        when(datosTransferenciaService.guardar(recibidos)).thenReturn(guardados);

        ResponseEntity<DatosTransferenciaDTO> respuesta = controller.guardarDatosTransferencia(recibidos);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(guardados, respuesta.getBody());
    }
}
