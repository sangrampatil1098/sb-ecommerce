package com.ecommerce.project.security;

import com.ecommerce.project.security.services.UserDetailsImpl;
import com.ecommerce.project.security.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    public static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        logger.debug("AuthTokenFilter called with URI : {}",request.getRequestURI());
        try{
            String jwtToken = parseToken(request);
            logger.debug("Jwt toke : {}",jwtToken);
            if(jwtToken != null && jwtUtils.validateJwtToken(jwtToken)){
                UserDetailsImpl userDetails = (UserDetailsImpl) userDetailsService.loadUserByUsername(jwtUtils.generateUsernameFromJWT(jwtToken));
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("Roles from jwt:  {} ", userDetails.getAuthorities());
            }
        }catch(Exception e){
            logger.error("Cannot set authentication : {}",e);
        }
        filterChain.doFilter(request,response);
    }

    private String parseToken(HttpServletRequest request) {
        String jwtFromCookies = jwtUtils.getJwtFromCookies(request);
        if(jwtFromCookies != null){
            return  jwtFromCookies;
        }

        String jwtFromHeaders = jwtUtils.getJwtFromHeader(request);
        if(jwtFromHeaders != null){
            return  jwtFromHeaders;
        }
        return  null;
    }
}
