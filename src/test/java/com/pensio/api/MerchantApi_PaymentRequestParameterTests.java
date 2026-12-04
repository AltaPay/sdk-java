package com.pensio.api;

import com.pensio.Amount;
import com.pensio.Currency;
import com.pensio.api.generated.APIResponse;
import com.pensio.api.generated.Body;
import com.pensio.api.request.PaymentRequest;
import com.pensio.api.request.PaymentRequestConfig;
import com.pensio.api.request.PaymentReservationRequest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class MerchantApi_PaymentRequestParameterTests {

    @Test
    void createPaymentRequestEmitsSaleInvoiceNumberParam() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("INV-12345", requestVars.get("sale_invoice_number"));
                assertNull(requestVars.get("invoiceNumber"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> request = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setSaleInvoiceNumber("INV-12345");

        api.createPaymentRequest(request);
    }

    @Test
    void reservationEmitsSaleInvoiceNumberParam() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("reservation", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("INV-99999", requestVars.get("sale_invoice_number"));
                assertNull(requestVars.get("invoiceNumber"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                response.setBody(body);
                return response;
            }
        };

        PaymentReservationRequest request = new PaymentReservationRequest("order123", "Terminal", Amount.get(100, Currency.DKK));
        request.setSaleInvoiceNumber("INV-99999");

        api.reservation(request);
    }

    @Test
    void createPaymentRequestEmitsConfigProfileAndInstrumentParamsWhenSet() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_123", requestVars.get("config[profile_group]"));
                assertEquals("pid_456", requestVars.get("config[profile_id]"));
                assertEquals("inst_789", requestVars.get("config[instrument_id]"));

                assertFalse(requestVars.containsKey("profile_group"));
                assertFalse(requestVars.containsKey("profile_id"));
                assertFalse(requestVars.containsKey("instrument_id"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> request = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("pg_123")
                        .setProfileId("pid_456")
                        .setInstrumentId("inst_789"));

        api.createPaymentRequest(request);
    }

    @Test
    void createPaymentRequestOmitsConfigProfileAndInstrumentParamsWhenConfigIsNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertFalse(requestVars.containsKey("config[profile_group]"));
                assertFalse(requestVars.containsKey("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));

                assertFalse(requestVars.containsKey("profile_group"));
                assertFalse(requestVars.containsKey("profile_id"));
                assertFalse(requestVars.containsKey("instrument_id"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> request = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123");

        api.createPaymentRequest(request);
    }

    @Test
    void createPaymentRequestOmitsNullConfigProfileAndInstrumentFieldsIndividually() throws PensioAPIException {
        final var apiOnlyInstrument = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertFalse(requestVars.containsKey("config[profile_group]"));
                assertFalse(requestVars.containsKey("config[profile_id]"));
                assertEquals("inst_only", requestVars.get("config[instrument_id]"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> requestOnlyInstrument = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig().setInstrumentId("inst_only"));

        apiOnlyInstrument.createPaymentRequest(requestOnlyInstrument);

        final var apiProfileOnly = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_only", requestVars.get("config[profile_group]"));
                assertEquals("pid_only", requestVars.get("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> requestProfileOnly = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("pg_only")
                        .setProfileId("pid_only"));

        apiProfileOnly.createPaymentRequest(requestProfileOnly);

        final var apiProfileGroupOnly = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_single", requestVars.get("config[profile_group]"));
                assertFalse(requestVars.containsKey("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        apiProfileGroupOnly.createPaymentRequest(new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig().setProfileGroup("pg_single")));

        final var apiProfileIdOnly = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertFalse(requestVars.containsKey("config[profile_group]"));
                assertEquals("pid_single", requestVars.get("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        apiProfileIdOnly.createPaymentRequest(new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig().setProfileId("pid_single")));
    }

    @Test
    void createPaymentRequestOmitsConfigProfileAndInstrumentParamsWhenConfigIsEmpty() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("createPaymentRequest", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertFalse(requestVars.containsKey("config[profile_group]"));
                assertFalse(requestVars.containsKey("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));

                assertFalse(requestVars.containsKey("profile_group"));
                assertFalse(requestVars.containsKey("profile_id"));
                assertFalse(requestVars.containsKey("instrument_id"));

                APIResponse response = new APIResponse();
                Body body = new Body();
                body.setUrl("http://checkout.pensio.com");
                response.setBody(body);
                return response;
            }
        };

        PaymentRequest<?> request = new PaymentRequest<>()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig());

        api.createPaymentRequest(request);
    }

    @Test
    void reservationEmitsConfigProfileAndInstrumentParamsWhenSet() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("reservation", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_res", requestVars.get("config[profile_group]"));
                assertEquals("pid_res", requestVars.get("config[profile_id]"));
                assertEquals("inst_res", requestVars.get("config[instrument_id]"));

                assertFalse(requestVars.containsKey("profile_group"));
                assertFalse(requestVars.containsKey("profile_id"));
                assertFalse(requestVars.containsKey("instrument_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        PaymentReservationRequest request = new PaymentReservationRequest("order123", "Terminal", Amount.get(100, Currency.DKK))
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("pg_res")
                        .setProfileId("pid_res")
                        .setInstrumentId("inst_res"));

        api.reservation(request);
    }
}
