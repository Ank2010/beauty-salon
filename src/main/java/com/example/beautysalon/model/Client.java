
package com.example.beautysalon.model;

import com.example.beautysalon.exception.InvalidDataException;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "clients")
public class Client extends User {

    @Column(name = "email", length = 100, unique = true)
    private String email;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    protected Client() {
        super();
    }

    public Client(String firstName, String lastName,
                  String patronymic, String phone,
                  String email, LocalDate registrationDate) {

        super(firstName, lastName, patronymic,
                phone, UserRole.CLIENT);

        setEmail(email);
        setRegistrationDate(registrationDate);
    }

    @Override
    @Id
    @Access(AccessType.PROPERTY)
    @Column(name = "phone", length = 12)
    public String getPhone() {
        return super.getPhone();
    }

    @Override
    public void setPhone(String phone) {
        super.setPhone(phone);
    }

    @Override
    public UserRole getRole() {
        return UserRole.CLIENT;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setEmail(String email) {
        if (email != null && email.trim().length() > 100) {
            throw new InvalidDataException(
                    "Email не должен превышать 100 символов"
            );
        }

        this.email = email == null || email.isBlank()
                ? null : email.trim();
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        if (registrationDate == null) {
            throw new InvalidDataException(
                    "Дата регистрации клиента обязательна"
            );
        }

        this.registrationDate = registrationDate;
    }
}
