package ua.itsupport.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class ITUser extends BaseEntity implements Comparable<ITUser> {

    @NotBlank(message = "Email не може бути порожнім")
    @Email(message = "Некоректний формат email")
    private final String email;

    @NotBlank(message = "Повне ім'я не може бути порожнім")
    @Size(min = 3, max = 100, message = "Довжина повного імені має бути від 3 до 100 символів")
    private final String fullName;

    @NotBlank(message = "Відділ не може бути порожнім")
    @Size(min = 2, max = 50, message = "Назва відділу має містити від 2 до 50 символів")
    private final String department;

    private final LocalDate registeredAt;

    public ITUser(String email, String fullName, String department) {
        this(email, fullName, department, LocalDate.now());
    }

    @JsonCreator
    public ITUser(
            @JsonProperty("email") String email,
            @JsonProperty("fullName") String fullName,
            @JsonProperty("department") String department,
            @JsonProperty("registeredAt") LocalDate registeredAt
    ) {
        super();
        this.email = email != null ? email.trim().toLowerCase() : null;
        this.fullName = fullName != null ? fullName.trim() : null;
        this.department = department != null ? department.trim() : null;
        this.registeredAt = registeredAt != null ? registeredAt : LocalDate.now();
    }

    public static ITUser of(String email, String fullName, String department) {
        return new ITUser(email, fullName, department);
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDepartment() {
        return department;
    }

    public LocalDate getRegisteredAt() {
        return registeredAt;
    }

    @Override
    public int compareTo(ITUser other) {
        Objects.requireNonNull(other, "Користувач не може бути null");
        if (this.email == null && other.email == null) return 0;
        if (this.email == null) return 1;
        if (other.email == null) return -1;
        return this.email.compareTo(other.email);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ITUser itUser = (ITUser) o;
        return Objects.equals(email, itUser.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "ITUser{" +
                "email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", department='" + department + '\'' +
                ", registeredAt=" + registeredAt +
                '}';
    }
}