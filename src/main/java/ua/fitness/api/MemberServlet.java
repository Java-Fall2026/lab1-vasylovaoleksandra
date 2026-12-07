package ua.fitness.api;

import jakarta.servlet.http.*;
import ua.fitness.model.Member;
import ua.fitness.repository.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MemberServlet extends HttpServlet {
    private final MemberRepository repo;
    private final CrudSupport<Member> crud;

    public MemberServlet(MemberRepository repo,JsonSupport json) {
        this.repo=repo;
        crud=new CrudSupport<>(repo,Member.class,json,this::collection,this::summary);
    }

    @Override
    protected void service(HttpServletRequest req,HttpServletResponse res) throws IOException {
        crud.service(req,res);
    }

    private List<Member> collection(HttpServletRequest req) {
        QuerySupport.check(req,"sort","order","name","from","to","limit","offset");

        String sort=QuerySupport.text(req,"sort","identity");
        SortOrder order=QuerySupport.order(req);
        String name=QuerySupport.text(req,"name",null);
        LocalDate from=QuerySupport.date(req,"from",LocalDate.MIN);
        LocalDate to=QuerySupport.date(req,"to",LocalDate.MAX);

        if(from.isAfter(to))
            throw new ApiException(400,"Invalid date range");

        Comparator<Member> comparator=switch(sort) {
            case "identity" -> Comparator.comparing(Member::taxId);
            case "name" -> Comparator.comparing(Member::fullName);
            case "birthDate" -> Comparator.comparing(Member::birthDate);
            default -> throw new ApiException(400,"Unknown sorting field");
        };

        if(order==SortOrder.DESC)
            comparator=comparator.reversed();

        synchronized(repo) {
            Set<Member> filtered=new HashSet<>(name==null?
                    repo.findByBirthDate(from,to):repo.findByNameAndDate(name,from,to));

            List<Member> sorted=repo.findAllSorted(comparator).stream()
                    .filter(filtered::contains).toList();

            return QuerySupport.page(req,sorted);
        }
    }

    private Map<String,Object> summary() {
        synchronized(repo) {
            return Map.of(
                    "count",repo.findAll().size(),
                    "byBirthYear",repo.stream().collect(
                            Collectors.groupingBy(m->m.birthDate().getYear(),Collectors.counting())),
                    "uniqueNames",repo.uniqueNames(Integer.MAX_VALUE)
            );
        }
    }
}