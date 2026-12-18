package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegenerateClientSecretUseCase {

    private final ClientManagementPort clientManagementPort;

    public String execute(String clientId) {
        return clientManagementPort.regenerateClientSecret(clientId);
    }

}