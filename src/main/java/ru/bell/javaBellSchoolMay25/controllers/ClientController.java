package ru.bell.javaBellSchoolMay25.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.SaveResponseDto;
import ru.bell.javaBellSchoolMay25.services.ClientService;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ClientResponseDto>> findAll() {
        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ClientResponseDto>> searchByAttribute(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        try {
            if (isUrlEncoded(value)) value = URLDecoder.decode(value, StandardCharsets.UTF_8);
            List<ClientResponseDto> clients = clientService.search(attribute, value);
            return ResponseEntity.ok(clients);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaveResponseDto> create(@RequestBody @Valid ClientCreateDto clientCreateDto) {
        clientService.save(clientCreateDto);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new SaveResponseDto("New client is accepted for processing"));
    }

    public static boolean isUrlEncoded(String value) {
        return value != null && value.matches("(?i).*%[0-9A-F]{2}.*");
    }
}
