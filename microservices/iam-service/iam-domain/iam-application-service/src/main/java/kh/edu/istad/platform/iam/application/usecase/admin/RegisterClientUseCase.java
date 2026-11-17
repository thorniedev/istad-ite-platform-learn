package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.command.RegisterClientCommand;
import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegisterClientUseCase {

    private final ClientManagementPort clientManagementPort;

    public void execute(RegisterClientCommand command) {
        if (command.clientId() == null || command.clientId().isBlank()) {
            throw new IllegalArgumentException("Client ID is required");
        }
        if (clientManagementPort.findByClientId(command.clientId()).isPresent()) {
            throw new IllegalArgumentException("Client ID already exists: " + command.clientId());
        }
        clientManagementPort.registerClient(command);
    }
}