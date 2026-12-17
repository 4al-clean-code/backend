package fr.esgi.clean.code.backend.domain.exception;

public class InvalidModulePathException extends RuntimeException {

    public InvalidModulePathException() {
        super("Module path must not be null or blank");
    }
}
