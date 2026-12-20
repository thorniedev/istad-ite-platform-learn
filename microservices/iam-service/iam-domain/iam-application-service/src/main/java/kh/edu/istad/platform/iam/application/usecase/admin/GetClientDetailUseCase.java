package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.ClientDetailResult;
import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetClientDetailUseCase {

    private final ClientManagementPort clientManagementPort;

    public ClientDetailResult execute(String clientId) {
        return clientManagementPort.findDetailByClientId(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + clientId));
    }
}