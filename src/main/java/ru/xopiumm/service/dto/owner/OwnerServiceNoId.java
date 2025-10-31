package ru.xopiumm.service.dto.owner;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OwnerServiceNoId {
    private String name;
    private LocalDate birthday;
    private List<Long> petIds;
}
