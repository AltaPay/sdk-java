package com.pensio.api;

import com.csvreader.CsvReader;
import com.pensio.Amount;
import com.pensio.TaxType;
import com.pensio.api.generated.APIResponse;
import com.pensio.api.generated.Session;
import com.pensio.api.request.*;

import com.pensio.response.AuthenticationResponse;
import com.pensio.response.CheckoutSessionResponse;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;

import java.io.InputStream;
import java.io.StringReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;

public class PensioMerchantAPI extends PensioAbstractAPI
{
	private static final SimpleDateFormat BIRTH_DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd");

	public PensioMerchantAPI(String baseURL, String username, String password) 
	{
		super(baseURL, username, password);
	}

	public boolean login() throws PensioAPIException 
	{
		APIResponse response = getAPIResponse("login",
				HttpMethod.POST,
                new HashMap<>());
		return "OK".equals(response.getBody().getResult());
	}

    public AuthenticationResponse authenticate() throws PensioAPIException
    {
        APIResponse response = getAPIResponse("login",
                HttpMethod.POST,
                new HashMap<>());

        return new AuthenticationResponse("OK".equals(response.getBody().getResult()), response.getVersion());
    }
	
	public PaymentRequestResponse createPaymentRequest(PaymentRequest paymentRequest) throws PensioAPIException
	{
		try
		{
			HashMap<String, String> params = new HashMap<>();
			setPaymentRequestParameters(paymentRequest, params);
			
			APIResponse response = getAPIResponse("createPaymentRequest", HttpMethod.POST, params);

			PaymentRequestResponseImpl paymentRequestResponseImpl = new PaymentRequestResponseImpl()
				.setUrl(new URL(response.getBody().getUrl()))
                .setPaymentRequestId(response.getBody().getPaymentRequestId());

			if (response.getBody().getAppUrl() != null) {
				paymentRequestResponseImpl.setAppUrl(new URL(response.getBody().getAppUrl()));
			}

			return paymentRequestResponseImpl;
		}
		catch (MalformedURLException e)
		{
			throw new PensioAPIException(e);
		}
	}

	public APIResponse createInvoiceReservation(CreateInvoiceReservationRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();

		setInvoiceReservationRequestParameters(request, params);

		return getAPIResponse("createInvoiceReservation", HttpMethod.POST, params);
	}

	public APIResponse updateOrder(UpdateOrderRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();

		setUpdateOrderRequestParameters (request, params);

		return getAPIResponse("updateOrder", HttpMethod.POST, params);
	}
	
	public APIResponse reservation(PaymentReservationRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		setPaymentRequestParameters(request, params);
		setCreditCardRequestParameters(request, params);
		setPaymentSource(request, params);

		return getAPIResponse("reservation", HttpMethod.POST, params);
	}

	private void setPaymentSource(PaymentReservationRequest request,
			HashMap<String, String> params)
	{
		if(request.getSource() != null)
		{
			addParam(params, "payment_source", request.getSource().name());
		}
	}
	
