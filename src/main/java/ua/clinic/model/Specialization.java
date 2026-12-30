package ua.clinic.model;

public enum Specialization {
    CARDIOLOGY(700), NEUROLOGY(650), PEDIATRICS(500), DENTISTRY(600);

    private final double consultationPrice;

    Specialization(double consultationPrice) {
        this.consultationPrice = consultationPrice;
    }

    public double getConsultationPrice() {
        return consultationPrice;
    }
}
