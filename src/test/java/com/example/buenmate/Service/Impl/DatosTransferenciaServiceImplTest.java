package com.example.buenmate.Service.Impl;

import com.example.buenmate.Model.DatosTransferencia;
import com.example.buenmate.Repository.DatosTransferenciaRepository;
import com.example.buenmate.dto.DatosTransferenciaDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatosTransferenciaServiceImplTest {

    @Mock
    private DatosTransferenciaRepository datosTransferenciaRepository;

    @InjectMocks
    private DatosTransferenciaServiceImpl datosTransferenciaService;

    private DatosTransferencia datos(Long id, String alias) {
        DatosTransferencia d = new DatosTransferencia();
        d.setId(id);
        d.setAlias(alias);
        d.setCbu("0000003100010000000001");
        d.setNumeroWhatsapp("+5491100000000");
        d.setTitular("BuenMate SRL");
        return d;
    }

    @Test
    void guardar_siYaHayUnRegistroReutilizaSuIdParaPisarlo() {
        DatosTransferencia existente = datos(1L, "viejo.alias");
        DatosTransferencia nuevos = datos(null, "nuevo.alias");
        when(datosTransferenciaRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(existente));
        when(datosTransferenciaRepository.save(nuevos)).thenReturn(nuevos);

        DatosTransferenciaDTO resultado = datosTransferenciaService.guardar(nuevos);

        assertEquals(1L, resultado.getId());
        assertEquals("nuevo.alias", resultado.getAlias());
        verify(datosTransferenciaRepository).save(nuevos);
    }

    @Test
    void guardar_siNoHayRegistroPrevioGuardaSinTocarElId() {
        DatosTransferencia nuevos = datos(null, "nuevo.alias");
        when(datosTransferenciaRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());
        when(datosTransferenciaRepository.save(nuevos)).thenReturn(nuevos);

        DatosTransferenciaDTO resultado = datosTransferenciaService.guardar(nuevos);

        assertNull(resultado.getId());
        verify(datosTransferenciaRepository).save(nuevos);
    }

    @Test
    void obtenerDatosTransferencia_devuelveElRegistroSiExiste() {
        DatosTransferencia existente = datos(1L, "buenmate.mp");
        when(datosTransferenciaRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.of(existente));

        DatosTransferenciaDTO resultado = datosTransferenciaService.obtenerDatosTransferencia();

        assertEquals(existente.getId(), resultado.getId());
        assertEquals(existente.getCbu(), resultado.getCbu());
        assertEquals(existente.getAlias(), resultado.getAlias());
        assertEquals(existente.getNumeroWhatsapp(), resultado.getNumeroWhatsapp());
        assertEquals(existente.getTitular(), resultado.getTitular());
    }

    @Test
    void obtenerDatosTransferencia_devuelveNullSiNoHayNada() {
        when(datosTransferenciaRepository.findFirstByOrderByIdAsc()).thenReturn(Optional.empty());

        assertNull(datosTransferenciaService.obtenerDatosTransferencia());
    }
}
