package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.repository.*;
import ua.fitness.storage.*;
import ua.fitness.api.ApiServer;
import jakarta.validation.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log=LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try(ValidatorFactory factory=Validation.buildDefaultValidatorFactory()) {
            AppConfig config=AppConfig.load();

            MemberRepository members=new MemberRepository();
            MembershipPassRepository passes=new MembershipPassRepository();

            FileStorage<Member> memberStorage=new FileStorage<>(Member.class);
            FileStorage<MembershipPass> passStorage=new FileStorage<>(MembershipPass.class);

            Validator validator=factory.getValidator();
            DataLoader loader=new DataLoader(validator);

            LoadResult memberResult=loader.load(
                    config.getPath("members.file"),memberStorage,members);

            LoadResult passResult=loader.load(
                    config.getPath("passes.file"),passStorage,passes);

            System.out.println("Клієнти: "+memberResult);
            System.out.println("Абонементи: "+passResult);

            ApiServer server=new ApiServer(config.getPort(),members,passes,validator);
            AtomicBoolean stopped=new AtomicBoolean(false);

            Runnable shutdown=()->{
                if(!stopped.compareAndSet(false,true)) return;

                try {
                    server.stop();
                    memberStorage.save(config.getPath("members.output"),members.findAll());
                    passStorage.save(config.getPath("passes.output"),passes.findAll());
                    log.info("Repositories saved");
                } catch(Exception e) {
                    log.error("Shutdown error",e);
                }
            };

            server.start();

            Thread hook=new Thread(shutdown);
            Runtime.getRuntime().addShutdownHook(hook);

            String address="http://127.0.0.1:"+server.port();

            log.info("Server started: {}",address);
            System.out.println("Сервер: "+address);
            System.out.println("Клієнти: "+address+"/api/members");
            System.out.println("Абонементи: "+address+"/api/passes");
            System.out.println("Натисніть Enter для завершення");

            try {
                System.in.read();
            } finally {
                shutdown.run();
                try {
                    Runtime.getRuntime().removeShutdownHook(hook);
                } catch(IllegalStateException ignored) {}
            }

        } catch(Exception e) {
            log.error("Application error",e);
        }
    }
}