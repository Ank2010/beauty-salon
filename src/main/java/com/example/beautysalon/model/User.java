
package com.example.beautysalon.model;

import com.example.beautysalon.exception.InvalidDataException;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

@MappedSuperclass
@Access(AccessType.FIELD)
public abstract class User {

    @Column(name = "first_name", nullable = false, length = 30)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 30)
    private String lastName;

    @Column(name = "patronymic", length = 30)
    private String patronymic;

    @Transient
    private String phone;

    @Transient
    private UserRole role;

    protected User() {
        // Необходим для JPA
    }

    protected User(String firstName, String lastName,
                   String patronymic, String phone, UserRole role) {
        setFirstName(firstName);
        setLastName(lastName);
        setPatronymic(patronymic);
        setPhone(phone);

        if (role == null) {
            throw new InvalidDataException("Роль пользователя обязательна");
        }

        this.role = role;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(
                    field + " не может быть пустым"
            );
        }

        if (value.trim().length() > 30) {
            throw new InvalidDataException(
                    field + ": максимальная длина — 30 символов"
            );
        }

        return value.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPatronymic() {
        return patronymic;
    }

    public String getPhone() {
        return phone;
    }

    public UserRole getRole() {
        return role;
    }

    @Transient
    public String getName() {
        return lastName + " " + firstName
                + (patronymic == null ? "" : " " + patronymic);
    }

    public void setFirstName(String firstName) {
        this.firstName = required(firstName, "Имя");
    }

    public void setLastName(String lastName) {
        this.lastName = required(lastName, "Фамилия");
    }

    public void setPatronymic(String patronymic) {
        if (patronymic != null && patronymic.trim().length() > 30) {
            throw new InvalidDataException(
                    "Отчество не должно превышать 30 символов"
            );
        }

        this.patronymic = patronymic == null
                || patronymic.isBlank()
                ? null : patronymic.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\+7[0-9]{10}")) {
            throw new InvalidDataException(
                    "Телефон должен иметь вид +7XXXXXXXXXX"
            );
        }

        this.phone = phone;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "{name='" + getName()
                + "', phone='" + getPhone()
                + "', role=" + getRole() + "}";
    }
}
