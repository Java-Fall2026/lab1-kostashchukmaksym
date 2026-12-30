package ua.clinic.model;

import ua.clinic.util.ClinicUtils;

import java.time.LocalDate;

public record Patient(String nationalId, String fullName, LocalDate birthDate) {

    public Patient {
        nationalId = ClinicUtils.code(nationalId, "National ID");
        fullName = ClinicUtils.text(fullName, "Full name");
        birthDate = ClinicUtils.birthDate(birthDate);
    }

    public static Patient of(String nationalId, String fullName, LocalDate birthDate) {
        return new Patient(nationalId, fullName, birthDate);
    }
}
