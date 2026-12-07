package ua.fitness.api;

import jakarta.servlet.http.*;
import ua.fitness.repository.GenericRepository;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.*;

public class CrudSupport<T> {
    private final GenericRepository<T> repo;
    private final Class<T> type;
    private final JsonSupport json;
    private final Function<HttpServletRequest,List<T>> collection;
    private final Supplier<?> summary;

    public CrudSupport(GenericRepository<T> repo,Class<T> type,
                       JsonSupport json,Function<HttpServletRequest,List<T>> collection,
                       Supplier<?> summary) {
        this.repo=repo;
        this.type=type;
        this.json=json;
        this.collection=collection;
        this.summary=summary;
    }

    public void service(HttpServletRequest req,HttpServletResponse res) throws IOException {
        String path=req.getPathInfo();
        String id=null;

        if(path!=null && !path.equals("/")) {
            id=path.substring(1);
            if(id.contains("/"))
                throw new ApiException(404,"Unknown route");
        }

        if("summary".equals(id)) {
            if(!req.getMethod().equals("GET")) {
                res.setHeader("Allow","GET");
                throw new ApiException(405,"Method not allowed");
            }
            QuerySupport.check(req);
            json.write(res,200,summary.get());
            return;
        }

        switch(req.getMethod()) {
            case "GET" -> {
                if(id==null)
                    json.write(res,200,collection.apply(req));
                else {
                    QuerySupport.check(req);
                    json.write(res,200,repo.findByIdentity(id)
                            .orElseThrow(()->new ApiException(404,"Object not found")));
                }
            }
            case "POST" -> {
                if(id!=null) throw methodNotAllowed(res,false);
                QuerySupport.check(req);
                T item=json.readValid(req,type);
                String identity=repo.identityOf(item);
                checkIdentity(identity);

                if(!repo.add(item))
                    throw new ApiException(409,"Duplicate identity");

                String encoded=URLEncoder.encode(identity,StandardCharsets.UTF_8)
                        .replace("+","%20");
                res.setHeader("Location",req.getServletPath()+"/"+encoded);
                json.write(res,201,item);
            }
            case "PUT" -> {
                if(id==null) throw methodNotAllowed(res,true);
                QuerySupport.check(req);
                T item=json.readValid(req,type);

                if(!id.equals(repo.identityOf(item)))
                    throw new ApiException(400,"Identity mismatch");

                if(!repo.replace(item))
                    throw new ApiException(404,"Object not found");

                json.write(res,200,item);
            }
            case "DELETE" -> {
                if(id==null) throw methodNotAllowed(res,true);
                QuerySupport.check(req);

                if(!repo.removeByIdentity(id))
                    throw new ApiException(404,"Object not found");

                res.setStatus(204);
            }
            default -> throw methodNotAllowed(res,id==null);
        }
    }

    private void checkIdentity(String id) {
        if(id.contains("/") || id.contains("\\") || id.equals("summary")
                || id.equals(".") || id.equals(".."))
            throw new ApiException(400,"Invalid identity");
    }

    private ApiException methodNotAllowed(HttpServletResponse res,boolean collection) {
        res.setHeader("Allow",collection?"GET, POST":"GET, PUT, DELETE");
        return new ApiException(405,"Method not allowed");
    }
}