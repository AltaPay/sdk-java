package com.pensio.api;

import com.pensio.Amount;
import com.pensio.Currency;
import com.pensio.api.generated.APIResponse;
import com.pensio.api.generated.Body;
import com.pensio.api.request.CreateCheckoutSessionRequest;
import com.pensio.api.request.PaymentRequestConfig;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class MerchantApi_CheckoutSessionParameterTests {

    @Test
    void createCheckoutSessionEmitsRiskManagerAndMaxConversionParams() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("group_rm_1", requestVars.get("config[risk_manager_policy_group]"));
                assertEquals("policy_rm_1", requestVars.get("config[risk_manager_policy]"));
                assertEquals("group_mc_1", requestVars.get("config[max_conversion_policy_group]"));
                assertEquals("policy_mc_1", requestVars.get("config[max_conversion_policy]"));

                assertNull(requestVars.get("risk_manager_policy_group"));
                assertNull(requestVars.get("risk_manager_policy"));
                assertNull(requestVars.get("max_conversion_policy_group"));
                assertNull(requestVars.get("max_conversion_policy"));
                
                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setRiskManagerPolicyGroup("group_rm_1")
                .setRiskManagerPolicy("policy_rm_1")
                .setMaxConversionPolicyGroup("group_mc_1")
                .setMaxConversionPolicy("policy_mc_1");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionEmitsProfileGroupAndProfileIdParams() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_123", requestVars.get("config[profile_group]"));
                assertEquals("pid_456", requestVars.get("config[profile_id]"));

                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setProfileGroup("pg_123")
                .setProfileId("pid_456");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionOmitsProfileGroupAndProfileIdWhenNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertNull(requestVars.get("config[profile_group]"));
                assertNull(requestVars.get("config[profile_id]"));

                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionEmitsProfileGroupOnlyWhenProfileIdIsNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("pg_only", requestVars.get("config[profile_group]"));
                assertNull(requestVars.get("config[profile_id]"));

                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setProfileGroup("pg_only");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionEmitsProfileIdOnlyWhenProfileGroupIsNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertNull(requestVars.get("config[profile_group]"));
                assertEquals("pid_only", requestVars.get("config[profile_id]"));

                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setProfileId("pid_only");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionEmitsAllSixConfigParametersSimultaneouslyAndNoLegacyKeys() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);

                // Verify all 6 config[...] keys are correctly present with assigned values
                assertEquals("rm_group_val", requestVars.get("config[risk_manager_policy_group]"));
                assertEquals("rm_policy_val", requestVars.get("config[risk_manager_policy]"));
                assertEquals("mc_group_val", requestVars.get("config[max_conversion_policy_group]"));
                assertEquals("mc_policy_val", requestVars.get("config[max_conversion_policy]"));
                assertEquals("prof_group_val", requestVars.get("config[profile_group]"));
                assertEquals("prof_id_val", requestVars.get("config[profile_id]"));

                // Verify no legacy un-prefixed keys exist
                assertNull(requestVars.get("risk_manager_policy_group"));
                assertNull(requestVars.get("risk_manager_policy"));
                assertNull(requestVars.get("max_conversion_policy_group"));
                assertNull(requestVars.get("max_conversion_policy"));
                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setRiskManagerPolicyGroup("rm_group_val")
                .setRiskManagerPolicy("rm_policy_val")
                .setMaxConversionPolicyGroup("mc_group_val")
                .setMaxConversionPolicy("mc_policy_val")
                .setProfileGroup("prof_group_val")
                .setProfileId("prof_id_val");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionOmitsAllConfigParametersWhenNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);

                assertNull(requestVars.get("config[risk_manager_policy_group]"));
                assertNull(requestVars.get("config[risk_manager_policy]"));
                assertNull(requestVars.get("config[max_conversion_policy_group]"));
                assertNull(requestVars.get("config[max_conversion_policy]"));
                assertNull(requestVars.get("config[profile_group]"));
                assertNull(requestVars.get("config[profile_id]"));

                assertNull(requestVars.get("risk_manager_policy_group"));
                assertNull(requestVars.get("risk_manager_policy"));
                assertNull(requestVars.get("max_conversion_policy_group"));
                assertNull(requestVars.get("max_conversion_policy"));
                assertNull(requestVars.get("profile_group"));
                assertNull(requestVars.get("profile_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionPreservesPaymentRequestConfigValuesWhenTopLevelFieldsAreNull() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("cfg_pg", requestVars.get("config[profile_group]"));
                assertEquals("cfg_pid", requestVars.get("config[profile_id]"));
                assertEquals("cfg_inst", requestVars.get("config[instrument_id]"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("cfg_pg")
                        .setProfileId("cfg_pid")
                        .setInstrumentId("cfg_inst"));

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionTopLevelProfileFieldsTakePrecedenceOverPaymentRequestConfig() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("top_pg", requestVars.get("config[profile_group]"));
                assertEquals("top_pid", requestVars.get("config[profile_id]"));
                assertEquals("cfg_inst", requestVars.get("config[instrument_id]"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("cfg_pg")
                        .setProfileId("cfg_pid")
                        .setInstrumentId("cfg_inst"))
                .setProfileGroup("top_pg")
                .setProfileId("top_pid");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionPartialTopLevelOverridePreservesRemainingPaymentRequestConfigValues() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("top_pg", requestVars.get("config[profile_group]"));
                assertEquals("cfg_pid", requestVars.get("config[profile_id]"));
                assertEquals("cfg_inst", requestVars.get("config[instrument_id]"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setProfileGroup("cfg_pg")
                        .setProfileId("cfg_pid")
                        .setInstrumentId("cfg_inst"))
                .setProfileGroup("top_pg");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionPartialTopLevelProfileIdOverridePreservesRemainingPaymentRequestConfigValues() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertEquals("cfg_pg", requestVars.get("config[profile_group]"));
                assertEquals("top_pid", requestVars.get("config[profile_id]"));
                assertEquals("cfg_inst", requestVars.get("config[instrument_id]"));
                assertEquals("https://example.com/ok", requestVars.get("config[callback_ok]"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig()
                        .setCallbackOk("https://example.com/ok")
                        .setProfileGroup("cfg_pg")
                        .setProfileId("cfg_pid")
                        .setInstrumentId("cfg_inst"))
                .setProfileId("top_pid");

        api.createCheckoutSession(request);
    }

    @Test
    void createCheckoutSessionWithEmptyPaymentRequestConfigOmitsProfileAndInstrumentParams() throws PensioAPIException {
        final var api = new PensioMerchantAPI("http://base", "user", "pass") {
            @Override
            protected APIResponse getAPIResponse(String method, HttpMethod httpMethod, Map<String, String> requestVars) {
                assertEquals("checkoutSession", method);
                assertEquals(HttpMethod.POST, httpMethod);
                assertFalse(requestVars.containsKey("config[profile_group]"));
                assertFalse(requestVars.containsKey("config[profile_id]"));
                assertFalse(requestVars.containsKey("config[instrument_id]"));
                assertFalse(requestVars.containsKey("profile_group"));
                assertFalse(requestVars.containsKey("profile_id"));
                assertFalse(requestVars.containsKey("instrument_id"));

                APIResponse response = new APIResponse();
                response.setBody(new Body());
                return response;
            }
        };

        CreateCheckoutSessionRequest request = new CreateCheckoutSessionRequest()
                .setTerminal("Terminal")
                .setAmount(Amount.get(100, Currency.DKK))
                .setShopOrderId("order123")
                .setConfig(new PaymentRequestConfig());

        api.createCheckoutSession(request);
    }
}
