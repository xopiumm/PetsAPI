package ru.xopiumm.service.pet;

import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import ru.xopiumm.model.Pet;

import java.time.LocalDate;

public class PetSpecifications {

    public static Specification<Pet> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null) return null;
            return cb.equal(cb.lower(root.get("name")), name.toLowerCase());
        };
    }

    public static Specification<Pet> hasBirthday(LocalDate birthday) {
        return (root, query, cb) -> {
            if (birthday == null) return null;
            return cb.equal(root.get("birthday"), birthday);
        };
    }

    public static Specification<Pet> hasOwnerId(Long ownerId) {
        return (root, query, cb) -> {
            if (ownerId == null) return null;
            return cb.equal(root.get("owner").get("id"), ownerId);
        };
    }

    public static Specification<Pet> hasFriendId(Long friendId) {
        return (root, query, cb) -> {
            if (friendId == null) return null;
            Join<Object, Object> friends = root.join("friends");
            return cb.equal(friends.get("id"), friendId);
        };
    }
}
