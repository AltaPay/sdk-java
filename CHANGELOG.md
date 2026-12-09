# Changelog
All notable changes to this project will be documented in this file.

## [3.1.33]
- Added optional `ProfileInstrument` (`ProfileGroup`, `ProfileId`, `InstrumentId`) element to `Transaction` in `APIResponse.xsd` and regenerated JAXB models.

## [3.1.32]
- Added `profileGroup`, `profileId`, and `instrumentId` fields to `PaymentRequestConfig` and serialized them as `config[profile_group]`, `config[profile_id]`, and `config[instrument_id]` on `createPaymentRequest` (and `PaymentRequest`-based calls).

## [3.1.31]
- Added `profile_group` and `profile_id` configuration parameters to `createCheckoutSession` API call.
- Fixed configuration parameters mapping to be resolved in the gateway: `risk_manager_policy_group`, `risk_manager_policy`, `max_conversion_policy_group`, `max_conversion_policy`

## [3.1.30]
- Added `estimatedAmount` to `paymentRequest` and `ReserveSubscriptionChargeRequest`.

## [3.1.29]
- Added `ProfileGroups` element (`ProfileGroups` with `ProfileGroup` elements) to `Terminal` in `getTerminals` API response to indicate configuration groups.

## [3.1.28]
- Added `Group` (`AcquirerTransactionDataGroup` with `Entry` elements) to `AcquirerTransactionData` in API response. Used for the `destinationText` group carrying acquirer destination texts, e.g. `<Group name="destinationText"><Entry key="IssuerOption">003101</Entry></Group>`. A group may contain several entries with the same key.

## [3.1.27]
- Added custom acquirer attributes (`Attribute` of type `AcquirerAttribute`) to `AcquirerTransactionData` in API response.
- Removed `Group` (`AcquirerTransactionDataGroup`) from `AcquirerTransactionData` in API response schema as parameters are scenario-dependent and not all of them could be used in the transaction.

## [3.1.26]
- `AcquirerTransactionData.getAll()` now returns `Map<String, Map<String, List<String>>>` instead of `Map<String, Map<String, String>>`. A `(group, key)` pair holds a list of values, and `add` appends rather than overwrites, so a repeated key keeps every value it was given.
- `acquirerTransactionData` parameters are emitted as `acquirerTransactionData[group][key]` for a single value and `acquirerTransactionData[group][key][0]`, `[1]`, ... for two or more. Single values keep the previous unindexed form, so existing integrations are unaffected on the wire.

## [3.1.25]
- Added `Metadatas` node with `Metadata` and `KeyValue` elements to `Terminal` in `getTerminals` API response.

## [3.1.24]
- Added `Processor` field to `Transaction` in API response, exposing the name of the payment processor handling the transaction.

## [3.1.23]
- Extend `AcquirerTransactionData` with `MerchantIdentifier` attribute

## [3.1.22]
- Added `saleInvoiceNumber` support to `PaymentRequest` and mapped `sale_invoice_number` parameter in `PensioMerchantAPI`.

## [3.1.21]
- Added `riskManager` and `maxConversion` objects to `configuration` to /createCheckoutSession endpoint.

## [3.1.20]
- Added `MerchantErrorMessage` and `MerchantErrorCode` fields to `Transaction` in API response, exposing the failure reason and error code for failed/declined payments.
- Added credit card schemes section on `/getTerminals` for `CreditCard` terminals.

## [3.1.19]
- Changed `CardType` values for the `CardInformation` `Type` element to the BIN interchange group classifications: `Consumer Credit`, `Consumer Debit`, `Corporate Credit`, `Corporate Debit`.

## [3.1.18]
- Added possibility to pass client browser data in `MerchantApi` to support 3DS processing for wallet nontokenized flow (eg. GooglePay from desktop browser).

## [3.1.17]
- Added optional `Type` element (`CardType`: `CREDIT`, `DEBIT`, `CHARGE_CARD`) to `CardInformation` in API responses, exposing the card type derived from the BIN interchange group.

## [3.1.16]
- Added identifier attribute on `MethodConfig` in `/getTerminals`. Fix content of `MethodConfig` to support different configuration (unbounded), based on the gateway response.

