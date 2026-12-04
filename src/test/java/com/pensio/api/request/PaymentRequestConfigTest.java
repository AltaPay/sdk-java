package com.pensio.api.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PaymentRequestConfigTest {

    @Test
    void defaultValuesAreNull() {
        PaymentRequestConfig config = new PaymentRequestConfig();

        assertNull(config.getCallbackForm());
        assertNull(config.getCallbackOk());
        assertNull(config.getCallbackFail());
        assertNull(config.getCallbackRedirect());
        assertNull(config.getCallbackOpen());
        assertNull(config.getCallbackNotification());
        assertNull(config.getCallbackVerifyOrder());
        assertNull(config.getFraudService());
        assertNull(config.getAccountOffer());
        assertNull(config.getProfileGroup());
        assertNull(config.getProfileId());
        assertNull(config.getInstrumentId());
    }

    @Test
    void profileGroupProfileIdAndInstrumentIdCanBeSetAndRetrieved() {
        PaymentRequestConfig config = new PaymentRequestConfig();

        PaymentRequestConfig returned1 = config.setProfileGroup("my_profile_group");
        assertSame(config, returned1);
        assertEquals("my_profile_group", config.getProfileGroup());

        PaymentRequestConfig returned2 = config.setProfileId("my_profile_id");
        assertSame(config, returned2);
        assertEquals("my_profile_id", config.getProfileId());

        PaymentRequestConfig returned3 = config.setInstrumentId("my_instrument_id");
        assertSame(config, returned3);
        assertEquals("my_instrument_id", config.getInstrumentId());
    }

    @Test
    void profileGroupProfileIdAndInstrumentIdCanBeResetToNull() {
        PaymentRequestConfig config = new PaymentRequestConfig()
                .setProfileGroup("group_a")
                .setProfileId("profile_123")
                .setInstrumentId("instrument_456");

        assertEquals("group_a", config.getProfileGroup());
        assertEquals("profile_123", config.getProfileId());
        assertEquals("instrument_456", config.getInstrumentId());

        assertSame(config, config.setProfileGroup(null));
        assertSame(config, config.setProfileId(null));
        assertSame(config, config.setInstrumentId(null));

        assertNull(config.getProfileGroup());
        assertNull(config.getProfileId());
        assertNull(config.getInstrumentId());
    }

    @Test
    void emptyStringsArePreserved() {
        PaymentRequestConfig config = new PaymentRequestConfig()
                .setProfileGroup("")
                .setProfileId("")
                .setInstrumentId("");

        assertEquals("", config.getProfileGroup());
        assertEquals("", config.getProfileId());
        assertEquals("", config.getInstrumentId());
    }

    @Test
    void whitespaceStringsArePreserved() {
        PaymentRequestConfig config = new PaymentRequestConfig()
                .setProfileGroup("   ")
                .setProfileId("\t")
                .setInstrumentId(" id_with_spaces \n");

        assertEquals("   ", config.getProfileGroup());
        assertEquals("\t", config.getProfileId());
        assertEquals(" id_with_spaces \n", config.getInstrumentId());
    }

    @Test
    void fieldsUpdateIndependentlyWithoutCrossInterference() {
        PaymentRequestConfig config = new PaymentRequestConfig()
                .setCallbackOk("https://example.com/ok")
                .setFraudService("maxmind");

        config.setProfileGroup("group_only");
        assertEquals("group_only", config.getProfileGroup());
        assertNull(config.getProfileId());
        assertNull(config.getInstrumentId());
        assertEquals("https://example.com/ok", config.getCallbackOk());
        assertEquals("maxmind", config.getFraudService());

        config.setProfileId("profile_only");
        assertEquals("group_only", config.getProfileGroup());
        assertEquals("profile_only", config.getProfileId());
        assertNull(config.getInstrumentId());

        config.setInstrumentId("instrument_only");
        assertEquals("group_only", config.getProfileGroup());
        assertEquals("profile_only", config.getProfileId());
        assertEquals("instrument_only", config.getInstrumentId());

        config.setProfileId("profile_updated");
        assertEquals("group_only", config.getProfileGroup());
        assertEquals("profile_updated", config.getProfileId());
        assertEquals("instrument_only", config.getInstrumentId());

        config.setProfileGroup(null);
        assertNull(config.getProfileGroup());
        assertEquals("profile_updated", config.getProfileId());
        assertEquals("instrument_only", config.getInstrumentId());
        assertEquals("https://example.com/ok", config.getCallbackOk());
        assertEquals("maxmind", config.getFraudService());
    }
}
