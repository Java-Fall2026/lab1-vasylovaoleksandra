package ua.fitness.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import jakarta.validation.Validator;
import ua.fitness.storage.*;
import java.io.IOException;
import java.util.*;

public class JsonSupport {
    private final Validator validator;
    private final ObjectMapper mapper=MapperFactory.create(DataFormat.JSON);

    public JsonSupport(Validator validator) {
        this.validator=validator;
    }

    public <T> T readValid(HttpServletRequest request,Class<T> type) throws IOException {
        String contentType=request.getContentType();
        if(contentType==null ||
                !contentType.split(";",2)[0].trim().equalsIgnoreCase("application/json"))
            throw new ApiException(415,"Очікується application/json");

        T item;
        try {
            item=mapper.readValue(request.getInputStream(),type);
        } catch(com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new ApiException(400,"Некоректний JSON");
        }

        if(item==null)
            throw new ApiException(400,"Тіло запиту не може бути null");

        List<String> violations=validator.validate(item).stream()
                .map(v->v.getPropertyPath()+": "+v.getMessage())
                .sorted().toList();

        if(!violations.isEmpty())
            throw new ApiException(400,"Помилка валідації",violations);

        return item;
    }

    public void write(HttpServletResponse response,int status,Object value) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getOutputStream().write(mapper.writeValueAsBytes(value));
    }
}