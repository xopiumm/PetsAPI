package ru.xopiumm.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.xopiumm.exception.NotFoundException;
import ru.xopiumm.model.Pet;
import ru.xopiumm.model.Role;
import ru.xopiumm.model.User;
import ru.xopiumm.repository.PetRepository;

@Service
@RequiredArgsConstructor
public class SecurityService {
    private final PetRepository petRepository;

    public boolean isAdmin(User user) {
        return user != null && user.getRole() == Role.ADMIN;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return (User) authentication.getPrincipal();
    }

    public void checkOwnerAccess(User user, Long ownerId) {
        if (isAdmin(user)) {
            return;
        }

        if (user.getOwner() == null || !user.getOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You don't have permission to access this owner");
        }
    }

    public void checkPetAccess(User user, Long petId) {
        if (isAdmin(user)) {
            return;
        }

        if (user.getOwner() == null) {
            throw new AccessDeniedException("You don't have any pets");
        }

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + petId));

        if (pet.getOwner() == null || !pet.getOwner().getId().equals(user.getOwner().getId())) {
            throw new AccessDeniedException("You don't have permission to access this pet");
        }
    }
}
