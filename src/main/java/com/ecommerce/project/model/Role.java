package com.ecommerce.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;

    @ToString.Exclude
    @Enumerated(EnumType.STRING)
    private AppRole roleName;

    @ToString.Exclude
    @ManyToMany(mappedBy = "roles")
    private Set<User> users;

    public Role(AppRole roleName) {
        this.roleName = roleName;
    }
}
