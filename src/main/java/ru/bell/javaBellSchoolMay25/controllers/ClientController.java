package ru.bell.javaBellSchoolMay25.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;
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
    public ResponseEntity<List<ClientResponseDto>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClientResponseDto>> searchCars(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        try {
            if (isUrlEncoded(value)) value = URLDecoder.decode(value, StandardCharsets.UTF_8);
            if (!clientService.isAttributeValid(attribute) || !clientService.isValueValid(attribute, value)) return ResponseEntity.badRequest().build();
            return ResponseEntity.ok(clientService.searchClients(attribute, value));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> addClient(@RequestBody ClientRequestDto clientRequestDto) {
        ValidationResult validationResult = clientService.validateClient(clientRequestDto);
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest().body(validationResult.getErrors());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.createClient(clientRequestDto));
    }

    public static boolean isUrlEncoded(String value) {
        return value != null && value.matches("(?i).*%[0-9A-F]{2}.*");
    }
}