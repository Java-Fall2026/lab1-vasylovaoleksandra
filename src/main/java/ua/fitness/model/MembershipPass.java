package ua.fitness.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.fitness.validation.ValidPassDates;
import java.time.LocalDate;
import java.util.Comparator;

@ValidPassDates
public record MembershipPass(
        @NotBlank(message="Код абонемента не може бути порожнім")
        String passCode,
        @NotNull(message="Клієнт обов'язковий")
        @Valid
        Member member,
        @NotNull(message="Тип абонемента обов'язковий")
        MembershipType type,
        @NotNull(message="Дата початку обов'язкова")
        LocalDate startDate,
        @NotNull(message="Дата завершення обов'язкова")
        LocalDate endDate,
        @Positive(message="Ціна має бути більшою за нуль")
        double price
) implements Comparable<MembershipPass> {
    public MembershipPass {
        if(passCode!=null) passCode=passCode.trim();
    }

    @JsonIgnore
    @AssertTrue(message="Ціна має бути скінченним числом")
    public boolean isFinitePrice() {
        return Double.isFinite(price);
    }

    @Override
    public int compareTo(MembershipPass other) {
        int result=Double.compare(price,other.price);
        if(result!=0) return result;
        return Comparator.comparing(MembershipPass::passCode)
                .thenComparing(MembershipPass::member)
                .thenComparing(MembershipPass::type)
                .thenComparing(MembershipPass::startDate)
                .thenComparing(MembershipPass::endDate)
                .compare(this,other);
    }
}