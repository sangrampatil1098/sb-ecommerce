package com.ecommerce.project.security;


import com.ecommerce.project.security.services.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${spring.app.jwtExpirationMS}")
    private int jwtexpirationMS;

    @Value("${spring.app.jwtSecrete}")
    private String jwtSecreteKey;

    @Value("${spring.app.jwtCookieName}")
    private String jwtCookie;

    public String getJwtFromCookies(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request, jwtCookie);
        if(cookie != null){
            return  cookie.getValue();
        }else{
            return  null;
        }
    }

    public ResponseCookie generateJwtCookie(UserDetailsImpl userDetails){
        String jwt = generateTokenFromUsername(userDetails.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie, jwt)
                .path("/")                 // VERY IMPORTANT
                .maxAge(24 * 60 * 60)
                .httpOnly(true)            // REQUIRED
                .secure(true)              // REQUIRED (HTTPS)
                .sameSite("None")          // REQUIRED (cross-site)
                .build();
        return  cookie;
    }

    public ResponseCookie getCleanJwtCookie(){
        ResponseCookie cookie = ResponseCookie.from(jwtCookie, null).path("/api").build();
        return  cookie;
    }

    public  String getJwtFromHeader(HttpServletRequest request){

        String bearerToken = request.getHeader("Authorization");

        logger.debug("Authorization token : " + bearerToken);

        if(bearerToken != null && bearerToken.startsWith("Bearer")){
            return  bearerToken.substring(7);
        }

        return null;
    }


    public String generateTokenFromUsername(String userName){
        return Jwts.builder()
                .subject(userName)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + jwtexpirationMS))
                .signWith(key())
                .compact();
    }


//
//    public String generateTokenFromUsername(UserDetails userDetails){
//        String userName = userDetails.getUsername();
//        return Jwts.builder()
//                .subject(userName)
//                .issuedAt(new Date())
//                .expiration(new Date(new Date().getTime() + jwtexpirationMS))
//                .signWith(key())
//                .compact();
//    }

    public String generateUsernameFromJWT(String token){
        return  Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecreteKey));
    }

    public boolean validateJwtToken(String token){
        try{
            Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(token);
            return  true;
        }catch (MalformedJwtException e){
            System.out.println("JWT token has been malformed : "+ e.getMessage());
        }catch (ExpiredJwtException e){
            System.out.println("JWT token has been expired : "+ e.getMessage());
        }catch (IllegalArgumentException e){
            System.out.println("JWT clain is empty : "+ e.getMessage());
        }catch (UnsupportedJwtException e){
            System.out.println("JWT token is unsupportted : " + e.getMessage());
        }
        return  false;
    }
}
