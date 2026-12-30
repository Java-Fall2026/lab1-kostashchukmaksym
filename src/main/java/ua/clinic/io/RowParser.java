package ua.clinic.io;

import ua.clinic.exception.InvalidDataException;

@FunctionalInterface
public interface RowParser<T> {

    T parse(String line, int lineNumber) throws InvalidDataException;
}
