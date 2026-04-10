package models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class User {
    private final String id;
    private final String name;
    private final int phoneNumber;
    private final String email;
    private boolean locked;
}
