package ua.fitness;

import ua.fitness.api.ApiServer;
import ua.fitness.repository.*;
import ua.fitness.storage.*;
import jakarta.validation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ApiIntegrationTest {
    private ValidatorFactory factory;
    private ApiServer server;
    private String base;
    private final HttpClient client=HttpClient.newHttpClient();
    private final ObjectMapper mapper=MapperFactory.create(DataFormat.JSON);

    @BeforeEach
    void setup() throws Exception {
        factory=Validation.buildDefaultValidatorFactory();

        server=new ApiServer(0,new MemberRepository(),
                new MembershipPassRepository(),factory.getValidator());

        server.start();
        base="http://127.0.0.1:"+server.port();
    }

    @AfterEach
    void close() throws Exception {
        try {
            if(server!=null) server.stop();
        } finally {
            if(factory!=null) factory.close();
        }
    }

    private String member(String id,String name) {
        return """
                {"taxId":"%s","fullName":"%s","birthDate":"2000-05-15"}
                """.formatted(id,name);
    }

    private String pass(String id,double price,String end) {
        return """
                {
                  "passCode":"%s",
                  "member":%s,
                  "type":"PREMIUM",
                  "startDate":"2026-12-01",
                  "endDate":"%s",
                  "price":%s
                }
                """.formatted(id,member("10001","Anna Smith"),end,price);
    }

    private HttpRequest request(String method,String path,String body,String type) {
        HttpRequest.Builder builder=HttpRequest.newBuilder(URI.create(base+path))
                .timeout(Duration.ofSeconds(10));

        if(type!=null)
            builder.header("Content-Type",type);

        return builder.method(method,body==null?
                HttpRequest.BodyPublishers.noBody():
                HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private HttpResponse<String> send(String method,String path,String body,String type)
            throws Exception {
        return client.send(request(method,path,body,type),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path,String body) throws Exception {
        return send("POST",path,body,"application/json");
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET",path,null,null);
    }

    @Test
    void memberCrud() throws Exception {
        var created=post("/api/members",member("10001","Anna"));
        assertEquals(201,created.statusCode());
        assertEquals("/api/members/10001",
                created.headers().firstValue("Location").orElseThrow());

        assertEquals(200,get("/api/members/10001").statusCode());

        var updated=send("PUT","/api/members/10001",
                member("10001","Kate"),"application/json");

        assertEquals(200,updated.statusCode());
        assertTrue(get("/api/members/10001").body().contains("Kate"));

        var deleted=send("DELETE","/api/members/10001",null,null);
        assertEquals(204,deleted.statusCode());
        assertEquals("",deleted.body());
        assertEquals(404,get("/api/members/10001").statusCode());
    }

    @Test
    void passCrud() throws Exception {
        assertEquals(201,post("/api/passes",
                pass("P01",1500,"2026-12-31")).statusCode());

        assertEquals(200,get("/api/passes/P01").statusCode());

        var updated=send("PUT","/api/passes/P01",
                pass("P01",1800,"2026-12-31"),"application/json");

        assertEquals(200,updated.statusCode());
        assertEquals(1800.0,mapper.readTree(
                get("/api/passes/P01").body()).get("price").asDouble());

        assertEquals(204,send("DELETE","/api/passes/P01",null,null).statusCode());
        assertEquals(404,get("/api/passes/P01").statusCode());
    }

    @Test
    void invalidMember() throws Exception {
        var response=post("/api/members",
                """
                {"taxId":"","fullName":"","birthDate":"2020-01-01"}
                """);

        assertEquals(400,response.statusCode());
        assertTrue(mapper.readTree(response.body()).get("violations").size()>=3);
    }

    @Test
    void invalidPassDates() throws Exception {
        var response=post("/api/passes",pass("P01",1500,"2026-11-01"));
        assertEquals(400,response.statusCode());
        assertTrue(response.body().contains("endDate"));
    }

    @Test
    void duplicate() throws Exception {
        String body=member("10001","Anna");
        assertEquals(201,post("/api/members",body).statusCode());
        assertEquals(409,post("/api/members",body).statusCode());
    }

    @Test
    void brokenJson() throws Exception {
        assertEquals(400,post("/api/members","{").statusCode());
    }

    @Test
    void wrongContentType() throws Exception {
        assertEquals(415,send("POST","/api/members",
                member("10001","Anna"),"text/plain").statusCode());
    }

    @Test
    void methodNotAllowed() throws Exception {
        assertEquals(405,send("PATCH","/api/members",null,null).statusCode());
    }

    @Test
    void memberFilteringAndSorting() throws Exception {
        post("/api/members",member("10001","Anna Smith"));
        post("/api/members",member("10002","Anna Green"));
        post("/api/members",member("10003","Kate Brown"));

        var result=get("/api/members?name=Anna&from=1990-01-01&sort=name&order=DESC&limit=1&offset=0");

        assertEquals(200,result.statusCode());
        var rows=mapper.readTree(result.body());
        assertEquals(1,rows.size());
        assertEquals("Anna Smith",rows.get(0).get("fullName").asText());
    }

    @Test
    void passFilteringAndSorting() throws Exception {
        post("/api/passes",pass("P01",1500,"2026-12-31"));
        post("/api/passes",pass("P02",1800,"2026-12-31"));
        post("/api/passes",pass("P03",500,"2026-12-31"));

        var result=get("/api/passes?type=PREMIUM&minPrice=1000&sort=price&order=DESC");

        assertEquals(200,result.statusCode());
        var rows=mapper.readTree(result.body());
        assertEquals(2,rows.size());
        assertEquals("P02",rows.get(0).get("passCode").asText());
    }

    @Test
    void cyrillic() throws Exception {
        assertEquals(201,post("/api/members",
                member("10001","Олена Коваль")).statusCode());

        var result=get("/api/members/10001");

        assertEquals("Олена Коваль",
                mapper.readTree(result.body()).get("fullName").asText());

        assertTrue(result.headers().firstValue("Content-Type")
                .orElseThrow().toLowerCase(Locale.ROOT).contains("utf-8"));
    }

    @Test
    void parallelPosts() throws Exception {
        String body=member("10001","Anna");

        var first=client.sendAsync(
                request("POST","/api/members",body,"application/json"),
                HttpResponse.BodyHandlers.ofString());

        var second=client.sendAsync(
                request("POST","/api/members",body,"application/json"),
                HttpResponse.BodyHandlers.ofString());

        List<Integer> statuses=new ArrayList<>(
                List.of(first.get().statusCode(),second.get().statusCode()));

        Collections.sort(statuses);
        assertEquals(List.of(201,409),statuses);
        assertEquals(1,mapper.readTree(get("/api/members").body()).size());
    }

    @Test
    void unknownField() throws Exception {
        String body="""
                {"taxId":"10001","fullName":"Anna",
                "birthDate":"2000-05-15","unknown":123}
                """;

        assertEquals(400,post("/api/members",body).statusCode());
    }

    @Test
    void unknownParameter() throws Exception {
        assertEquals(400,get("/api/members?unknown=1").statusCode());
    }

    @Test
    void identityMismatch() throws Exception {
        post("/api/members",member("10001","Anna"));

        assertEquals(400,send("PUT","/api/members/10001",
                member("10002","Kate"),"application/json").statusCode());
    }

    @Test
    void missingObject() throws Exception {
        assertEquals(404,get("/api/members/99999").statusCode());
    }

    @Test
    void summary() throws Exception {
        post("/api/passes",pass("P01",1500,"2026-12-31"));
        post("/api/passes",pass("P02",1000,"2026-12-31"));

        var result=get("/api/passes/summary");
        assertEquals(200,result.statusCode());
        assertEquals(2500.0,mapper.readTree(result.body()).get("totalPrice").asDouble());
        assertEquals(200,get("/api/members/summary").statusCode());
    }

    @Test
    void invalidPagination() throws Exception {
        assertEquals(400,get("/api/members?limit=-1").statusCode());
        assertEquals(400,get("/api/members?offset=abc").statusCode());
    }
}