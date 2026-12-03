package org.dolvem.insurguard.Services.Implentations;

import org.dolvem.insurguard.Services.implementation.TotpServiceImpl;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ToptpServiceImplTest {
    private static final String RFC_SECRET =
            "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";

    @Test
    void verifyAt59Seconds() {
        TotpServiceImpl service = createServiceAt(59);
        assertTrue(service.verifyTotpCode("287082", RFC_SECRET));
    }

    @Test
    void verifyAt1111111109Seconds() {
        TotpServiceImpl service = createServiceAt(1_111_111_109L);
        assertTrue(service.verifyTotpCode("081804", RFC_SECRET));
    }

    @Test
    void verifyAt1111111111Seconds() {
        TotpServiceImpl service = createServiceAt(1_111_111_111L);
        assertTrue(service.verifyTotpCode("050471", RFC_SECRET));
    }

    @Test
    void verifyAt123456789Seconds() {
        TotpServiceImpl service = createServiceAt(1_234_567_890L);
        assertTrue(service.verifyTotpCode("005924", RFC_SECRET));
    }

    @Test
    void verifyAtYear2033() {
        TotpServiceImpl service = createServiceAt(2_000_000_000L);
        assertTrue(service.verifyTotpCode("279037", RFC_SECRET));
    }

    @Test
    void verifyAtYear2603() {
        TotpServiceImpl service = createServiceAt(20_000_000_000L);
        assertTrue(service.verifyTotpCode("353130", RFC_SECRET));
    }

    @Test
    void rejectWrongCode() {
        TotpServiceImpl service = createServiceAt(59);
        assertFalse(service.verifyTotpCode("123456", RFC_SECRET));
    }

    @Test
    void rejectShortCode() {
        TotpServiceImpl service = createServiceAt(59);
        assertFalse(service.verifyTotpCode("28708", RFC_SECRET));
    }

    @Test
    void rejectLongCode() {
        TotpServiceImpl service = createServiceAt(59);
        assertFalse(service.verifyTotpCode("2870821", RFC_SECRET));
    }

    @Test
    void rejectNonNumericCode() {
        TotpServiceImpl service = createServiceAt(59);
        assertFalse(service.verifyTotpCode("28708a", RFC_SECRET));
    }

    @Test
    void rejectNullOrBlankCode() {
        TotpServiceImpl service = createServiceAt(59);
        assertFalse(service.verifyTotpCode(null, RFC_SECRET));
        assertFalse(service.verifyTotpCode("", RFC_SECRET));
        assertFalse(service.verifyTotpCode("   ", RFC_SECRET));
    }

    private TotpServiceImpl createServiceAt(long epochSeconds) {
        Clock fixedClock = Clock.fixed(Instant.ofEpochSecond(epochSeconds), ZoneOffset.UTC);
        return new TotpServiceImpl(fixedClock);
    }

}
