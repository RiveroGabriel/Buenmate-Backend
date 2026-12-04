package com.example.buenmate.Controller;

import com.example.buenmate.Service.ImageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImageControllerTest {

    @Mock
    private ImageService imageService;

    @Mock
    private MultipartFile imagen;

    @InjectMocks
    private ImageController imageController;

    @Test
    void subirImagen_respondeCreatedConLaUrlDeLaImagen() {
        when(imageService.guardarImagen(imagen)).thenReturn("/uploads/abc.png");

        ResponseEntity<Map<String, String>> respuesta = imageController.subirImagen(imagen);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(Map.of("url", "/uploads/abc.png"), respuesta.getBody());
    }
}
