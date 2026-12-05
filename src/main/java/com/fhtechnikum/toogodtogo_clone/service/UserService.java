package com.fhtechnikum.toogodtogo_clone.service;

import com.fhtechnikum.toogodtogo_clone.dto.UserCreationDto;
import com.fhtechnikum.toogodtogo_clone.dto.UserDto;
import com.fhtechnikum.toogodtogo_clone.entity.OfferEntity;
import com.fhtechnikum.toogodtogo_clone.entity.ReservationEntity;
import com.fhtechnikum.toogodtogo_clone.entity.ReservationStatus;
import com.fhtechnikum.toogodtogo_clone.entity.UserEntity;
import com.fhtechnikum.toogodtogo_clone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    // every new user gets this role, an admin is set directly in the database
    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final UserRepository userRepository;

    // bean from SecurityConfiguration
    private final PasswordEncoder passwordEncoder;

    public List<UserDto> findAll() {
        List<UserDto> result = new ArrayList<>();
        for (UserEntity entity : userRepository.findAll()) {
            result.add(toDto(entity));
        }
        return result;
    }

    public UserDto findById(UUID id) {
        UserEntity user = getUserEntity(id);
        return toDto(user);
    }

    public UserDto create(UserCreationDto dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        // hash the password before it is saved
        String hashedPassword = passwordEncoder.encode(dto.password());
        UserEntity user = new UserEntity(dto.firstName(), dto.lastName(), dto.email(), hashedPassword, DEFAULT_ROLE);
        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto update(UUID id, UserCreationDto dto) {
        UserEntity user = getUserEntity(id);

        // only check if the email has changed (users e-mail is ofc taken already)
        if (!user.getEmail().equals(dto.email())) {
            if (userRepository.existsByEmail(dto.email())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
            }
        }

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());
        // put replaces the whole user, so the password is set again (as hash), the role stays the same
        user.setPassword(passwordEncoder.encode(dto.password()));
        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    // Transactional: returning the bags and deleting the user succeed or fail together
    @Transactional
    public void delete(UUID id) {
        UserEntity user = getUserEntity(id);

        // only open reservations still hold bags
        for (ReservationEntity reservation : user.getReservations()) {
            if (reservation.getStatus() == ReservationStatus.RESERVED) {
                OfferEntity offer = reservation.getOffer();
                // no save() needed, Hibernate writes changes of managed entities on commit
                offer.setQuantityAvailable(offer.getQuantityAvailable() + reservation.getQuantity());
            }
        }

        // cascade removes the user's reservations as well
        userRepository.delete(user);
    }

    // used by the login (CustomUserDetailService), null if no user has this email
    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // also used by ReservationService
    // without it spring would return 500 (server error) instead of 404 (not found) for an unknown id
    public UserEntity getUserEntity(UUID id) {
        Optional<UserEntity> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return user.get();
    }

    private UserDto toDto(UserEntity entity) {
        return new UserDto(entity.getId(), entity.getFirstName(), entity.getLastName(), entity.getEmail());
    }
}
