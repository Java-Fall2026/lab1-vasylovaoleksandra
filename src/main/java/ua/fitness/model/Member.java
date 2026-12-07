package ua.fitness.model;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.util.Comparator;

public record Member(
        @NotBlank(message="Ідентифікатор не може бути порожнім")
        String taxId,
        @NotBlank(message="Ім'я не може бути порожнім")
        @Size(max=120,message="Ім'я має містити не більше 120 символів")
        String fullName,
        @NotNull(message="Дата народження обов'язкова")
        @Past(message="Дата народження має бути в минулому")
        LocalDate birthDate
) implements Comparable<Member> {
    public Member {
        if(taxId!=null) taxId=taxId.trim();
        if(fullName!=null) fullName=fullName.trim();
    }

    @JsonIgnore
    @AssertTrue(message="Клієнту має бути щонайменше 16 років")
    public boolean isOldEnough() {
        return birthDate==null || !birthDate.isAfter(LocalDate.now().minusYears(16));
    }

    @Override
    public int compareTo(Member other) {
        return Comparator.comparing(Member::taxId)
                .thenComparing(Member::fullName)
                .thenComparing(Member::birthDate)
                .compare(this,other);
    }
}