## [3.1.15]
- Added `SupportedTerminals` (list of `Terminal` titles) to `Session` in `/createCheckoutSession` and `/updateCheckoutSession` API responses, and corresponding nullable `List<String> supportedTerminals` field on `CheckoutSessionResponse`. Allows consumers to learn which terminals successfully initialised an external session (or didn't require one) in the checkout session, so that unsupported payment methods can be filtered out. Backward compatible: field is `null` when the gateway omits the element.

## [3.1.14]
- Added `AcquirerTransactionData`

## [3.1.13]
- Added `terminal' field to `ChargeSubscriptionRequest` and `ReserveSubscriptionChargeRequest` in `MerchantAPI` to support charging subscription with specific terminal

## [3.1.12]
- Added `AuthorisationCode` field to `Transaction` in API response

## [3.1.11]
- Added `Schemes` element to `Terminal` in `/getTerminals` API response, carrying the per-terminal supported card schemes and dual-brand pairs (`DualBrandPair` with `schemeA`, `schemeB`, `default` attributes)

## [3.1.10]
- Add `source` parameter to Apple Pay request data to support APPLE_PAY_JS_API / PASSKIT scenarios 

## [3.1.9]
- Updated `APIResponse.xsd` to include `DeviceId`, replaced  `DeviceInfo` and `GeolocationInfo` in `CustomerInfo` with `DeviceId`

## [3.1.8]
- Updated `APIResponse.xsd` to include `DeviceInfo` and `GeolocationInfo`

## [3.1.7]
- Added `DeviceInfo` and `GeolocationInfo` to `CustomerInfo` for enhanced customer data in API requests

## [3.1.6]
- Update values for `SessionStatus`

## [3.1.5]
- Restore backward compatibility to the gateway version for cardWallet/session and cardWallet/authorize API methods

## [3.1.4]
- Added new method to Merchant API `authenticate` 

## [3.1.3]
- Enhanced interface of the endpoint cardWallet/authorize to pass payment identifier created in the previous step of setting wallet session
- Change `CreateCheckoutSessionRequest` to be `PaymentRequest` based
- Added `UniqueId` to `ReconciliationIdentifier`
- Added `FormTemplates` field to `Terminal` in `/getTerminals` API response 

## [3.1.2]
- Added new methods to Merchant API `createCheckoutSession` and `updateCheckoutSession`
- Enhanced interface of the endpoint cardWallet/session to pass create payment request params
- Added `sessionId` for `MerchantAPI` operations:
    - `createPaymentRequest`
    - `reservation`

## [3.0.3]

- Fix maven publishing

## [3.0.2]

- Added support for `dynamic_descriptor` for `MerchantAPI` operations:
  - `createPaymentRequest`
  - `reservation`
  - `chargeSubscription`
  - `reserveSubscriptionCharge`

## [3.0.1]

- Update to Jakarta 10 and Java 17

## [2.0.7]

- Added `organisationName`, `organisationEntityType`, `organisationVatId`  field to `CustomerInfo` in API responses
- Added `Firstname`, `Lastname`, `CardHolderName` fields to `CustomerInfo` in API responses
- Added `orderId` and `returnUrl` fields to `Body` in API responses
- Added `MethodConfigurations` field to `Terminal` in API responses
- Added `ExtraData` field to `Funding` in API responses

## [2.0.6]

- Added `organisationName` field to `CustomerInfo` in API requests
- Added `organisationEntityType` field to `CustomerInfo` in API requests
- Added `organisationVatId` field to `CustomerInfo` in API requests

## [2.0.5]

- Fix typo in mapping recipient's `BirthDate` and `Gender` fields

## [2.0.4]

- Add `Recipient` information to `PaymentRequest`
- Add `AccountIdentifier` to `CustomerInfo`

## [2.0.3]

- Add `AuthorisationExpiryDate` to `Transaction`

## [2.0.2]

- Add `Authentication` entity to `Transaction` 

## [2.0.1]

- Update java compilation version to 17
- Migrate build from Ant to Gradle
- Use transitive dependencies instead of embedded ones in jar

## [1.0.25]

- Add `callback_ok` and `callback_fail` for subscription endpoints.

## [1.0.24]

- Add `transaction_info` for subscription endpoints
- Use new `payments` endpoint for fetching transactions

## [1.0.23]

- Add birthdate to customer information in Merchant API

## [1.0.22]

- Add browser information to Processor API
- Add 3DSv2 data to Processor API

## [1.0.21]

- Add agreement configuration to Processor API

## [1.0.20]

- Fix optional discount field handling

## [1.0.19]

- Fix multi-threading issues while parsing XML documents 

## [1.0.18]

- Restores `Description` in `/getTerminals` response to be able to customize the display of payment methods (originally introduced in 1.0.15)

## [1.0.17]

- Exposes `Translations` in `/getTerminals` response in order to support custom field translations per language

## [1.0.16]

- Exposes `SupportedPrimaryPaymentAuthTypes` in `/getTerminals` response in order to filter out payment methods not matched with auth type from session

## [1.0.15]

- Exposes `LogoUrl` and `Description` in `/getTerminals` response to be able to customize the display of payment methods

## [1.0.14]

- Add `productUrl` field to `OrderLine` to be included in /createPaymentRequest

## [1.0.13]

- Exposes `ShopName` in `/getTerminals` response to be able to filter payment methods by shop name

## [1.0.12]

- Add `retentionParameter` field to `AgreementConfig`

## [1.0.11]

- Exposes `SupportedAgreementTypes` in `/getTerminals` response in order filter out non-agreement payment methods if session relates to agreement payment type


## [1.0.10]

- Exposes `appUrl` in `/createPaymentRequest` response in order to support app redirect for mobile requests

## [1.0.9]

- Exposes `Products` in `/getTerminals` in order to support multi-product payment providers

## [1.0.8]

- Exposes `CanUseCredit` and `CanIssueNewCredit` in `/getTerminals` to comply with the newest Finnish Consumer protection act changes

## [1.0.7]

- Fixes for retrieving PrimaryMethod object in Terminal

## [1.0.6]

- Support for PrimaryMethod object in Terminal

## [1.0.5]

- Supports API changes for getTerminals

## [1.0.4]

- Supports API changes from 20230412
- Support enforced HTTP methods

## [1.0.3]

- Supports API changes from 20221026
- Support new `method` list in `/getTerminals`

## [1.0.2]

- Add support for Apple Pay
- Add support for new 'Agreements Engine' parameters

## [1.0.1]

- Update format of the User-Agent header

## [1.0.0]

- Supports API changes from 20210324
- Add support to agreements using agreement_type

