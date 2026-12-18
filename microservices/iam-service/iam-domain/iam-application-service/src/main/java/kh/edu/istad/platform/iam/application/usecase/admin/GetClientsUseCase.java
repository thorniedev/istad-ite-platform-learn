package kh.edu.istad.platform.iam.application.usecase.admin;

import kh.edu.istad.platform.iam.application.dto.result.ClientSummaryResult;
import kh.edu.istad.platform.iam.application.port.out.ClientManagementPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetClientsUseCase {

    private final ClientManagementPort clientManagementPort;

    public List<ClientSummaryResult> execute() {
        return clientManagementPort.findAllClients();
    }
}