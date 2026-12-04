package com.example.buenmate.Service.Impl;

import com.example.buenmate.exception.ErrorAlmacenamientoException;
import com.example.buenmate.exception.SolicitudInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImageServiceImplTest {

    // JUnit crea una carpeta temporal por test y la borra al terminar:
    // así los tests nunca escriben en la carpeta "uploads" real del proyecto.
    @TempDir
    Path carpetaTemporal;

    @Mock
    private MultipartFile archivo;

    private ImageServiceImpl imageService;

    @BeforeEach
    void setUp() {
        imageService = new ImageServiceImpl();
        // "rootLocation" es un campo privado fijo ("uploads"); lo redirigimos a la carpeta temporal.
        ReflectionTestUtils.setField(imageService, "rootLocation", carpetaTemporal);
    }

    @ParameterizedTest
    @CsvSource({
            "foto.jpg,  image/jpeg, .jpg",
            "foto.jpeg, image/jpeg, .jpeg",
            "FOTO.PNG,  image/png,  .png",
            "mi.foto.webp, image/webp, .webp"
    })
    void guardarImagen_aceptaLasExtensionesPermitidasYGuardaElArchivo(String nombre, String contentType, String extension) throws IOException {
        byte[] contenido = "contenido-de-la-imagen".getBytes(StandardCharsets.UTF_8);
        when(archivo.isEmpty()).thenReturn(false);
        when(archivo.getContentType()).thenReturn(contentType);
        when(archivo.getOriginalFilename()).thenReturn(nombre);
        when(archivo.getInputStream()).thenReturn(new ByteArrayInputStream(contenido));

        String url = imageService.guardarImagen(archivo);

        assertTrue(url.startsWith("/uploads/"), url);
        assertTrue(url.endsWith(extension), url);
        Path guardado = carpetaTemporal.resolve(url.substring("/uploads/".length()));
        assertTrue(Files.exists(guardado));
        assertEquals("contenido-de-la-imagen", Files.readString(guardado));
    }

    @Test
    void guardarImagen_aceptaContentTypeNuloSiLaExtensionEsValida() throws IOException {
        when(archivo.isEmpty()).thenReturn(false);
        when(archivo.getContentType()).thenReturn(null);
        when(archivo.getOriginalFilename()).thenReturn("foto.png");
        when(archivo.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[]{1, 2, 3}));

        String url = imageService.guardarImagen(archivo);

        assertTrue(url.endsWith(".png"));
    }

    @Test
    void guardarImagen_rechazaArchivoVacio() {
        when(archivo.isEmpty()).thenReturn(true);

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> imageService.guardarImagen(archivo));

        assertEquals("El archivo está vacío", ex.getMessage());
    }

    @Test
    void guardarImagen_rechazaLoQueNoEsImagen() {
        when(archivo.isEmpty()).thenReturn(false);
        when(archivo.getContentType()).thenReturn("application/pdf");
        when(archivo.getOriginalFilename()).thenReturn("factura.jpg");

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> imageService.guardarImagen(archivo));

        assertEquals("El archivo debe ser una imagen", ex.getMessage());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "animacion.gif",   // extensión no permitida
            "sin_extension",   // nombre sin punto
            "NULL"             // nombre original nulo
    }, nullValues = "NULL")
    void guardarImagen_rechazaExtensionesNoPermitidas(String nombre) {
        when(archivo.isEmpty()).thenReturn(false);
        when(archivo.getContentType()).thenReturn("image/gif");
        when(archivo.getOriginalFilename()).thenReturn(nombre);

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> imageService.guardarImagen(archivo));

        assertEquals("Solo se permiten imágenes .jpg, .jpeg, .png o .webp", ex.getMessage());
    }

    @Test
    void guardarImagen_envuelveElErrorDeEntradaSalida() throws IOException {
        when(archivo.isEmpty()).thenReturn(false);
        when(archivo.getContentType()).thenReturn("image/png");
        when(archivo.getOriginalFilename()).thenReturn("foto.png");
        when(archivo.getInputStream()).thenThrow(new IOException("disco lleno"));

        ErrorAlmacenamientoException ex = assertThrows(
                ErrorAlmacenamientoException.class,
                () -> imageService.guardarImagen(archivo));

        assertEquals("Error al guardar la imagen", ex.getMessage());
        assertInstanceOf(IOException.class, ex.getCause());
    }

    @Test
    void constructor_fallaSiNoSePuedeCrearLaCarpetaDeImagenes() {
        // mockStatic: reemplaza los métodos estáticos de Files sólo dentro de este bloque
        try (MockedStatic<Files> files = mockStatic(Files.class)) {
            files.when(() -> Files.createDirectories(any(Path.class)))
                    .thenThrow(new IOException("sin permisos"));

            ErrorAlmacenamientoException ex = assertThrows(
                    ErrorAlmacenamientoException.class,
                    ImageServiceImpl::new);

            assertEquals("No se pudo crear la carpeta de imágenes", ex.getMessage());
            assertInstanceOf(IOException.class, ex.getCause());
        }
    }
}
