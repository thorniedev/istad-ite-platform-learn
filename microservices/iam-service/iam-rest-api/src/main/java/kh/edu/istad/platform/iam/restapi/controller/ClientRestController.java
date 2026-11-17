package kh.edu.istad.platform.iam.restapi.controller;

import jakarta.validation.Valid;
import kh.edu.istad.platform.iam.application.dto.command.RegisterClientCommand;
import kh.edu.istad.platform.iam.application.dto.command.UpdateClientCommand;
import kh.edu.istad.platform.iam.application.dto.result.ClientDetailResult;
import kh.edu.istad.platform.iam.application.usecase.admin.*;
import kh.edu.istad.platform.iam.restapi.dto.ClientResponse;
import kh.edu.istad.platform.iam.restapi.dto.RegisterClientRequest;
import kh.edu.istad.platform.iam.restapi.dto.UpdateClientRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ClientRestController {

    private final GetClientsUseCase getClientsUseCase;
    private final GetClientDetailUseCase getClientDetailUseCase;
    private final RegisterClientUseCase registerClientUseCase;
    private final UpdateClientUseCase updateClientUseCase;
    private final RegenerateClientSecretUseCase regenerateClientSecretUseCase;
    private final DeleteClientUseCase deleteClientUseCase;

    @GetMapping
    public List<ClientResponse> getClients() {
        return getClientsUseCase.execute().stream()
                .map(c -> new ClientResponse(
                        c.id(),
                        c.clientId(),
                        c.clientName(),
                        c.clientType(),
                        c.logoUrl(),
                        c.grantTypes(),
                        c.redirectUris(),
                        c.redirectUris().isEmpty() ? "" : c.redirectUris().iterator().next(),
                        c.postLogoutRedirectUris(),
                        c.scopes(),
                        c.clientIdIssuedAt()
                ))
                .toList();
    }

    @GetMapping("/{clientId}")
    public ClientDetailResult getClientDetail(@PathVariable("clientId") String clientId) {
        return getClientDetailUseCase.execute(clientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registerClient(@Valid @RequestBody RegisterClientRequest request) {
        RegisterClientCommand command = new RegisterClientCommand(
                request.clientId(),
                request.clientName(),
                request.clientSecret(),
                request.clientType(),
                request.logoUrl(),
                request.grantTypes(),
                request.redirectUris(),
                request.postLogoutRedirectUris(),
                request.scopes(),
                request.requireConsent()
        );
        registerClientUseCase.execute(command);
    }

    @PutMapping("/{clientId}")
    public void updateClient(
            @PathVariable("clientId") String clientId,
            @Valid @RequestBody UpdateClientRequest request
    ) {
        UpdateClientCommand command = new UpdateClientCommand(
                clientId,
                request.clientName(),
                request.logoUrl(),
                request.grantTypes(),
                request.redirectUris(),
                request.postLogoutRedirectUris(),
                request.scopes(),
                request.accessTokenTtlMinutes(),
                request.refreshTokenTtlDays(),
                request.reuseRefreshTokens(),
                request.requirePkce(),
                request.requireConsent()
        );
        updateClientUseCase.execute(command);
    }

    @PostMapping("/{clientId}/secret")
    public Map<String, String> regenerateClientSecret(@PathVariable("clientId") String clientId) {
        String newSecret = regenerateClientSecretUseCase.execute(clientId);
        return Map.of("clientId", clientId, "clientSecret", newSecret);
    }

    @DeleteMapping("/{clientId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(@PathVariable("clientId") String clientId) {
        deleteClientUseCase.execute(clientId);
    }
}