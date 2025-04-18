package ru.xopiumm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.dto.owner.OwnerMapper;
import ru.xopiumm.dto.owner.OwnerReceived;
import ru.xopiumm.dto.owner.OwnerSent;
import ru.xopiumm.service.owner.OwnerService;

import java.time.LocalDate;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;
    private final OwnerMapper ownerMapper;

    @GetMapping
    public Page<OwnerSent> getFilteredOwners(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            Pageable pageable
    ) {
        return ownerService.getFilteredOwners(name, birthday, pageable)
                .map(ownerMapper::toDTO);
    }
    
    @PostMapping
    public OwnerSent createOwner(@RequestBody OwnerReceived dto) {
        return ownerMapper.toDTO(ownerService.createOwner(dto));
    }
    
    @GetMapping("/{id}")
    public OwnerSent getOwner(@PathVariable("id") Long id) {
        return ownerMapper.toDTO(ownerService.getById(id));
    }
    
    @PutMapping("/{id}")
    public OwnerSent updateOwner(@PathVariable("id") Long id, @RequestBody OwnerReceived dto) {
        return ownerMapper.toDTO(ownerService.updateOwner(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public void deleteOwner(@PathVariable("id") Long id) {
        ownerService.deleteById(id);
    }
    
    @DeleteMapping
    public void deleteAllOwners() {
        ownerService.deleteAll();
    }
}