	public APIResponse capture(CaptureReservationRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "transaction_id", request.getTransactionId());
		addParam(params, "amount", request.getAmountString());
		addParam(params, "reconciliation_identifier", request.getReconciliationIdentifier());
		addParam(params, "invoice_number", request.getInvoiceNumber());
		addParam(params, "sales_tax", request.getSalesTax());
		OrderLine[] orderLines = request.getOrderLines();
		addOrderLines("orderLines", params, Arrays.asList(orderLines));
		return getAPIResponse("captureReservation", HttpMethod.POST, params);
	}

	public APIResponse refund(RefundRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "transaction_id", request.getPaymentId());
		addParam(params, "amount", request.getAmountString());
		addParam(params, "reconciliation_identifier", request.getReconciliationIdentifier());
		OrderLine[] orderLines = request.getOrderLines();
		addOrderLines("orderLines", params, Arrays.asList(orderLines));
		return getAPIResponse("refundCapturedReservation", HttpMethod.POST, params);
	}

	public APIResponse chargeSubscription(ChargeSubscriptionRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "agreement[id]", request.getAgreementId());
		addParam(params, "amount", request.getAmountString());
		addParam(params, "reconciliation_identifier", request.getReconciliationIdentifier());

		if(request.getAgreementUnscheduledType() != null) {
			addParam(params, "agreement[unscheduled_type]", request.getAgreementUnscheduledType().name());
		}

		if (!request.getPaymentInfos().getAll().isEmpty()) {
			for (PaymentInfo paymentInfo : request.getPaymentInfos().getAll()) {
				addParam(params, "transaction_info[" + paymentInfo.getKey() + "]", paymentInfo.getValue());
			}
		}

		if (request.getCallbackOk() != null && !request.getCallbackOk().isEmpty()) {
			addParam(params, "config[callback_ok]", request.getCallbackOk());
		}

		if (request.getCallbackFail() != null && !request.getCallbackFail().isEmpty()) {
			addParam(params, "config[callback_fail]", request.getCallbackFail());
		}

        if (request.getDynamicDescriptor() != null) {
            addParam(params, "dynamic_descriptor", request.getDynamicDescriptor());
        }
		if(request.getTerminal() != null) {
			addParam(params, "terminal", request.getTerminal());
		}

		return getAPIResponse("chargeSubscription", HttpMethod.POST, params);
	}

	public APIResponse reserveSubscriptionCharge(ReserveSubscriptionChargeRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "agreement[id]", request.getAgreementId());
		addParam(params, "amount", request.getAmountString());

		if(request.getAgreementUnscheduledType() != null) {
			addParam(params, "agreement[unscheduled_type]", request.getAgreementUnscheduledType().name());
		}

		if (!request.getPaymentInfos().getAll().isEmpty()) {
			for (PaymentInfo paymentInfo : request.getPaymentInfos().getAll()) {
				addParam(params, "transaction_info[" + paymentInfo.getKey() + "]", paymentInfo.getValue());
			}
		}

		if (request.getCallbackOk() != null && !request.getCallbackOk().isEmpty()) {
			addParam(params, "config[callback_ok]", request.getCallbackOk());
		}

		if (request.getCallbackFail() != null && !request.getCallbackFail().isEmpty()) {
			addParam(params, "config[callback_fail]", request.getCallbackFail());
		}

        if (request.getDynamicDescriptor() != null) {
            addParam(params, "dynamic_descriptor", request.getDynamicDescriptor());
        }

		if(request.getTerminal() != null) {
			addParam(params, "terminal", request.getTerminal());
		}

		addParam(params, "estimatedAmount", booleanParam(request.getEstimatedAmount()));

		return getAPIResponse("reserveSubscriptionCharge", HttpMethod.POST, params);
	}

	private static String booleanParam(Boolean value)
	{
		return value == null ? null : value.toString();
	}

	public APIResponse fundingList(FundingListRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "page", String.valueOf(request.getPage()));

		return getAPIResponse("fundingList", HttpMethod.GET, params);
	}

	public APIResponse getTerminals() throws PensioAPIException {
		return getAPIResponse("getTerminals", HttpMethod.GET, new HashMap<>());
	}

	public List<FundingRecord> downloadFunding(String downloadLink) throws PensioAPIException
	{
		try
		{
			InputStream inStream = this.httpHelper.doPost(downloadLink, new HashMap<>(), username, password, getSdkVersion());

			CsvReader reader = new CsvReader(inStream,';', Charset.forName("UTF-8"));
			ArrayList<FundingRecord> result = new ArrayList<>();

			if(reader.readHeaders())
			{
				while(reader.readRecord())
				{
					FundingRecord record = new FundingRecord();
					String date = reader.get("Date");
					System.out.println("Date: "+date);

					if (date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}"))
					{
						record.setFundingDate(DateHelper.parseDate("yyyy-MM-dd hh:mm:ss", date));
					}
					else
					{
						record.setFundingDate(DateHelper.parseDate("yyyy-MM-dd", date));
					}

					record.setRecordType(reader.get("Type"));
					record.setId(reader.get("ID"));
					record.setReconciliationIdentifier(reader.get("Reconciliation Identifier"));
					record.setPaymentId(reader.get("Payment"));
					record.setOrderId(reader.get("Order"));
					record.setTerminal(reader.get("Terminal"));
					record.setShop(reader.get("Shop"));
					record.setPaymentAmount(Amount.get(reader.get("Transaction Amount"), reader.get("Transaction Currency")));
					record.setFundingAmount(Amount.get(reader.get("Settlement Amount"), reader.get("Settlement Currency")));

					String exRate = reader.get("Exchange Rate");
					if (exRate == null || exRate.length() == 0)
					{
						record.setExchangeRate(1.0);
					}
					else
					{
						record.setExchangeRate(Double.parseDouble(exRate));
					}

					record.setFixedFeeAmount(Amount.get(reader.get("Fixed Fee"), reader.get("Settlement Currency")));
					record.setFixedFeeVatAmount(Amount.get(reader.get("Fixed Fee VAT"), reader.get("Settlement Currency")));
					record.setRateBasedFeeAmount(Amount.get(reader.get("Rate Based Fee"), reader.get("Settlement Currency")));
					record.setRateBasedFeeVatAmount(Amount.get(reader.get("Rate Based Fee VAT"), reader.get("Settlement Currency")));

					result.add(record);

				}
			}
			reader.close();

			return result;
		}
		catch (Exception e)
		{
			throw new PensioAPIException(e);
		}
	}

	public APIResponse release(ReleaseReservationRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "transaction_id", request.getPaymentId());

		return getAPIResponse("releaseReservation", HttpMethod.POST, params);
	}

	public APIResponse queryGiftCard(PaymentReservationRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		if (request.getGiftCard() == null){
            addParam(params, "terminal", request.getTerminal());
            addParam(params, "giftcard[token]", request.getGiftCardToken());
        }else{
            addParam(params, "terminal", request.getTerminal());
            addParam(params, "giftcard[account_identifier]", request.getGiftCard().getAccountIdentifier());
            addParam(params, "giftcard[provider]", request.getGiftCard().getProvider());
        }

		return getAPIResponse("queryGiftCard", HttpMethod.POST, params);
	}

	private void setCreditCardRequestParameters(
			PaymentReservationRequest request, HashMap<String, String> params)
	{
		if(request.getCreditCard() == null)
		{
			return;
		}

		addParam(params, "credit_card_token", request.getCreditCard().getToken());
		addParam(params, "cardnum", request.getCreditCard().getCardNumber());
		addParam(params, "emonth", request.getCreditCard().getExpiryMonth());
		addParam(params, "eyear", request.getCreditCard().getExpiryYear());

		addParam(params, "cvc", request.getCreditCard().getCvc());

	}

	protected void setPaymentRequestParameters(
		  PaymentRequest<?> paymentRequest
		, HashMap<String, String> params)
	{
		addParam(params, "terminal", paymentRequest.getTerminal());
		addParam(params, "amount", paymentRequest.getAmount().getAmountString());
		addParam(params, "currency", paymentRequest.getAmount().getCurrency().name());
		addParam(params, "shop_orderid", paymentRequest.getShopOrderId());

		addAuthType(paymentRequest, params);

		if(paymentRequest.getUsePayPass())
		{
			addParam(params, "use_paypass", "true");
		}
		addParam(params, "cookie", paymentRequest.getCookie());
		addParam(params, "ccToken", paymentRequest.getCreditCardToken());
		addParam(params, "language", paymentRequest.getLanguage());
		addParam(params, "shipping_method", paymentRequest.getShippingMethod());
		addParam(params, "customer_created_date", DateHelper.formatDate("yyyy-MM-dd HH:mm:ss", paymentRequest.getCustomerCreateAt()));
		if(paymentRequest.getConfig() != null)
		{
			addParam(params, "config[callback_form]", paymentRequest.getConfig().getCallbackForm());
			addParam(params, "config[callback_fail]", paymentRequest.getConfig().getCallbackFail());
			addParam(params, "config[callback_notification]", paymentRequest.getConfig().getCallbackNotification());
			addParam(params, "config[callback_ok]", paymentRequest.getConfig().getCallbackOk());
			addParam(params, "config[callback_open]", paymentRequest.getConfig().getCallbackOpen());
			addParam(params, "config[callback_redirect]", paymentRequest.getConfig().getCallbackRedirect());
			addParam(params, "config[callback_verify_order]", paymentRequest.getConfig().getCallbackVerifyOrder());
			addParam(params, "fraud_service", paymentRequest.getConfig().getFraudService());
			addParam(params, "account_offer", paymentRequest.getConfig().getAccountOffer());
			addParam(params, "config[profile_group]", paymentRequest.getConfig().getProfileGroup());
			addParam(params, "config[profile_id]", paymentRequest.getConfig().getProfileId());
			addParam(params, "config[instrument_id]", paymentRequest.getConfig().getInstrumentId());
		}

		addCustomerInfo(paymentRequest, params);
		addRecipientInfo(paymentRequest, params);

		addPaymentInfo(paymentRequest, params);

		addOrderLines("orderLines",params, paymentRequest.getOrderLines());

		if(paymentRequest.getAgreementConfig() != null)
		{
			addParam(params, "agreement[id]", paymentRequest.getAgreementConfig().getAgreementId());
			addParam(params, "agreement[type]", paymentRequest.getAgreementConfig().getAgreementType() != null ? paymentRequest.getAgreementConfig().getAgreementType().name() : null);
			addParam(params, "agreement[unscheduled_type]", paymentRequest.getAgreementConfig().getAgreementUnscheduledType() != null ? paymentRequest.getAgreementConfig().getAgreementUnscheduledType().name() : null);
			addParam(params, "agreement[expiry]", paymentRequest.getAgreementConfig().getAgreementExpiry() != null ? DateHelper.formatDate("yyyyMMdd", paymentRequest.getAgreementConfig().getAgreementExpiry()) : null);
			addParam(params, "agreement[frequency]", paymentRequest.getAgreementConfig().getAgreementFrequency());
			addParam(params, "agreement[next_charge_date]", paymentRequest.getAgreementConfig().getAgreementNextChargeDate() != null ? DateHelper.formatDate("yyyyMMdd", paymentRequest.getAgreementConfig().getAgreementNextChargeDate()) : null);
			addParam(params, "agreement[admin_url]", paymentRequest.getAgreementConfig().getAgreementAdminUrl());
			addParam(params, "agreement[retention_period]", paymentRequest.getAgreementConfig().getRetentionPeriod());
		}
		//below check is to be removed as getAgreementType() is deprecated.
		if(paymentRequest.getAgreementType() != null){
			addParam(params, "agreement[type]", paymentRequest.getAgreementConfig().getAgreementType().name());
		}
        if (paymentRequest.getDynamicDescriptor() != null) {
            addParam(params, "dynamic_descriptor", paymentRequest.getDynamicDescriptor());
        }
        if (paymentRequest.getSessionId() != null) {
            addParam(params, "session_id", paymentRequest.getSessionId());
        }
		addParam(params, "sale_invoice_number", paymentRequest.getSaleInvoiceNumber());
		addParam(params, "estimatedAmount", booleanParam(paymentRequest.getEstimatedAmount()));
	}

	protected void setInvoiceReservationRequestParameters(
			CreateInvoiceReservationRequest request
			, HashMap<String, String> params)
	{

		// Mandatory arguments
		addParam(params, "terminal", request.getTerminal());
		addParam(params, "shop_orderid", request.getShopOrderId());
		addParam(params, "amount", request.getAmount().getAmountString());
		addParam(params, "currency", request.getAmount().getCurrency().name());
		addCustomerInfo(request, params);
		addRecipientInfo(request, params);

		// Optional arguments
		addAuthType(request, params);
		addPaymentInfo(request, params);
		addParam(params, "accountNumber", request.getAccountNumber());
		addParam(params, "bankCode", request.getBankCode());

		if (request.getFraudService() != null)
		{
			addParam(params, "fraud_service", request.getFraudService().toString());
		}

		if (request.getPaymentSource() != null)
		{
			addParam(params, "payment_source", request.getPaymentSource().toString());
		}

		addOrderLines("orderLines", params, request.getOrderLines());

		addParam(params, "organisationNumber", request.getOrganisationNumber());
		addParam(params, "personalIdentifyNumber", request.getPersonalIdentifyNumber());
		addParam(params, "birthDate", DateHelper.formatDate("yyyy-MM-dd'T'HH:mm:ss.SSSZ", request.getBirthDate()));

	}

	protected void setUpdateOrderRequestParameters(
			UpdateOrderRequest request
			, HashMap<String, String> params)
	{

		// Mandatory arguments
		addParam(params, "payment_id", request.getPaymentId());
		addOrderLines("orderLines", params, request.getOrderLines());

	}

	protected APIResponse getAPIResponse(String method,
			HttpMethod httpMethod,
			Map<String, String> requestVars) throws PensioAPIException 
	{

		try 
		{
			InputStream inStream = null;
			if(HttpMethod.GET.equals(httpMethod)) {
				inStream = this.httpHelper.doGet(this.baseURL + getAppAPIPath() + method, requestVars, username, password, getSdkVersion());
			} else {
				inStream = this.httpHelper.doPost(this.baseURL + getAppAPIPath() + method, requestVars, username, password, getSdkVersion());
			}

			@SuppressWarnings("unchecked")
			JAXBElement<APIResponse> result = (JAXBElement<APIResponse>)getUnmarshaller().unmarshal(inStream);
			
			APIResponse response = result.getValue();
			
			if(response.getHeader().getErrorCode() != 0)
			{
				throw new PensioAPIException(response.getHeader());
			}

			return response;
		} 
		catch (Exception e) 
		{
			throw new PensioAPIException(e);
		} 
	}

	public PaymentRequestResponse createMultiPaymentRequest(MultiPaymentRequestParent multiPaymentRequest) throws PensioAPIException
	{
		try
		{
			HashMap<String, String> params = new HashMap<>();
			setMultiPaymentRequestParameters(multiPaymentRequest, params);
			
			APIResponse response = getAPIResponse("createMultiPaymentRequest", HttpMethod.POST, params);

			PaymentRequestResponseImpl paymentRequestResponseImpl = new PaymentRequestResponseImpl()
				.setUrl(new URL(response.getBody().getUrl()));

			if (response.getBody().getAppUrl() != null) {
				paymentRequestResponseImpl.setAppUrl(new URL(response.getBody().getAppUrl()));
			}

			return paymentRequestResponseImpl;
		}
		catch (MalformedURLException e)
		{
			throw new PensioAPIException(e);
		}
	}
	
	public APIResponse parsePostBackXMLParameter(String xmlParameter) throws PensioAPIException
	{
		try
		{
			@SuppressWarnings("unchecked")
			JAXBElement<APIResponse> result = (JAXBElement<APIResponse>)getUnmarshaller().unmarshal(new StringReader(xmlParameter));
			return result.getValue();
		}
		catch (JAXBException e)
		{
			throw new PensioAPIException(e);
		}

	}

	public APIResponse transactions(TransactionsRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "transaction_id", request.getPaymentId());

		return getAPIResponse("payments", HttpMethod.GET, params);
	}

	private void setMultiPaymentRequestParameters(
			MultiPaymentRequestParent multiPaymentRequest,
			HashMap<String, String> params) {
		
		addParam(params, "terminal", multiPaymentRequest.getTerminal());
		addParam(params, "currency", multiPaymentRequest.getCurrency().name());
		addParam(params, "shop_orderid", multiPaymentRequest.getShopOrderId());
		if(multiPaymentRequest.getAuthType() != null)
		{
			addParam(params, "type", multiPaymentRequest.getAuthType().name());
		}
		
		addParam(params, "cookie", multiPaymentRequest.getCookie());
		addParam(params, "ccToken", multiPaymentRequest.getCreditCardToken());
		addParam(params, "language", multiPaymentRequest.getLanguage());
		if(multiPaymentRequest.getConfig() != null)
		{
			addParam(params, "config[callback_form]", multiPaymentRequest.getConfig().getCallbackForm());
			addParam(params, "config[callback_fail]", multiPaymentRequest.getConfig().getCallbackFail());
			addParam(params, "config[callback_notification]", multiPaymentRequest.getConfig().getCallbackNotification());
			addParam(params, "config[callback_ok]", multiPaymentRequest.getConfig().getCallbackOk());
			addParam(params, "config[callback_open]", multiPaymentRequest.getConfig().getCallbackOpen());
			addParam(params, "config[callback_redirect]", multiPaymentRequest.getConfig().getCallbackRedirect());
			addParam(params, "fraud_service", multiPaymentRequest.getConfig().getFraudService());
		}
		
		if(multiPaymentRequest.getCustomerInfo() != null)
		{
			setCustomerInfo(params, multiPaymentRequest.getCustomerInfo(), "customer_info");
		}
		
		for(PaymentInfo paymentInfo : multiPaymentRequest.getPaymentInfos().getAll())
		{
			addParam(params, "transaction_info["+paymentInfo.getKey()+"]", paymentInfo.getValue());
		}
		
		int i = 0;
		int orderLineIdx = 0;
		for(MultiPaymentRequestChild multiPaymentRequestChild : multiPaymentRequest.getMultiPaymentRequestChildren())
		{
			
			addParam(params, "multi["+i+"][terminal]", multiPaymentRequestChild.getTerminal());
			addParam(params, "multi["+i+"][amount]", String.valueOf(multiPaymentRequestChild.getAmount()));
			addParam(params, "multi["+i+"][shop_orderid]", multiPaymentRequestChild.getShopOrderId());
			if(multiPaymentRequestChild.getAuthType() != null)
			{
				addParam(params, "multi["+i+"][type]", multiPaymentRequestChild.getAuthType().name());
			}
			
			addParam(params, "multi["+i+"][language]", multiPaymentRequestChild.getLanguage());
			addParam(params, "multi["+i+"][shipping_method]", multiPaymentRequestChild.getShippingMethod());
			addParam(params, "multi["+i+"][sale_reconciliation_identifier]", multiPaymentRequestChild.getSaleReconciliationIdentifier());
			
			for(PaymentInfo paymentInfo : multiPaymentRequestChild.getPaymentInfos().getAll())
			{
				addParam(params, "multi["+i+"][transaction_info]["+paymentInfo.getKey()+"]", paymentInfo.getValue());
			}
			addOrderLines("multi["+i+"][orderLines]",params, multiPaymentRequestChild.getOrderLines());
			
			i++;
		}
	}

	private void setCustomerInfo(HashMap<String, String> params, CustomerInfo customerInfo, String groupTag) {
		addParam(params, String.format("%s[organisation_number]", groupTag), customerInfo.getOrganisationNumber());
		addParam(params, String.format("%s[organisation_name]", groupTag), customerInfo.getOrganisationName());
		addParam(params, String.format("%s[organisation_entity_type]", groupTag), customerInfo.getOrganisationEntityType());
		addParam(params, String.format("%s[organisation_vat_id]", groupTag), customerInfo.getOrganisationVatId());
		addParam(params, String.format("%s[email]", groupTag), customerInfo.getEmail());
		addParam(params, String.format("%s[bank_name]", groupTag), customerInfo.getBankName());
		addParam(params, String.format("%s[bank_phone]", groupTag), customerInfo.getBankPhone());
		addParam(params, String.format("%s[account_identifier]", groupTag), customerInfo.getAccountIdentifier());
		addParam(params, String.format("%s[customer_phone]", groupTag), customerInfo.getCustomerPhone());
		addParam(params, String.format("%s[username]", groupTag), customerInfo.getUsername());
		addParam(params, String.format("%s[client_ip]", groupTag), customerInfo.getClientIp());
		if(customerInfo.getBirthDate() != null)
		{
			addParam(params, String.format("%s[birthdate]", groupTag), BIRTH_DATE_FORMATTER.format(customerInfo.getBirthDate()));
		}
		if(customerInfo.getGender() != null)
		{
			addParam(params, String.format("%s[gender]", groupTag), customerInfo.getGender().name());
		}

		if(customerInfo.getBillingAddress() != null)
		{
			addParam(params, String.format("%s[billing_address]",groupTag), customerInfo.getBillingAddress().getAddress());
			addParam(params, String.format("%s[billing_city]",groupTag), customerInfo.getBillingAddress().getCity());
			addParam(params, String.format("%s[billing_country]",groupTag), customerInfo.getBillingAddress().getCountry());
			addParam(params, String.format("%s[billing_firstname]",groupTag), customerInfo.getBillingAddress().getFirstname());
			addParam(params, String.format("%s[billing_lastname]",groupTag), customerInfo.getBillingAddress().getLastname());
			addParam(params, String.format("%s[billing_postal]",groupTag), customerInfo.getBillingAddress().getPostal());
			addParam(params, String.format("%s[billing_region]",groupTag), customerInfo.getBillingAddress().getRegion());
		}
		if(customerInfo.getShippingAddress() != null)
		{
			addParam(params, String.format("%s[shipping_address]",groupTag), customerInfo.getShippingAddress().getAddress());
			addParam(params, String.format("%s[shipping_city]",groupTag), customerInfo.getShippingAddress().getCity());
			addParam(params, String.format("%s[shipping_country]",groupTag), customerInfo.getShippingAddress().getCountry());
			addParam(params, String.format("%s[shipping_firstname]",groupTag), customerInfo.getShippingAddress().getFirstname());
			addParam(params, String.format("%s[shipping_lastname]",groupTag), customerInfo.getShippingAddress().getLastname());
			addParam(params, String.format("%s[shipping_postal]",groupTag), customerInfo.getShippingAddress().getPostal());
			addParam(params, String.format("%s[shipping_region]",groupTag), customerInfo.getShippingAddress().getRegion());
		}
        addParam(params, String.format("%s[device_id]", groupTag), customerInfo.getDeviceId());
		if(customerInfo.getBrowserData() != null)
		{
			addParam(params, String.format("%s[client_time_zone]",groupTag), customerInfo.getBrowserData().getTimeZone());
			addParam(params, String.format("%s[client_javascript_enabled]",groupTag), customerInfo.getBrowserData().getJavascriptEnabled());
			addParam(params, String.format("%s[client_screen_width]",groupTag), customerInfo.getBrowserData().getScreenWidth());
			addParam(params, String.format("%s[client_screen_height]",groupTag), customerInfo.getBrowserData().getScreenHeight());
			addParam(params, String.format("%s[client_color_depth]",groupTag), customerInfo.getBrowserData().getColorDepth());
			addParam(params, String.format("%s[client_java_enabled]",groupTag), customerInfo.getBrowserData().getJavaEnabled());
			addParam(params, String.format("%s[client_forwarded_ip]",groupTag), customerInfo.getBrowserData().getForwardedIp());
			addParam(params, String.format("%s[client_user_agent]",groupTag), customerInfo.getBrowserData().getUserAgent());
			addParam(params, String.format("%s[client_accept]",groupTag), customerInfo.getBrowserData().getAccept());
			addParam(params, String.format("%s[client_accept_language]",groupTag), customerInfo.getBrowserData().getAcceptLanguage());
		}
	}

	private void addOrderLines(String prepend, HashMap<String, String> params, List<OrderLine> orderLines)
	{
		int orderLineIdx = 0;
		for(OrderLine orderLine : orderLines)
        {
            addParam(params, prepend+"["+orderLineIdx+"][description]", orderLine.getDescription());
            addParam(params, prepend+"["+orderLineIdx+"][itemId]", orderLine.getItemId());
            addParam(params, prepend+"["+orderLineIdx+"][quantity]", String.valueOf(orderLine.getQuantity()));
            addParam(params, prepend+"["+orderLineIdx+"][unitPrice]", String.valueOf(orderLine.getUnitPrice()));
            if(orderLine.getTaxAmount()>0){
            	addParam(params, prepend+"["+orderLineIdx+"]["+TaxType.AMOUNT.getName()+"]", String.valueOf(orderLine.getTaxAmount()));
            }
            if(orderLine.getTaxPercent()>0){
            	addParam(params, prepend+"["+orderLineIdx+"]["+TaxType.PERCENT.getName()+"]", String.valueOf(orderLine.getTaxPercent()));
            }                        
            addParam(params, prepend+"["+orderLineIdx+"][unitCode]", orderLine.getUnitCode());
            if(orderLine.getDiscount()!=null){
                addParam(params, prepend+"["+orderLineIdx+"][discount]", String.valueOf(orderLine.getDiscount()));
            }
            addParam(params, prepend+"["+orderLineIdx+"][goodsType]", orderLine.getGoodsType());
			addParam(params, prepend+"["+orderLineIdx+"][imageUrl]", orderLine.getImageUrl());
			addParam(params, prepend+"["+orderLineIdx+"][productUrl]", orderLine.getProductUrl());
            orderLineIdx++;
        }
	}


	private void addCustomerInfo(PaymentRequest<?> paymentRequest, HashMap<String, String> params)
	{
		if(paymentRequest.getCustomerInfo() != null)
		{
			setCustomerInfo(params, paymentRequest.getCustomerInfo(), "customer_info");
		}
	}

	private void addRecipientInfo(PaymentRequest<?> paymentRequest, HashMap<String, String> params)
	{
		if(paymentRequest.getRecipientInfo() != null)
		{
			setCustomerInfo(params, paymentRequest.getRecipientInfo(), "recipient_info");
		}
	}

	private void addPaymentInfo(PaymentRequest<?> paymentRequest, HashMap<String, String> params)
	{
		for(PaymentInfo paymentInfo : paymentRequest.getPaymentInfos().getAll())
		{
			addParam(params, "transaction_info["+paymentInfo.getKey()+"]", paymentInfo.getValue());
		}

		if (!paymentRequest.getAcquirerTransactionData().isEmpty()) {
			for (Map.Entry<String, Map<String, List<String>>> g
				: paymentRequest.getAcquirerTransactionData().getAll().entrySet()) {
				for (Map.Entry<String, List<String>> kv : g.getValue().entrySet()) {
					addAcquirerTransactionDataParams(params, g.getKey(), kv.getKey(), kv.getValue());
				}
			}
		}
	}

	private void addAcquirerTransactionDataParams(HashMap<String, String> params, String group, String key, List<String> values)
	{
		if (values.size() == 1) {
			addParam(params, "acquirerTransactionData[" + group + "][" + key + "]", values.get(0));
			return;
		}
		for (int i = 0; i < values.size(); i++) {
			addParam(params, "acquirerTransactionData[" + group + "][" + key + "][" + i + "]", values.get(i));
		}
	}

	private void addAuthType(PaymentRequest<?> request, HashMap<String, String> params)
	{
		if(request.getAuthType() != null)
		{
			addParam(params, "type", request.getAuthType().name());
		}
	}

    public APIResponse cardWalletSession(CardWalletSessionRequest request) throws PensioAPIException
    {
        HashMap<String, String> params = new HashMap<>();

        if (request.getApplePayRequestData() != null)
        {
            addParam(params, "applePayRequestData[validationUrl]", request.getApplePayRequestData().getValidationUrl());
            addParam(params, "applePayRequestData[domain]", request.getApplePayRequestData().getDomain());

            if (request.getApplePayRequestData().getSource() != null) {
                addParam(params, "applePayRequestData[source]", request.getApplePayRequestData().getSource().name());
            }

            // backward compatibility with legacy flow
            addParam(params, "validationUrl", request.getApplePayRequestData().getValidationUrl());
            addParam(params, "domain", request.getApplePayRequestData().getDomain());
        }

        setPaymentRequestParameters(request, params);

        return getAPIResponse("cardWallet/session", HttpMethod.POST, params);
    }

	public APIResponse cardWalletAuthorize(CardWalletAuthorizeRequest request) throws PensioAPIException
	{
		HashMap<String, String> params = new HashMap<>();
		addParam(params, "provider_data", request.getProviderData());
        addParam(params, "payment_id", request.getPaymentId());

        addParam(params, "sale_reconciliation_identifier", request.getSaleReconciliationIdentifier());
		addParam(params, "sales_tax", request.getSalesTax());

		setPaymentRequestParameters(request, params);

		return getAPIResponse("cardWallet/authorize", HttpMethod.POST, params);
	}

    public CheckoutSessionResponse createCheckoutSession(CreateCheckoutSessionRequest createCheckoutSessionRequest) throws PensioAPIException
    {
        String apiUrl = "checkoutSession";

        HashMap<String, String> params = new HashMap<>();
        setPaymentRequestParameters(createCheckoutSessionRequest, params);
        if (createCheckoutSessionRequest.getTerminals() != null) {
            addTerminals(params, createCheckoutSessionRequest.getTerminals());
        }
        if (createCheckoutSessionRequest.getRiskManagerPolicyGroup() != null) {
            addParam(params, "config[risk_manager_policy_group]", createCheckoutSessionRequest.getRiskManagerPolicyGroup());
        }
        if (createCheckoutSessionRequest.getRiskManagerPolicy() != null) {
            addParam(params, "config[risk_manager_policy]", createCheckoutSessionRequest.getRiskManagerPolicy());
        }
        if (createCheckoutSessionRequest.getMaxConversionPolicyGroup() != null) {
            addParam(params, "config[max_conversion_policy_group]", createCheckoutSessionRequest.getMaxConversionPolicyGroup());
        }
        if (createCheckoutSessionRequest.getMaxConversionPolicy() != null) {
            addParam(params, "config[max_conversion_policy]", createCheckoutSessionRequest.getMaxConversionPolicy());
        }
        if (createCheckoutSessionRequest.getProfileGroup() != null) {
            addParam(params, "config[profile_group]", createCheckoutSessionRequest.getProfileGroup());
        }
        if (createCheckoutSessionRequest.getProfileId() != null) {
            addParam(params, "config[profile_id]", createCheckoutSessionRequest.getProfileId());
        }

        return checkoutSession(apiUrl, params);
    }

    public CheckoutSessionResponse updateCheckoutSession(UpdateCheckoutSessionRequest updateCheckoutSessionRequest) throws PensioAPIException
    {
        if (updateCheckoutSessionRequest == null || updateCheckoutSessionRequest.sessionId() == null) {
            throw new PensioAPIException("updateCheckoutSessionRequest.sessionId cannot be null for updateCheckoutSession");
        }
        if (updateCheckoutSessionRequest.status() == null) {
            throw new PensioAPIException("updateCheckoutSessionRequest.sessionStatus cannot be null for updateCheckoutSession");
        }

        String apiUrl = "checkoutSession/" + updateCheckoutSessionRequest.sessionId();

        HashMap<String, String> params = new HashMap<>();
        addParam(params, "session_status", updateCheckoutSessionRequest.status().name());

        return checkoutSession(apiUrl, params);
    }

    private void addTerminals(HashMap<String, String> params, List<String> terminals)
    {
        int idx = 0;
        for(String terminal : terminals)
        {
            addParam(params, "terminals["+idx+"]", terminal);
            idx++;
        }
    }

    private CheckoutSessionResponse checkoutSession(String apiUrl, HashMap<String, String> params) throws PensioAPIException {
        APIResponse response = getAPIResponse(apiUrl, HttpMethod.POST, params);
        return mapCheckoutSessionResponse(response.getBody().getSession());
    }

    static CheckoutSessionResponse mapCheckoutSessionResponse(Session session) {
        CheckoutSessionResponse out = new CheckoutSessionResponse();
        if (session == null) {
            return out;
        }
        out.setSessionId(session.getId());
        out.setSessionStatus(SessionStatus.valueOf(session.getStatus()));
        if (session.getSupportedTerminals() != null) {
            out.setSupportedTerminals(new java.util.ArrayList<>(session.getSupportedTerminals().getTerminal()));
        }
        return out;
    }

	protected String getAppAPIPath()
	{
		return "merchant/API/";
	}

}
