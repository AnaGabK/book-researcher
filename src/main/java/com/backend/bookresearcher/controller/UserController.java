package com.backend.bookresearcher.controller;

import com.backend.bookresearcher.dto.common.PageResponse;
import com.backend.bookresearcher.dto.user.RegisterRequestDTO;
import com.backend.bookresearcher.dto.user.UserResponseDTO;
import com.backend.bookresearcher.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public PageResponse<UserResponseDTO> list(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return userService.list(search, pageable);
    }

    @GetMapping("/{id}")
    public UserResponseDTO findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    // TODO: restrict to ADMIN once authentication exists
    @PostMapping
    public ResponseEntity<UserResponseDTO> create(
            @Valid @RequestBody RegisterRequestDTO dto) {

        UserResponseDTO created = userService.create(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // TODO: restrict to ADMIN
    @PutMapping("/{id}")
    public UserResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody RegisterRequestDTO dto) {

        return userService.update(id, dto);
    }

    // TODO: restrict to ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
