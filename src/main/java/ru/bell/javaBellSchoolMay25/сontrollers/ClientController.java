package ru.bell.javaBellSchoolMay25.сontrollers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.services.ClientService;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

//    @GetMapping
//    public ResponseEntity<List<Client>> findAllClients() {
//        return ResponseEntity.ok(clientRepository.findAll());
//    }

    @GetMapping
    public ResponseEntity<List<ClientResponseDto>> findAll() {
        return ResponseEntity.ok(clientService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClientResponseDto>> searchByAttribute(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        try {
//            System.out.println(value);
//            System.out.println(isUrlEncoded(value));
//            System.out.println(URLDecoder.decode(value, StandardCharsets.UTF_8));
            if (isUrlEncoded(value)) value = URLDecoder.decode(value, StandardCharsets.UTF_8);
            List<ClientResponseDto> clients = clientService.search(attribute, value);
            return ResponseEntity.ok(clients);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }


    }
//
    @PostMapping
    public ResponseEntity<ClientResponseDto> create(@RequestBody @Valid ClientCreateDto clientCreateDto) {
        ClientResponseDto savedClient = clientService.save(clientCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedClient);
    }


    public static boolean isUrlEncoded(String value) {
        return value != null && value.matches("(?i).*%[0-9A-F]{2}.*");
    }

}
