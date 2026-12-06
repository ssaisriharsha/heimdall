package io.ssaisriharsha.heimdall.exceptions;

public class UsernameExistsException extends RuntimeException {
    public UsernameExistsException(String username) {
        super("User with username " + " already exists.");
    }
}
