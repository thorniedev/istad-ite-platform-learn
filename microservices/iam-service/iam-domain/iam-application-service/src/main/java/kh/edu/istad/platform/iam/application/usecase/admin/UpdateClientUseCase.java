package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.command.UpdateClientCommand;
import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateClientUseCase {

    private final ClientManagementPort clientManagementPort;

    public void execute(UpdateClientCommand command) {
        clientManagementPort.updateClient(command);
    }

}