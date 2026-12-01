package com.backend.bookresearcher.service;

import com.backend.bookresearcher.dto.common.PageResponse;
import com.backend.bookresearcher.dto.user.RegisterRequestDTO;
import com.backend.bookresearcher.dto.user.UserResponseDTO;
import com.backend.bookresearcher.entity.User;
import com.backend.bookresearcher.exception.BusinessException;
import com.backend.bookresearcher.exception.ConflictException;
import com.backend.bookresearcher.exception.ResourceNotFoundException;
import com.backend.bookresearcher.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "role", "createdAt");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PageResponse<UserResponseDTO> list(String search, Pageable pageable) {
        validateSort(pageable);

        Page<User> page = (search == null || search.isBlank())
                ? userRepository.findAll(pageable)
                : userRepository.search(search.trim(), pageable);

        return PageResponse.from(page, UserResponseDTO::new);
    }

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new BusinessException(
                        "Campo de ordenação inválido: " + order.getProperty()
                );
            }
        }
    }

    public UserResponseDTO findById(Long id) {
        return new UserResponseDTO(getOrThrow(id));
    }

    @Transactional
    public UserResponseDTO create(RegisterRequestDTO dto) {

        String email = normalize(dto.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Já existe um usuário com este e-mail.");
        }

        User user = new User();

        applyFields(user, dto);
        user.setEmail(email);

        return new UserResponseDTO(userRepository.save(user));
    }

    @Transactional
    public UserResponseDTO update(Long id, RegisterRequestDTO dto) {

        User user = getOrThrow(id);

        String email = normalize(dto.getEmail());

        boolean emailChanged = !email.equals(user.getEmail());

        if (emailChanged && userRepository.existsByEmail(email)) {
            throw new ConflictException("Já existe um usuário com este e-mail.");
        }

        applyFields(user, dto);
        user.setEmail(email);

        return new UserResponseDTO(user);
    }

    @Transactional
    public void delete(Long id) {
        userRepository.delete(getOrThrow(id));
    }

    private User getOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado: " + id
                        )
                );
    }

    private void applyFields(User user, RegisterRequestDTO dto) {

        user.setName(dto.getName().trim());

        user.setEmail(normalize(dto.getEmail()));

        user.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        user.setRole(dto.getRole());
    }

    private String normalize(String value) {
        return (value == null || value.isBlank())
                ? null
                : value.trim();
    }
}