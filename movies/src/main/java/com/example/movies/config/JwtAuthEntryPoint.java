package   com.example.movies.config;    

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse; 
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;    
       

import java.io.IOException;

@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    
    public void commence(HttpServletRequest req, HttpServletResponse res,
                         org.springframework.security.core.AuthenticationException e) throws IOException {
        res.setContentType("application/json");
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        String body = """
        {"timestamp":"%s","status":401,"error":"Unauthorized","path":"%s","message":"Auth required or token invalid"}
        """.formatted(java.time.OffsetDateTime.now(), req.getRequestURI());
        res.getWriter().write(body);
    }

}