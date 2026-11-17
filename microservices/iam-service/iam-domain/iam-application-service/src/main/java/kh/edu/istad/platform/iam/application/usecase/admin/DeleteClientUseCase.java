package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteClientUseCase {

    private final ClientManagementPort clientManagementPort;

    public void execute(String clientId) {
        if ("admin-client".equalsIgnoreCase(clientId)) {
            throw new IllegalArgumentException("Standard admin-client cannot be deleted");
        }
        clientManagementPort.deleteClient(clientId);
    }
}