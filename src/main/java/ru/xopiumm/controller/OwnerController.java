package ru.xopiumm.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.controller.dto.owner.OwnerReceived;
import ru.xopiumm.controller.dto.owner.OwnerSent;
import ru.xopiumm.model.User;
import ru.xopiumm.security.SecurityService;
import ru.xopiumm.service.OwnerService;
import ru.xopiumm.service.dto.owner.OwnerServiceMapper;
import ru.xopiumm.service.dto.owner.OwnerServiceNoId;

import java.time.LocalDate;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OwnerController {
    private final OwnerService ownerService;
    private final OwnerServiceMapper ownerServiceMapper;
    private final SecurityService securityService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public Page<OwnerSent> getFilteredOwners(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            Pageable pageable
    ) {
        return ownerService.getFilteredOwners(name, birthday, pageable)
                .map(ownerServiceMapper::toOwnerSent);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public OwnerSent createOwner(
            @RequestBody OwnerReceived dto,
            @AuthenticationPrincipal User currentUser
    ) {
        OwnerServiceNoId serviceDTO = ownerServiceMapper.fromReceived(dto);

        if (!securityService.isAdmin(currentUser)) {
            serviceDTO.setPetIds(null);
        }

        return ownerServiceMapper.toOwnerSent(ownerService.createOwner(serviceDTO));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public OwnerSent getOwner(@PathVariable("id") Long id) {
        return ownerServiceMapper.toOwnerSent(ownerService.getById(id));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public OwnerSent updateOwner(
            @PathVariable("id") Long id,
            @RequestBody OwnerReceived dto,
            @AuthenticationPrincipal User currentUser
    ) {
        securityService.checkOwnerAccess(currentUser, id);
        
        OwnerServiceNoId serviceDTO = ownerServiceMapper.fromReceived(dto);

        if (!securityService.isAdmin(currentUser)) {
            serviceDTO.setPetIds(null);
        }

        return ownerServiceMapper.toOwnerSent(ownerService.updateOwner(id, serviceDTO));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public void deleteOwner(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        securityService.checkOwnerAccess(currentUser, id);
        ownerService.deleteById(id);
    }
    
    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAllOwners() {
        ownerService.deleteAll();
    }
}
