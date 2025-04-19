package ru.xopiumm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.xopiumm.controller.dto.owner.OwnerReceived;
import ru.xopiumm.controller.dto.owner.OwnerSent;
import ru.xopiumm.service.OwnerService;
import ru.xopiumm.service.dto.owner.OwnerServiceMapper;
import ru.xopiumm.service.dto.owner.OwnerServiceNoId;

import java.time.LocalDate;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;
    private final OwnerServiceMapper ownerServiceMapper;

    @GetMapping
    public Page<OwnerSent> getFilteredOwners(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthday,
            Pageable pageable
    ) {
        return ownerService.getFilteredOwners(name, birthday, pageable)
                .map(ownerServiceMapper::toOwnerSent);
    }
    
    @PostMapping
    public OwnerSent createOwner(@RequestBody OwnerReceived dto) {
        OwnerServiceNoId serviceDTO = ownerServiceMapper.fromReceived(dto);

        return ownerServiceMapper.toOwnerSent(ownerService.createOwner(serviceDTO));
    }
    
    @GetMapping("/{id}")
    public OwnerSent getOwner(@PathVariable("id") Long id) {
        return ownerServiceMapper.toOwnerSent(ownerService.getById(id));
    }
    
    @PutMapping("/{id}")
    public OwnerSent updateOwner(@PathVariable("id") Long id, @RequestBody OwnerReceived dto) {
        OwnerServiceNoId serviceDTO = ownerServiceMapper.fromReceived(dto);

        return ownerServiceMapper.toOwnerSent(ownerService.updateOwner(id, serviceDTO));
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
