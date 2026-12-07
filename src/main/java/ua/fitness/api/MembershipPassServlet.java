package ua.fitness.api;

import jakarta.servlet.http.*;
import ua.fitness.model.*;
import ua.fitness.repository.*;
import java.io.IOException;
import java.util.*;

public class MembershipPassServlet extends HttpServlet {
    private final MembershipPassRepository repo;
    private final CrudSupport<MembershipPass> crud;

    public MembershipPassServlet(MembershipPassRepository repo,JsonSupport json) {
        this.repo=repo;
        crud=new CrudSupport<>(repo,MembershipPass.class,json,this::collection,this::summary);
    }

    @Override
    protected void service(HttpServletRequest req,HttpServletResponse res) throws IOException {
        crud.service(req,res);
    }

    private List<MembershipPass> collection(HttpServletRequest req) {
        QuerySupport.check(req,"sort","order","name","type","minPrice","maxPrice","limit","offset");

        String sort=QuerySupport.text(req,"sort","identity");
        SortOrder order=QuerySupport.order(req);
        String name=QuerySupport.text(req,"name",null);
        String typeName=QuerySupport.text(req,"type",null);
        double min=QuerySupport.number(req,"minPrice",0);
        double max=QuerySupport.number(req,"maxPrice",Double.MAX_VALUE);

        if(min>max)
            throw new ApiException(400,"Invalid price range");

        MembershipType type=typeName==null?null:
                MembershipType.valueOf(typeName.toUpperCase(Locale.ROOT));

        Comparator<MembershipPass> comparator=switch(sort) {
            case "identity" -> Comparator.comparing(MembershipPass::passCode);
            case "price" -> Comparator.comparingDouble(MembershipPass::price);
            case "type" -> Comparator.comparing(MembershipPass::type);
            default -> throw new ApiException(400,"Unknown sorting field");
        };

        if(order==SortOrder.DESC)
            comparator=comparator.reversed();

        synchronized(repo) {
            Set<MembershipPass> filtered=new HashSet<>(type==null?
                    repo.findByPrice(min,max):repo.findByTypeAndPrice(type,min,max));

            if(name!=null)
                filtered.retainAll(repo.findByMemberName(name));

            List<MembershipPass> sorted=repo.findAllSorted(comparator).stream()
                    .filter(filtered::contains).toList();

            return QuerySupport.page(req,sorted);
        }
    }

    private Map<String,Object> summary() {
        synchronized(repo) {
            return Map.of("count",repo.findAll().size(),
                    "byType",repo.countByType(),"totalPrice",repo.totalPrice());
        }
    }
}