package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.*;
import ua.fitness.storage.*;
import jakarta.validation.*;
import java.time.LocalDate;
import java.io.IOException;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log=LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try(ValidatorFactory factory=Validation.buildDefaultValidatorFactory()) {
            AppConfig config=AppConfig.load();
            DataLoader loader=new DataLoader(factory.getValidator());

            MemberRepository members=new MemberRepository();
            MembershipPassRepository passes=new MembershipPassRepository();

            FileStorage<Member> memberStorage=new FileStorage<>(Member.class);
            FileStorage<MembershipPass> passStorage=new FileStorage<>(MembershipPass.class);

            System.out.println("\nЗавантаження клієнтів:");
            printResult(loader.load(config.getPath("members.file"),memberStorage,members));

            System.out.println("\nЗавантаження абонементів:");
            printResult(loader.load(config.getPath("passes.file"),passStorage,passes));

            System.out.println("\nПеревірка пошкодженого файлу:");
            printResult(loader.load(config.getPath("broken.file"),memberStorage,new MemberRepository()));

            System.out.println("\nЗміна репозиторію:");
            members.add(new Member("20001","New Member",LocalDate.of(2000,5,10)));

            Path output=config.getPath("members.output");
            memberStorage.save(output,members.findAll());
            log.info("Saved {} members to {}",members.findAll().size(),output);

            System.out.println("\nПовторне завантаження:");
            MemberRepository restored=new MemberRepository();
            printResult(loader.load(output,memberStorage,restored));

            System.out.println("Дані збігаються: "+members.findAll().equals(restored.findAll()));

            log.info("Application finished successfully");
        } catch(IOException | IllegalArgumentException e) {
            log.error("Application error",e);
        }
    }

    private static void printResult(LoadResult result) {
        System.out.println("Прочитано: "+result.read());
        System.out.println("Додано: "+result.added());
        System.out.println("Відкинуто: "+result.rejected().size());

        result.rejected().forEach(r->
                System.out.println("Запис "+r.number()+": "+r.problems()));
    }
}