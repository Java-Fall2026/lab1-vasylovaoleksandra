package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log=LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        MemberRepository members=new MemberRepository();
        MembershipPassRepository passes=new MembershipPassRepository();

        Member m1=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        Member m2=new Member("10002","Anna Smith",LocalDate.of(2001,3,10));
        Member m3=new Member("10003","Kate Green",LocalDate.of(2000,6,12));

        LocalDate start=LocalDate.of(2026,12,1);
        LocalDate end=LocalDate.of(2026,12,31);

        members.add(m3);
        members.add(m2);
        members.add(m1);

        passes.add(new MembershipPass("P03",m3,MembershipType.STUDENT,start,end,800));
        passes.add(new MembershipPass("P02",m2,MembershipType.PREMIUM,start,end,1200.25));
        passes.add(new MembershipPass("P01",m1,MembershipType.PREMIUM,start,end,1200.75));
        passes.add(new MembershipPass("P04",m3,MembershipType.STANDARD,start,end,1200.50));

        System.out.println("\nПриродний порядок:");
        System.out.println(members.findAllSorted(Comparator.naturalOrder(),"Natural order"));
        System.out.println(passes.findAllSorted(Comparator.naturalOrder(),"Natural order"));

        System.out.println("\nСортування клієнтів:");
        System.out.println(members.sortByName());
        System.out.println(members.sortByBirthDate());

        System.out.println("\nСортування абонементів:");
        System.out.println(passes.sortByPrice());
        System.out.println(passes.sortByTypeAndPrice());

        System.out.println("\nСортування за ідентифікатором:");
        System.out.println(members.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println(members.findAllSortedByIdentity(SortOrder.DESC));

        System.out.println("\nTreeSet:");
        Set<Member> set=new TreeSet<>(Comparator.comparing(Member::fullName));
        set.add(m1);
        set.add(m2);
        System.out.println("equals: "+m1.equals(m2));
        System.out.println("Кількість елементів: "+set.size());

        System.out.println("\nПошук клієнтів:");
        System.out.println(members.findByName("Anna"));
        System.out.println(members.findByBirthDate(
                LocalDate.of(2000,1,1),LocalDate.of(2002,12,31)));
        System.out.println(members.findByNameAndDate("Anna",
                LocalDate.of(2000,1,1),LocalDate.of(2002,12,31)));

        System.out.println("\nПошук абонементів:");
        System.out.println(passes.findByMemberName("Anna"));
        System.out.println(passes.findByPrice(1200,1300));
        System.out.println(passes.findByTypeAndPrice(MembershipType.PREMIUM,1200.50,1300));

        System.out.println("\nУнікальні імена:");
        System.out.println(members.uniqueNames(2));

        System.out.println("\nПошук одного об'єкта:");
        System.out.println(members.findFirstByName("Kate Green")
                .map(Member::fullName).orElse("Не знайдено"));
        System.out.println(members.findFirstByName("Unknown")
                .map(Member::fullName).orElse("Не знайдено"));

        System.out.println("\nГрупування:");
        System.out.println(passes.groupByType());
        System.out.println(passes.countByType());

        System.out.println("\nЗагальна вартість:");
        System.out.println(passes.totalPrice());

        System.out.println("\nАгрегація порожньої колекції:");
        System.out.println(new MembershipPassRepository().totalPrice());

        System.out.println("\nПовторне використання стріму:");
        Stream<Member> stream=members.stream();
        System.out.println(stream.count());

        try {
            System.out.println(stream.count());
        } catch(IllegalStateException e) {
            log.error("Stream already consumed: {}",e.getMessage());
        }

        log.info("Application finished successfully");
    }
}