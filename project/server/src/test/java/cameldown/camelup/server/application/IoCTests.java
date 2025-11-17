package cameldown.camelup.server.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IoCTest {

    private IoC ioC;

    @BeforeEach
    void setUp() {
        ioC = IoC.getInstance();
    }

    @Test
    void singletonInstance() {
        IoC firstInstance = IoC.getInstance();
        IoC secondInstance = IoC.getInstance();
        assertSame(firstInstance, secondInstance);
    }

    @Test
    void autoAdminClientInitialization() {
        assertNotNull(ioC.autoAdminClient);
    }

    @Test
    void serverInitialization() {
        assertNotNull(ioC.server);
    }

}
