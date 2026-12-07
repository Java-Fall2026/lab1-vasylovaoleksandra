package ua.fitness.api;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErrorHandlingFilter implements Filter {
    private static final Logger log=LoggerFactory.getLogger(ErrorHandlingFilter.class);
    private final JsonSupport json;

    public ErrorHandlingFilter(JsonSupport json) {
        this.json=json;
    }

    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletResponse res=(HttpServletResponse)response;

        try {
            chain.doFilter(request,response);
        } catch(ApiException e) {
            if(res.isCommitted()) throw e;
            res.resetBuffer();
            json.write(res,e.status(),new ApiError(e.status(),e.getMessage(),e.violations()));
        } catch(IllegalArgumentException e) {
            if(res.isCommitted()) throw e;
            res.resetBuffer();
            json.write(res,400,new ApiError(400,"Некоректні параметри або дані",List.of()));
        } catch(Exception e) {
            log.error("Internal server error",e);
            if(res.isCommitted()) throw new ServletException(e);
            res.resetBuffer();
            json.write(res,500,new ApiError(500,"Внутрішня помилка сервера",List.of()));
        }
    }
}