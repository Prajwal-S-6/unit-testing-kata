package victor.testing.kata.diagnostic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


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

}