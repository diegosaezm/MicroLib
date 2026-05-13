package com.microlib.controller;

import com.microlib.client.LibroClient;
import com.microlib.client.UsuarioClient;
import com.microlib.dto.LibroDTO;
import com.microlib.dto.UsuarioDTO;
import com.microlib.dto.PrestamoRequestDTO;
import com.microlib.model.Prestamo;
import com.microlib.repository.PrestamoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoRepository prestamoRepository;
    private final LibroClient libroClient;
    private final UsuarioClient usuarioClient;

    public PrestamoController(PrestamoRepository prestamoRepository,
                              LibroClient libroClient,
                              UsuarioClient usuarioClient) {
        this.prestamoRepository = prestamoRepository;
        this.libroClient = libroClient;
        this.usuarioClient = usuarioClient;
    }

    @GetMapping
    public List<Prestamo> listarPrestamos() {
        return prestamoRepository.findAll();
    }

    @GetMapping("/{id}")
    public Prestamo buscarPorId(@PathVariable Long id) {
        return prestamoRepository.findById(id).orElse(null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo crearPrestamo(@RequestBody PrestamoRequestDTO request) {

        UsuarioDTO usuario = usuarioClient.obtenerUsuario(request.getUsuarioId());
        LibroDTO libro = libroClient.obtenerLibro(request.getLibroId());

        if (usuario == null || libro == null) {
            return null;
        }

        if (Boolean.FALSE.equals(libro.getDisponible())) {
            return null;
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setUsuarioId(usuario.getId());
        prestamo.setLibroId(libro.getId());
        prestamo.setFechaPrestamo(request.getFechaPrestamo());
        prestamo.setEstado("ACTIVO");

        libro.setDisponible(false);
        libroClient.actualizarEstado(libro.getId(), libro);

        return prestamoRepository.save(prestamo);
    }


    @PutMapping("/{id}/devolver")
    public Prestamo devolverPrestamo(@PathVariable Long id) {

        Prestamo prestamo = prestamoRepository.findById(id).orElse(null);

        if (prestamo == null) {
            return null;
        }

        prestamo.setEstado("DEVUELTO");
        prestamo.setFechaDevolucionReal(java.time.LocalDate.now());

        LibroDTO libro = libroClient.obtenerLibro(prestamo.getLibroId());
        libro.setDisponible(true);
        libroClient.actualizarEstado(libro.getId(), libro);

        return prestamoRepository.save(prestamo);
    }
}