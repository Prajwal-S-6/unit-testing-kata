package victor.testing.kata.diagnostic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;


import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static victor.testing.kata.diagnostic.ClientConfiguration.AckMode.NORMAL;


class DiagnosticTest {

    private final Diagnostic diagnostic = new Diagnostic();

    private Client client =  mock(Client.class);

    @BeforeEach
    public void init() {
        diagnostic.setTelemetryClient(client);
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenClientOnlineStatusIsFalse() {
        when(client.getOnlineStatus()).thenReturn(false);
        IllegalStateException illegalStateException = assertThrows(IllegalStateException.class, () -> diagnostic.checkTransmission(true));
        assertThat(illegalStateException.getMessage()).isEqualTo("Unable to connect.");
        verify(client, times(1)).disconnect(true);
    }

    @Test
    void shouldGetDiagnosticInfo() {
        when(client.getOnlineStatus()).thenReturn(true);
        when(client.getVersion()).thenReturn("6.6");
        when(client.receive()).thenReturn("someString");
        LocalDateTime localDateTime = LocalDateTime.parse("2025-09-23T19:33:06");
        LocalDateTime currentDateTime;

        try(MockedStatic<UUID> uuidMockedStatic = mockStatic(UUID.class)) {
            try(MockedStatic<LocalDateTime> localDateTimeMockedStatic = mockStatic(LocalDateTime.class)) {
                localDateTimeMockedStatic.when(LocalDateTime::now).thenReturn(localDateTime);
                currentDateTime = LocalDateTime.now();
                diagnostic.checkTransmission(true);

                ArgumentCaptor<ClientConfiguration> clientConfigurationArgumentCaptor = ArgumentCaptor.forClass(ClientConfiguration.class);
                verify(client).configure(clientConfigurationArgumentCaptor.capture());
                uuidMockedStatic.verify(UUID::randomUUID);
                ClientConfiguration capturedClientConfig = clientConfigurationArgumentCaptor.getValue();
                assertThat(capturedClientConfig.getSessionId()).startsWith("6.6-");
                assertThat(capturedClientConfig.getSessionStart()).isEqualTo(currentDateTime);
                assertThat(capturedClientConfig.getAckMode()).isEqualTo(NORMAL);
            }
        }

        ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);
        verify(client).send(argumentCaptor.capture());
        assertThat(argumentCaptor.getValue()).isEqualTo(Client.DIAGNOSTIC_MESSAGE);
        

        assertThat(diagnostic.getDiagnosticInfo()).isEqualTo("someString");
        verify(client, times(1)).receive();

    }
}