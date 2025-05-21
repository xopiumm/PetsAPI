package ru.xopiumm.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.controller.dto.pet.PetReceived;
import ru.xopiumm.controller.dto.pet.PetSent;
import ru.xopiumm.model.User;
import ru.xopiumm.security.SecurityService;
import ru.xopiumm.service.PetService;
import ru.xopiumm.service.dto.pet.PetServiceMapper;
import ru.xopiumm.service.dto.pet.PetServiceNoId;

import java.time.LocalDate;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PetController {
    private final PetService petService;
    private final PetServiceMapper petServiceMapper;
    private final SecurityService securityService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public PetSent createPet(
            @RequestBody PetReceived dto,
            @AuthenticationPrincipal User currentUser
    ) {
        PetServiceNoId serviceDTO = petServiceMapper.fromReceived(dto);

        if (!securityService.isAdmin(currentUser) && currentUser.getOwner() != null) {
            serviceDTO.setOwnerId(currentUser.getOwner().getId());
        }

        if (serviceDTO.getOwnerId() != null) {
            securityService.checkOwnerAccess(currentUser, serviceDTO.getOwnerId());
        }

        return petServiceMapper.toPetSent(petService.createPet(serviceDTO));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Page<PetSent> getPets(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) Long friendId,
            Pageable pageable
    ) {
        return petService.getFilteredPets(name, birthday, ownerId, friendId, pageable)
                .map(petServiceMapper::toPetSent);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public PetSent getPet(@PathVariable("id") Long id) {
        return petServiceMapper.toPetSent(petService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public PetSent updatePet(
            @PathVariable("id") Long id,
            @RequestBody PetReceived dto,
            @AuthenticationPrincipal User currentUser
    ) {
        securityService.checkPetAccess(currentUser, id);
        
        PetServiceNoId serviceDTO = petServiceMapper.fromReceived(dto);

        if (serviceDTO.getOwnerId() != null && !securityService.isAdmin(currentUser)) {
            securityService.checkOwnerAccess(currentUser, serviceDTO.getOwnerId());
        }

        return petServiceMapper.toPetSent(petService.updatePet(id, serviceDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public void deletePet(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        securityService.checkPetAccess(currentUser, id);
        petService.deleteById(id);
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAllPets() {
        petService.deleteAll();
    }
}
