package ua.fitness.repository;

import ua.fitness.model.Member;
import java.time.LocalDate;
import java.util.*;

public class MemberRepository extends GenericRepository<Member> {
    public MemberRepository() {
        super(Member::taxId);
    }

    public List<Member> sortByName() {
        return findAllSorted(Comparator.comparing(Member::fullName),"Name");
    }

    public List<Member> sortByBirthDate() {
        return findAllSorted(Comparator.comparing(Member::birthDate)
                .thenComparing(Member::fullName),"Birth date and name");
    }

    public List<Member> findByName(String name) {
        List<Member> result=stream()
                .filter(m->m.fullName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList();
        logSearch("Name "+name,result.size());
        return result;
    }

    public List<Member> findByBirthDate(LocalDate from,LocalDate to) {
        List<Member> result=stream()
                .filter(m->!m.birthDate().isBefore(from) && !m.birthDate().isAfter(to))
                .toList();
        logSearch("Birth date "+from+" - "+to,result.size());
        return result;
    }

    public List<Member> findByNameAndDate(String name,LocalDate from,LocalDate to) {
        List<Member> result=stream()
                .filter(m->m.fullName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .filter(m->!m.birthDate().isBefore(from) && !m.birthDate().isAfter(to))
                .toList();
        logSearch("Name "+name+" and birth date "+from+" - "+to,result.size());
        return result;
    }

    public Optional<Member> findFirstByName(String name) {
        Optional<Member> result=stream()
                .filter(m->m.fullName().equalsIgnoreCase(name))
                .findFirst();
        logSearch("Exact name "+name,result.isEmpty()?0:1);
        return result;
    }

    public List<String> uniqueNames(int limit) {
        List<String> result=stream()
                .map(Member::fullName)
                .distinct()
                .sorted()
                .limit(limit)
                .toList();
        logSearch("Unique names, limit "+limit,result.size());
        return result;
    }
}
