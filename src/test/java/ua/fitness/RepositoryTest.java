package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.GenericRepository;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    private Member createMember() {
        return new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
    }

    @Test
    void addMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        assertTrue(repo.add(createMember()));
        assertEquals(1,repo.getAll().size());
    }

    @Test
    void findMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        Member member=createMember();
        repo.add(member);
        assertEquals(member,repo.findByIdentity("10001").orElseThrow());
    }

    @Test
    void duplicateMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        repo.add(createMember());
        Member duplicate=new Member("10001","Kate Green",LocalDate.of(2000,3,10));
        assertFalse(repo.add(duplicate));
        assertEquals(1,repo.getAll().size());
        assertEquals("Anna Smith",repo.findByIdentity("10001").orElseThrow().fullName());
    }

    @Test
    void removeMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        Member member=createMember();
        repo.add(member);
        assertTrue(repo.remove(member));
        assertTrue(repo.getAll().isEmpty());
    }

    @Test
    void removeMissingMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        assertFalse(repo.removeByIdentity("99999"));
    }

    @Test
    void findMissingMember() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        assertTrue(repo.findByIdentity("99999").isEmpty());
    }

    @Test
    void trainerRepository() {
        GenericRepository<Trainer> repo=new GenericRepository<>(Trainer::trainerId);
        Trainer trainer=new Trainer("T01","Alex Brown",Specialty.GYM);
        repo.add(trainer);
        assertEquals(trainer,repo.findByIdentity("T01").orElseThrow());
    }

    @Test
    void getAllMembers() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        repo.add(createMember());
        repo.add(new Member("10002","Kate Green",LocalDate.of(2000,3,10)));
        assertEquals(2,repo.getAll().size());
    }

    @Test
    void collectionProtection() {
        GenericRepository<Member> repo=new GenericRepository<>(Member::taxId);
        repo.add(createMember());
        repo.getAll().clear();
        assertEquals(1,repo.getAll().size());
    }
}