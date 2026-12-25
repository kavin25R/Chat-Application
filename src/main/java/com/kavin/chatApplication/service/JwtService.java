package com.kavin.chatApplication.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long expirationSeconds;
    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${app.jwt.issuer}") String issuer,
                      @Value("${app.jwt.access-token-ttl}") long expirationSeconds){
        this.jwtEncoder=jwtEncoder;
        this.issuer=issuer;
        this.expirationSeconds=expirationSeconds;
    }

    public String generateToken(String userPublicId){
        Instant now=Instant.now();
        JwtClaimsSet claims=JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(userPublicId)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .build();

        JwsHeader header=JwsHeader
                .with(MacAlgorithm.HS256)
                .build();
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header,claims)
        ).getTokenValue();
    }

    public long getExpirationSeconds(){
        return expirationSeconds;
    }
}
