package org.gym.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public abstract class User implements Identifiable {
    private Long id;
    private String firstName;
    private String lastName;
    private String username;

    @ToString.Exclude
    private String password;

    private boolean active;
}
