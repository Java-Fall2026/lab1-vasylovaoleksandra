package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.*;
import ua.fitness.storage.*;
import jakarta.validation.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class StorageValidationTest {
    @TempDir
    Path temp;

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {
        factory=Validation.buildDefaultValidatorFactory();
        validator=factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private Member member() {
        return new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
    }

    private MembershipPass pass() {
        return new MembershipPass("P01",member(),MembershipType.PREMIUM,
                LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),1500);
    }

    private Set<String> fields(Object item) {
        return validator.validate(item).stream()
                .map(v->v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void jsonRoundTrip() throws Exception {
        FileStorage<Member> storage=new FileStorage<>(Member.class);
        Path file=temp.resolve("members.json");
        storage.save(file,List.of(member()));
        assertEquals(List.of(member()),storage.load(file));
    }

    @Test
    void yamlRoundTrip() throws Exception {
        FileStorage<MembershipPass> storage=new FileStorage<>(MembershipPass.class);
        Path file=temp.resolve("passes.yaml");
        storage.save(file,List.of(pass()));
        assertEquals(List.of(pass()),storage.load(file));
    }

    @Test
    void isoDateFormat() throws Exception {
        FileStorage<Member> storage=new FileStorage<>(Member.class);
        Path json=temp.resolve("members.json");
        Path yaml=temp.resolve("members.yml");
        storage.save(json,List.of(member()));
        storage.save(yaml,List.of(member()));
        assertTrue(Files.readString(json).contains("2003-05-15"));
        assertTrue(Files.readString(yaml).contains("2003-05-15"));
    }

    @Test
    void unknownFormat() {
        FileStorage<Member> storage=new FileStorage<>(Member.class);
        assertThrows(IllegalArgumentException.class,
                ()->storage.save(temp.resolve("members.txt"),List.of(member())));
    }

    @Test
    void notBlankValidation() {
        Member invalid=new Member("","",LocalDate.of(2003,5,15));
        assertTrue(fields(invalid).containsAll(Set.of("taxId","fullName")));
    }

    @Test
    void birthDateValidation() {
        Member missing=new Member("10001","Anna",null);
        Member future=new Member("10001","Anna",LocalDate.now().plusDays(1));
        Member young=new Member("10001","Anna",LocalDate.now().minusYears(10));

        assertTrue(fields(missing).contains("birthDate"));
        assertTrue(fields(future).contains("birthDate"));
        assertTrue(fields(young).contains("oldEnough"));
    }

    @Test
    void nameSizeValidation() {
        Member invalid=new Member("10001","A".repeat(121),LocalDate.of(2003,5,15));
        assertTrue(fields(invalid).contains("fullName"));
    }

    @Test
    void passValidation() {
        MembershipPass invalid=new MembershipPass("",null,null,null,null,-1);
        assertTrue(fields(invalid).containsAll(
                Set.of("passCode","member","type","startDate","endDate","price")));
    }

    @Test
    void validDates() {
        assertTrue(validator.validate(pass()).isEmpty());
    }

    @Test
    void invalidDates() {
        MembershipPass invalid=new MembershipPass("P01",member(),MembershipType.STANDARD,
                LocalDate.of(2026,12,31),LocalDate.of(2026,12,1),1000);
        assertTrue(fields(invalid).contains("endDate"));
    }

    @Test
    void loadInvalidRecords() throws Exception {
        FileStorage<Member> storage=new FileStorage<>(Member.class);
        Path file=temp.resolve("members.json");

        Member invalid1=new Member("","Kate",LocalDate.of(2000,5,10));
        Member invalid2=new Member("10002","John",null);

        storage.save(file,List.of(member(),invalid1,invalid2));

        MemberRepository repo=new MemberRepository();
        LoadResult result=new DataLoader(validator).load(file,storage,repo);

        assertEquals(3,result.read());
        assertEquals(1,result.added());
        assertEquals(2,result.rejected().size());
        assertEquals(List.of(member()),repo.findAll());
    }

    @Test
    void duplicateRecord() throws Exception {
        FileStorage<Member> storage=new FileStorage<>(Member.class);
        Path file=temp.resolve("members.json");
        storage.save(file,List.of(member(),member()));

        LoadResult result=new DataLoader(validator)
                .load(file,storage,new MemberRepository());

        assertEquals(2,result.read());
        assertEquals(1,result.added());
        assertEquals(1,result.rejected().size());
        assertTrue(result.rejected().get(0).problems().toString().contains("Duplicate"));
    }

    @Test
    void brokenFile() throws Exception {
        Path file=temp.resolve("broken.json");
        Files.writeString(file,"[{");

        LoadResult result=new DataLoader(validator).load(
                file,new FileStorage<>(Member.class),new MemberRepository());

        assertEquals(0,result.added());
        assertEquals(1,result.rejected().size());
    }

    @Test
    void missingFile() {
        LoadResult result=new DataLoader(validator).load(
                temp.resolve("missing.json"),
                new FileStorage<>(Member.class),new MemberRepository());

        assertEquals(0,result.added());
        assertEquals(1,result.rejected().size());
    }

    @Test
    void missingProperty() {
        AppConfig config=new AppConfig(new Properties());

        IllegalArgumentException e=assertThrows(IllegalArgumentException.class,
                ()->config.getPath("members.file"));

        assertTrue(e.getMessage().contains("members.file"));
    }

    @Test
    void invalidDateInFile() throws Exception {
        Path file=temp.resolve("members.json");
        Files.writeString(file,"""
                [
                  {"taxId":"10001","fullName":"Anna","birthDate":"wrong-date"},
                  {"taxId":"10002","fullName":"Kate","birthDate":"2000-01-01"}
                ]
                """);

        LoadResult result=new DataLoader(validator).load(
                file,new FileStorage<>(Member.class),new MemberRepository());

        assertEquals(2,result.read());
        assertEquals(1,result.added());
        assertEquals(1,result.rejected().size());
    }
}