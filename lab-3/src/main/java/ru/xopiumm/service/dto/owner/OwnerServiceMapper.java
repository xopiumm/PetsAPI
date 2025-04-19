package ru.xopiumm.service.dto.owner;

import org.springframework.stereotype.Component;
import ru.xopiumm.controller.dto.owner.OwnerReceived;
import ru.xopiumm.controller.dto.owner.OwnerSent;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OwnerServiceMapper {
    public OwnerServiceNoId fromReceived(OwnerReceived dto) {
        OwnerServiceNoId ownerServiceNoId = new OwnerServiceNoId();

        ownerServiceNoId.setName(dto.getName());
        ownerServiceNoId.setBirthday(dto.getBirthday());
        ownerServiceNoId.setPetIds(dto.getPetIds());
        
        return ownerServiceNoId;
    }

    public OwnerServiceId toServiceId(Owner owner) {
        OwnerServiceId dto = new OwnerServiceId();

        dto.setId(owner.getId());
        dto.setName(owner.getName());
        dto.setBirthday(owner.getBirthday());
        
        List<Long> petIds = owner.getPets().stream()
                .map(Pet::getId)
                .collect(Collectors.toList());
                
        dto.setPetIds(petIds);
        
        return dto;
    }

    public Owner toOwner(OwnerServiceNoId dto) {
        Owner owner = new Owner();

        owner.setName(dto.getName());
        owner.setBirthday(dto.getBirthday());
        
        return owner;
    }

    public OwnerSent toOwnerSent(OwnerServiceId dto) {
        OwnerSent sent = new OwnerSent();

        sent.setId(dto.getId());
        sent.setName(dto.getName());
        sent.setBirthday(dto.getBirthday());
        sent.setPetIds(dto.getPetIds());
        
        return sent;
    }
}
