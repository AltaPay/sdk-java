package com.pensio.api.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CreateCheckoutSessionRequestTest {

    @Test
    void defaultValuesAreNull() {
        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest();
        assertNull(request.getProfileGroup());
        assertNull(request.getProfileId());
    }

    @Test
    void profileGroupAndProfileIdCanBeSetAndRetrieved() {
        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest();
        
        CreateCheckoutSessionRequest returnedRequest1 = request.setProfileGroup("my_profile_group");
        assertSame(request, returnedRequest1);
        assertEquals("my_profile_group", request.getProfileGroup());

        CreateCheckoutSessionRequest returnedRequest2 = request.setProfileId("my_profile_id");
        assertSame(request, returnedRequest2);
        assertEquals("my_profile_id", request.getProfileId());
    }

    @Test
    void profileGroupAndProfileIdCanBeResetToNull() {
        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setProfileGroup("group_a")
                .setProfileId("id_123");

        assertEquals("group_a", request.getProfileGroup());
        assertEquals("id_123", request.getProfileId());

        request.setProfileGroup(null);
        request.setProfileId(null);

        assertNull(request.getProfileGroup());
        assertNull(request.getProfileId());
    }
}
