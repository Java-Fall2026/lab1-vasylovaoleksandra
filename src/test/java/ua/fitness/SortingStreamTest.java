package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class SortingStreamTest {
    private final Member m1=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
    private final Member m2=new Member("10002","Anna Smith",LocalDate.of(2001,3,10));
    private final Member m3=new Member("10003","Kate Green",LocalDate.of(2000,6,12));

    private MembershipPass pass(String id,Member member,MembershipType type,double price) {
        return new MembershipPass(id,member,type,
                LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),price);
    }

    private MemberRepository members() {
        MemberRepository repo=new MemberRepository();
        repo.add(m3);
        repo.add(m2);
        repo.add(m1);
        return repo;
    }

    private MembershipPassRepository passes() {
        MembershipPassRepository repo=new MembershipPassRepository();
        repo.add(pass("P03",m3,MembershipType.STUDENT,800));
        repo.add(pass("P02",m2,MembershipType.PREMIUM,1200.25));
        repo.add(pass("P01",m1,MembershipType.PREMIUM,1200.75));
        repo.add(pass("P04",m3,MembershipType.STANDARD,1200.50));
        return repo;
    }

    @Test
    void naturalOrder() {
        List<Member> list=new ArrayList<>(List.of(m3,m2,m1));
        Collections.sort(list);
        assertEquals(List.of(m1,m2,m3),list);
    }

    @Test
    void comparableContract() {
        Member same=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        assertEquals(m1,same);
        assertEquals(0,m1.compareTo(same));
        Member different=new Member("10001","Kate Green",LocalDate.of(2003,5,15));
        assertNotEquals(0,m1.compareTo(different));
    }

    @Test
    void fractionalPrices() {
        MembershipPass a=pass("P01",m1,MembershipType.PREMIUM,1200.25);
        MembershipPass b=pass("P02",m2,MembershipType.PREMIUM,1200.75);
        assertTrue(a.compareTo(b)<0);
        List<MembershipPass> list=new ArrayList<>(List.of(b,a));
        Collections.sort(list);
        assertEquals(List.of(a,b),list);
    }

    @Test
    void multiLevelSorting() {
        List<MembershipPass> list=passes().sortByTypeAndPrice();
        assertEquals(List.of("P04","P01","P02","P03"),
                list.stream().map(MembershipPass::passCode).toList());
    }

    @Test
    void identitySorting() {
        MemberRepository repo=members();
        List<Member> asc=repo.findAllSortedByIdentity(SortOrder.ASC);
        List<Member> desc=repo.findAllSortedByIdentity(SortOrder.DESC);
        assertEquals(List.of(m1,m2,m3),asc);
        assertEquals(List.of(m3,m2,m1),desc);
    }

    @Test
    void sortByName() {
        assertEquals(List.of(m2,m1,m3),members().sortByName());
    }

    @Test
    void sortByBirthDate() {
        assertEquals(List.of(m3,m2,m1),members().sortByBirthDate());
    }

    @Test
    void sortByPrice() {
        assertEquals(List.of("P03","P02","P04","P01"),
                passes().sortByPrice().stream().map(MembershipPass::passCode).toList());
    }

    @Test
    void treeSetComparator() {
        Set<Member> set=new TreeSet<>(Comparator.comparing(Member::fullName));
        set.add(m1);
        set.add(m2);
        assertNotEquals(m1,m2);
        assertEquals(1,set.size());
    }

    @Test
    void searchByName() {
        assertEquals(2,members().findByName("Anna").size());
    }

    @Test
    void searchByDate() {
        assertEquals(List.of(m2),members().findByBirthDate(
                LocalDate.of(2001,1,1),LocalDate.of(2001,12,31)));
    }

    @Test
    void searchByNameAndDate() {
        assertEquals(List.of(m2),members().findByNameAndDate("Anna",
                LocalDate.of(2000,1,1),LocalDate.of(2002,12,31)));
    }

    @Test
    void searchByMemberName() {
        assertEquals(2,passes().findByMemberName("Anna").size());
    }

    @Test
    void searchByPrice() {
        assertEquals(List.of("P02","P04"),
                passes().findByPrice(1200.25,1200.50).stream()
                        .map(MembershipPass::passCode).toList());
    }

    @Test
    void searchByTypeAndPrice() {
        assertEquals(List.of("P01"),
                passes().findByTypeAndPrice(MembershipType.PREMIUM,1200.50,1300)
                        .stream().map(MembershipPass::passCode).toList());
    }

    @Test
    void emptyOptional() {
        assertTrue(members().findFirstByName("Unknown").isEmpty());
    }

    @Test
    void foundOptional() {
        assertEquals(m3,members().findFirstByName("Kate Green").orElseThrow());
    }

    @Test
    void distinctAndLimit() {
        assertEquals(List.of("Anna Smith"),members().uniqueNames(1));
        assertEquals(2,members().uniqueNames(10).size());
    }

    @Test
    void grouping() {
        Map<MembershipType,List<MembershipPass>> groups=passes().groupByType();
        assertEquals(3,groups.size());
        assertEquals(2,groups.get(MembershipType.PREMIUM).size());
    }

    @Test
    void counting() {
        assertEquals(2L,passes().countByType().get(MembershipType.PREMIUM).longValue());
    }

    @Test
    void aggregation() {
        assertEquals(4401.50,passes().totalPrice(),0.001);
        assertEquals(0.0,new MembershipPassRepository().totalPrice(),0.001);
    }

    @Test
    void streamReuse() {
        Stream<Member> stream=members().stream();
        assertEquals(3L,stream.count());
        assertThrows(IllegalStateException.class,()->stream.count());
    }

    @Test
    void defensiveCopy() {
        MemberRepository repo=members();
        repo.findAll().clear();
        assertEquals(3L,repo.stream().count());
    }
}
