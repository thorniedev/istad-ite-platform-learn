package kh.edu.istad.platform.iam.application.port.out;

import kh.edu.istad.platform.iam.application.dto.command.RegisterClientCommand;
import kh.edu.istad.platform.iam.application.dto.command.UpdateClientCommand;
import kh.edu.istad.platform.iam.application.dto.result.ClientDetailResult;
import kh.edu.istad.platform.iam.application.dto.result.ClientSummaryResult;

import java.util.List;
import java.util.Optional;

public interface ClientManagementPort {

    List<ClientSummaryResult> findAllClients();
    Optional<ClientSummaryResult> findByClientId(String clientId);
    Optional<ClientDetailResult> findDetailByClientId(String clientId);
    void registerClient(RegisterClientCommand command);
    void updateClient(UpdateClientCommand command);
    String regenerateClientSecret(String clientId);
    void deleteClient(String clientId);
    long countClients();

}