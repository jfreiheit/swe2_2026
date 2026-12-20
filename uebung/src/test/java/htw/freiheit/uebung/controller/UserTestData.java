package htw.freiheit.uebung.controller;

import htw.freiheit.uebung.dto.UserRequestDTO;

/**
 * Test Data Builder: liefert gültige UserRequestDTOs mit sinnvollen Standardwerten.
 * Ein Test nennt nur das Feld, um das es ihm geht.
 */
final class UserTestData {

    private String username = "anna";
    private String password = "geheim123";
    private String email = "anna@htw-berlin.de";

    private UserTestData() {
    }

    static UserTestData aUser() {
        return new UserTestData();
    }

    UserTestData withUsername(String username) {
        this.username = username;
        return this;
    }

    UserTestData withPassword(String password) {
        this.password = password;
        return this;
    }

    UserTestData withEmail(String email) {
        this.email = email;
        return this;
    }

    UserRequestDTO build() {
        return new UserRequestDTO(username, password, email);
    }
}
