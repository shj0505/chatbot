package app.recycle.core.service;

import app.recycle.core.entity.ApiClient;
import app.recycle.core.repository.ApiClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiClientService {

    private final ApiClientRepository apiClientRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public Optional<ApiClient> findByClientId(String clientId) {
        return apiClientRepository.findByClientId(clientId);
    }

    public Optional<ApiClient> findActiveClient(String clientId) {
        return apiClientRepository.findByClientIdAndStatus(clientId, "ACTIVE");
    }

    public List<ApiClient> findAllActive() {
        return apiClientRepository.findByStatus("ACTIVE");
    }

    public boolean validateCredentials(String clientId, String clientSecret) {
        return apiClientRepository.findByClientIdAndStatus(clientId, "ACTIVE")
                .map(client -> passwordEncoder.matches(clientSecret, client.getClientSecret()))
                .orElse(false);
    }

    @Transactional
    public ApiClient create(String clientId, String clientSecret, String name, String description, String roles) {
        if (apiClientRepository.existsByClientId(clientId)) {
            throw new IllegalArgumentException("이미 존재하는 Client ID입니다: " + clientId);
        }

        ApiClient client = new ApiClient();
        client.setId(UUID.randomUUID().toString());
        client.setClientId(clientId);
        client.setClientSecret(passwordEncoder.encode(clientSecret));
        client.setName(name);
        client.setDescription(description);
        client.setRoles(roles);
        client.setStatus("ACTIVE");

        return apiClientRepository.save(client);
    }

    @Transactional
    public void updateLastAccess(String clientId) {
        apiClientRepository.updateLastAccessAt(clientId, LocalDateTime.now());
    }

    @Transactional
    public void updateStatus(String id, String status) {
        apiClientRepository.updateStatus(id, status);
    }

    @Transactional
    public void block(String id) {
        apiClientRepository.updateStatus(id, "BLOCKED");
    }

    @Transactional
    public void activate(String id) {
        apiClientRepository.updateStatus(id, "ACTIVE");
    }
}
