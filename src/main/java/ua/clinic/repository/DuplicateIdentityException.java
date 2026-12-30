package ua.clinic.repository;

public class DuplicateIdentityException extends IllegalStateException {

    public DuplicateIdentityException(String identity, String typeName) {
        super(typeName + " with identity '" + identity + "' already exists");
    }
}
