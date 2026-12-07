package ua.fitness.api;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestLoggingFilter implements Filter {
    private static final Logger log=LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletRequest req=(HttpServletRequest)request;
        HttpServletResponse res=(HttpServletResponse)response;
        long start=System.nanoTime();

        try {
            chain.doFilter(request,response);
        } finally {
            long duration=(System.nanoTime()-start)/1000000;
            int status=res.getStatus();

            if(status>=500)
                log.error("{} {} {} {} ms",req.getMethod(),req.getRequestURI(),status,duration);
            else if(status>=400)
                log.warn("{} {} {} {} ms",req.getMethod(),req.getRequestURI(),status,duration);
            else
                log.info("{} {} {} {} ms",req.getMethod(),req.getRequestURI(),status,duration);
        }
    }
}