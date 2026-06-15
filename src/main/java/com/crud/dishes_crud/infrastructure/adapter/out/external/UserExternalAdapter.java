package com.crud.dishes_crud.infrastructure.adapter.out.external;

import com.crud.dishes_crud.domain.exception.ExternalServiceUnavailableException;
import com.crud.dishes_crud.domain.port.out.UserExternalPort;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class UserExternalAdapter implements UserExternalPort {

    private final RestClient restClient;

    public UserExternalAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @Retry(name = "userService")
    public boolean existsById(Long userId) {
        try {
            Map<String, Boolean> response = restClient.get()
                    .uri("/api/users/{id}/exists", userId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Boolean>>() {});
            return response != null && Boolean.TRUE.equals(response.get("exists"));
        } catch (ExternalServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException(e);
        }
    }
}
