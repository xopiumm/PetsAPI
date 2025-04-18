package ru.xopiumm.dto.owner;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.xopiumm.model.Owner;
import ru.xopiumm.model.Pet;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OwnerMapper {
    public OwnerSent toDTO(Owner owner) {
        OwnerSent dto = new OwnerSent();

        dto.setId(owner.getId());
        dto.setName(owner.getName());
        dto.setBirthday(owner.getBirthday());

        dto.setPetIds(owner.getPets()
                .stream()
                .map(Pet::getId)
                .collect(Collectors.toList()));

        return dto;
    }
}
