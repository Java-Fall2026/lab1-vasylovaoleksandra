package ua.fitness.repository;

import ua.fitness.model.*;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MembershipPassRepository extends GenericRepository<MembershipPass> {
    private static final Logger log=LoggerFactory.getLogger(MembershipPassRepository.class);

    public MembershipPassRepository() {
        super(MembershipPass::passCode);
    }

    public List<MembershipPass> sortByPrice() {
        return findAllSorted((a,b)->Double.compare(a.price(),b.price()),"Price");
    }

    public List<MembershipPass> sortByTypeAndPrice() {
        return findAllSorted(Comparator.comparing(MembershipPass::type)
                .thenComparing(Comparator.comparingDouble(MembershipPass::price).reversed())
                .thenComparing(MembershipPass::passCode),"Type and descending price");
    }

    public List<MembershipPass> findByMemberName(String name) {
        List<MembershipPass> result=stream()
                .filter(p->p.member().fullName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList();
        logSearch("Member name "+name,result.size());
        return result;
    }

    public List<MembershipPass> findByPrice(double min,double max) {
        List<MembershipPass> result=stream()
                .filter(p->p.price()>=min && p.price()<=max)
                .toList();
        logSearch("Price "+min+" - "+max,result.size());
        return result;
    }

    public List<MembershipPass> findByTypeAndPrice(MembershipType type,double min,double max) {
        List<MembershipPass> result=stream()
                .filter(p->p.type()==type)
                .filter(p->p.price()>=min && p.price()<=max)
                .toList();
        logSearch("Type "+type+" and price "+min+" - "+max,result.size());
        return result;
    }

    public Map<MembershipType,List<MembershipPass>> groupByType() {
        Map<MembershipType,List<MembershipPass>> result=stream()
                .collect(Collectors.groupingBy(MembershipPass::type));
        log.info("Grouped passes by type: {} groups",result.size());
        return result;
    }

    public Map<MembershipType,Long> countByType() {
        Map<MembershipType,Long> result=stream()
                .collect(Collectors.groupingBy(MembershipPass::type,Collectors.counting()));
        log.info("Counted passes by type: {} groups",result.size());
        return result;
    }

    public double totalPrice() {
        double result=stream().mapToDouble(MembershipPass::price).sum();
        log.info("Total price: {}",result);
        return result;
    }
}
