package ua.clinic.model;

import ua.clinic.util.ClinicUtils;

public record Doctor(String licenseNumber, String name, Specialization specialization) {

    public Doctor {
        licenseNumber = ClinicUtils.code(licenseNumber, "License number");
        name = ClinicUtils.text(name, "Doctor name");
        ClinicUtils.requireNotNull(specialization, "Specialization");
    }

    public static Doctor of(String licenseNumber, String name, Specialization specialization) {
        return new Doctor(licenseNumber, name, specialization);
    }
}
