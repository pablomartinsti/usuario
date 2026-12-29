package com.pablo.usuario.infrastructure.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // Construtor para injeção de dependências
    public JwtRequestFilter(JwtUtil jwtUtil,
            UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        // Obtém o cabeçalho Authorization
        final String authorizationHeader = request.getHeader("Authorization");

        // Verifica se existe um token Bearer
        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {

            try {
                // Extrai o token JWT
                final String token = authorizationHeader.substring(7);

                // Extrai o nome do usuário
                final String username = jwtUtil.extractUsername(token);

                // Verifica se o usuário ainda não está autenticado
                if (username != null
                        && SecurityContextHolder.getContext()
                                .getAuthentication() == null) {

                    // Carrega o usuário cadastrado
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // Valida o token com o usuário cadastrado
                    if (jwtUtil.validateToken(
                            token, userDetails.getUsername())) {

                        // Cria a autenticação
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                        // Registra a autenticação no contexto de segurança
                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);
                    } else {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        return;
                    }
                }

            } catch (JwtException | IllegalArgumentException
                    | UsernameNotFoundException e) {

                // Limpa o contexto de segurança
                SecurityContextHolder.clearContext();

                // Retorna HTTP 401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        // Continua a cadeia de filtros
        chain.doFilter(request, response);
    }
}