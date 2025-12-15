package com.omnishop.msauth.feing;

import com.omnishop.common.user.PasswordValidationRequestDTO;
import com.omnishop.common.user.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserClient {

    private final WebClient webClient;

    public Mono<UserDTO> findByUserId(UUID userId){
        return webClient.get()
                .uri("http://localhost:8092/users//{id}",userId)
                .retrieve()
                .bodyToMono(UserDTO.class);
    }

    public Mono<UserDTO> findByDocumento(String numeroDocumento){
        return WebClient.create()
                .get()
                .uri("http://localhost:8092/users/document/{numeroDocumento}",numeroDocumento)
                .retrieve()
                .bodyToMono(UserDTO.class);
    }

    public Mono<Boolean> validatePassword(PasswordValidationRequestDTO req) {
        return WebClient.create("http://localhost:8092")
                .post()
                .uri("/users/validate-password")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(Boolean.class);
    }



}
