package ua.itsupport.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ua.common.BaseEntity;
import ua.itsupport.validation.ValidSeniorTechSkill;

import java.time.LocalDate;
import java.util.Objects;

@ValidSeniorTechSkill
public class Technician extends BaseEntity implements Comparable<Technician> {

    @NotBlank(message = "Код техніка не може бути порожнім")
    @Size(min = 3, max = 20, message = "Код техніка має містити від 3 до 20 символів")
    private final String techCode;

    @NotBlank(message = "Ім'я техніка не може бути порожнім")
    @Size(min = 3, max = 100, message = "Довжина імені техніка має бути від 3 до 100 символів")
    private final String name;

    @Min(value = 1, message = "Рівень кваліфікації не може бути меншим за 1")
    @Max(value = 5, message = "Рівень кваліфікації не може перевищувати 5")
    private int skillLevel;

    private final LocalDate hiredAt;

    public Technician(String techCode, String name, int skillLevel) {
        this(techCode, name, skillLevel, LocalDate.now());
    }

    @JsonCreator
    public Technician(
            @JsonProperty("techCode") String techCode,
            @JsonProperty("name") String name,
            @JsonProperty("skillLevel") int skillLevel,
            @JsonProperty("hiredAt") LocalDate hiredAt
    ) {
        super();
        this.techCode = techCode != null ? techCode.trim() : null;
        this.name = name != null ? name.trim() : null;
        this.skillLevel = skillLevel;
        this.hiredAt = hiredAt != null ? hiredAt : LocalDate.now();
    }

    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }

    public String getTechCode() {
        return techCode;
    }

    public String getName() {
        return name;
    }

    public int getSkillLevel() {
        return skillLevel;
    }

    public LocalDate getHiredAt() {
        return hiredAt;
    }

    @Override
    public int compareTo(Technician other) {
        Objects.requireNonNull(other, "Технік не може бути null");
        if (this.techCode == null && other.techCode == null) return 0;
        if (this.techCode == null) return 1;
        if (other.techCode == null) return -1;
        return this.techCode.compareTo(other.techCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Technician that = (Technician) o;
        return Objects.equals(techCode, that.techCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(techCode);
    }

    @Override
    public String toString() {
        return "Technician{" +
                "techCode='" + techCode + '\'' +
                ", name='" + name + '\'' +
                ", skillLevel=" + skillLevel +
                ", hiredAt=" + hiredAt +
                '}';
    }
}