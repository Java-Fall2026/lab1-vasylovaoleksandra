package ua.fitness.api;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.*;
import jakarta.validation.Validator;
import org.eclipse.jetty.server.*;
import org.eclipse.jetty.ee10.servlet.*;
import ua.fitness.repository.*;
import java.util.EnumSet;

public class ApiServer {
    private final Server server;
    private final ServerConnector connector;

    public ApiServer(int port,MemberRepository members,
                     MembershipPassRepository passes,Validator validator) {
        server=new Server();
        connector=new ServerConnector(server);
        connector.setHost("127.0.0.1");
        connector.setPort(port);
        server.addConnector(connector);

        JsonSupport json=new JsonSupport(validator);
        ServletContextHandler context=new ServletContextHandler();
        context.setContextPath("/");

        context.addFilter(new FilterHolder(new RequestLoggingFilter()),
                "/*",EnumSet.of(DispatcherType.REQUEST));

        context.addFilter(new FilterHolder(new ErrorHandlingFilter(json)),
                "/*",EnumSet.of(DispatcherType.REQUEST));

        context.addServlet(new ServletHolder(new MemberServlet(members,json)),
                "/api/members/*");

        context.addServlet(new ServletHolder(new MembershipPassServlet(passes,json)),
                "/api/passes/*");

        context.addServlet(new ServletHolder(new HttpServlet() {
            @Override
            protected void service(HttpServletRequest req,HttpServletResponse res) {
                throw new ApiException(404,"Unknown route");
            }
        }),"/");

        server.setHandler(context);
    }

    public void start() throws Exception {
        server.start();
    }

    public void stop() throws Exception {
        server.stop();
    }

    public int port() {
        return connector.getLocalPort();
    }
}