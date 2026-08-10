package com.test.northstarbe.shared;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.UUID;

@Component public class CorrelationIdFilter implements Filter {
    public static final String HEADER="X-Correlation-ID", ATTRIBUTE="correlationId";
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        String id=((HttpServletRequest)request).getHeader(HEADER); if(id==null || id.isBlank()) id="BILL-"+UUID.randomUUID();
        request.setAttribute(ATTRIBUTE,id); ((HttpServletResponse)response).setHeader(HEADER,id); chain.doFilter(request,response);
    }
}
