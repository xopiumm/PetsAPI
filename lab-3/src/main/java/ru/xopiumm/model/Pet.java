package ru.xopiumm.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "pets")
@Getter
@Setter
@NoArgsConstructor
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "breed")
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(name = "color")
    private Color color;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @ManyToMany
    @JoinTable(
            name = "pet_friends",
            joinColumns = @JoinColumn(name = "pet_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private Set<Pet> friends = new HashSet<>();

    @ManyToMany(mappedBy = "friends")
    private Set<Pet> friendOf = new HashSet<>();

    public Pet(String name, LocalDate birthday, String breed, Color color,  Owner owner) {
        this.name = name;
        this.birthday = birthday;
        this.breed = breed;
        this.color = color;
        this.owner = owner;
    }

    public void addFriend(Pet friend) {
        friends.add(friend);
        friend.getFriendOf().add(this);
        
        friend.getFriends().add(this);
        this.friendOf.add(friend);
    }

    public void removeFriend(Pet friend) {
        friends.remove(friend);
        friend.getFriendOf().remove(this);
        
        friend.getFriends().remove(this);
        this.friendOf.remove(friend);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        result.append(name)
                .append("\t\t")
                .append(birthday)
                .append("\t\t")
                .append(friends.size())
                .append(" friends")
                .append("\t\t")
                .append(id)
                .append("\n");

        result.append(" | ");
        for (Pet friend : friends) {
            result.append(friend.name);
            result.append(" | ");
        }

        return result.toString();
    }
}
