package ua.fitness.loader;

import ua.fitness.model.Trainer;
import ua.fitness.model.Specialty;
import ua.fitness.exception.InvalidDataException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TrainerLoader {
    private static final Logger log=LoggerFactory.getLogger(TrainerLoader.class);

    public static Trainer parseLine(String line,int lineNumber) throws InvalidDataException {
        String[] parts=line.split(",",-1);

        if(parts.length!=3)
            throw new InvalidDataException("Line "+lineNumber+": expected 3 fields, got "+parts.length);

        try {
            return new Trainer(parts[0].trim(),parts[1].trim(),
                    Specialty.valueOf(parts[2].trim().toUpperCase(Locale.ROOT)));
        } catch(IllegalArgumentException e) {
            throw new InvalidDataException("Line "+lineNumber+": "+e.getMessage(),e);
        }
    }

    public static List<Trainer> load(String fileName) {
        List<Trainer> trainers=new ArrayList<>();
        int lineNumber=1;

        try(BufferedReader reader=Files.newBufferedReader(Path.of(fileName),StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;

            while((line=reader.readLine())!=null) {
                lineNumber++;
                try {
                    Trainer trainer=parseLine(line,lineNumber);
                    trainers.add(trainer);
                    log.info("Created trainer: {}",trainer);
                } catch(InvalidDataException e) {
                    log.warn("Skipped invalid row: {}",e.getMessage());
                }
            }

            log.info("Loaded {} trainers",trainers.size());
        } catch(IOException | SecurityException e) {
            log.error("Cannot read file: "+fileName,e);
        } finally {
            log.info("Finished processing {}",fileName);
        }

        return trainers;
    }
}