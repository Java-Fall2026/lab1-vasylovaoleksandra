package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.GenericRepository;
import ua.fitness.loader.*;
import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        GenericRepository<Member> members=new GenericRepository<>(Member::taxId);
        GenericRepository<Trainer> trainers=new GenericRepository<>(Trainer::trainerId);
        GenericRepository<MembershipPass> passes=new GenericRepository<>(MembershipPass::passCode);
        GenericRepository<WorkoutSession> sessions=new GenericRepository<>(
                s->s.trainer().trainerId()+"|"+s.pass().passCode()+"|"+s.sessionDate());

        Member member=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        Trainer trainer=new Trainer("T01","Alex Brown",Specialty.GYM);

        MembershipPass pass=new MembershipPass(
                "P01",member,MembershipType.PREMIUM,
                LocalDate.of(2026,12,1),
                LocalDate.of(2026,12,31),1500);

        WorkoutSession session=new WorkoutSession(
                trainer,pass,LocalDate.of(2026,12,10),60);

        System.out.println("\nAdding objects:");
        members.add(member);
        trainers.add(trainer);
        passes.add(pass);
        sessions.add(session);

        System.out.println("\nAll objects:");
        System.out.println(members.getAll());
        System.out.println(trainers.getAll());
        System.out.println(passes.getAll());
        System.out.println(sessions.getAll());

        System.out.println("\nSearch by identity:");
        System.out.println(members.findByIdentity("10001").orElse(null));
        System.out.println(trainers.findByIdentity("T01").orElse(null));
        System.out.println(passes.findByIdentity("P01").orElse(null));
        System.out.println(sessions.findByIdentity("T01|P01|2026-12-10").orElse(null));

        System.out.println("\nDuplicate check:");
        Member duplicate=new Member("10001","Kate Green",LocalDate.of(2000,3,10));
        System.out.println("Added duplicate: "+members.add(duplicate));
        System.out.println("Members count: "+members.getAll().size());

        System.out.println("\nMissing object:");
        System.out.println(members.findByIdentity("99999"));

        System.out.println("\nLoading CSV data:");
        for(Member m:MemberLoader.load("data/members.csv"))
            members.add(m);
        for(Trainer t:TrainerLoader.load("data/trainers.csv"))
            trainers.add(t);

        System.out.println("\nRemoving objects:");
        sessions.remove(session);
        passes.remove(pass);
        trainers.remove(trainer);
        members.remove(member);

        System.out.println("\nRemaining members:");
        System.out.println(members.getAll());

        System.out.println("\nCalculations:");
        System.out.println("Pass duration: "+FitnessUtils.passDurationDays(pass));
        System.out.println("Price per day: "+FitnessUtils.pricePerDay(pass));
    }
}