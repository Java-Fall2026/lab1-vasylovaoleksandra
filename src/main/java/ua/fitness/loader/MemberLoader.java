package ua.fitness.loader;

import ua.fitness.model.Member;
import ua.fitness.exception.InvalidDataException;
import ua.fitness.util.FitnessUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class MemberLoader {
    private static final Logger log=LoggerFactory.getLogger(MemberLoader.class);

    public static Member parseLine(String line,int lineNumber) throws InvalidDataException {
        String[] parts=line.split(",",-1);
        if(parts.length!=3)
            throw new InvalidDataException("Line "+lineNumber+": expected 3 fields");

        try {
            String id=FitnessUtils.requireNotBlank(parts[0],"Tax ID");
            String name=FitnessUtils.requireNotBlank(parts[1],"Full name");
            LocalDate date=FitnessUtils.validateBirthDate(LocalDate.parse(parts[2].trim()));
            return new Member(id,name,date);
        } catch(IllegalArgumentException | DateTimeParseException e) {
            throw new InvalidDataException("Line "+lineNumber+": "+e.getMessage(),e);
        }
    }

    public static List<Member> load(String fileName) {
        List<Member> members=new ArrayList<>();
        int lineNumber=1;
        try(BufferedReader reader=Files.newBufferedReader(Path.of(fileName),StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            while((line=reader.readLine())!=null) {
                lineNumber++;
                try {
                    Member member=parseLine(line,lineNumber);
                    members.add(member);
                    log.info("Created member: {}",member);
                } catch(InvalidDataException e) {
                    log.warn("Skipped invalid row: {}",e.getMessage());
                }
            }
            log.info("Loaded {} members",members.size());
        } catch(IOException | SecurityException e) {
            log.error("Cannot read file: "+fileName,e);
        } finally {
            log.info("Finished processing {}",fileName);
        }
        return members;
    }
}