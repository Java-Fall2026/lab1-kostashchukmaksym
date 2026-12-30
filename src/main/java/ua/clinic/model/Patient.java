package ua.clinic.model;

import ua.clinic.util.ClinicUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class Patient extends BaseEntity {

    private final String nationalId;
    private final String fullName;
    private final LocalDate birthDate;

    private Patient(String nationalId, String fullName, LocalDate birthDate) {
        super();
        this.nationalId = ClinicUtils.code(nationalId, "National ID");
        this.fullName = ClinicUtils.text(fullName, "Full name");
        this.birthDate = ClinicUtils.birthDate(birthDate);
    }

    public static Patient of(String nationalId, String fullName, LocalDate birthDate) {
        return new Patient(nationalId, fullName, birthDate);
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Patient other = (Patient) o;
        return Objects.equals(nationalId, other.nationalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nationalId);
    }

    @Override
    public String toString() {
        return "Patient{"
                + "nationalId=" + nationalId
                + ", fullName=" + fullName
                + ", birthDate=" + birthDate
                + ", createdAt=" + createdAt + "}";
    }
}
