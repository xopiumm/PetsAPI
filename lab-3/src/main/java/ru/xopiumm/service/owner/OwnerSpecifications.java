package ru.xopiumm.service.owner;

import org.springframework.data.jpa.domain.Specification;
import ru.xopiumm.model.Owner;

import java.time.LocalDate;

public class OwnerSpecifications {

    public static Specification<Owner> hasName(String name) {
        return (root,
                query,
                cb) ->
                name == null
                        ? null
                        : cb.equal(cb.lower(root.get("name")), name.toLowerCase());
    }

    public static Specification<Owner> hasBirthday(LocalDate birthday) {
        return (root,
                query,
                cb) ->
                birthday == null
                        ? null
                        : cb.equal(root.get("birthday"), birthday);
    }
}
