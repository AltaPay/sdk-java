package com.pensio.api;

import com.pensio.api.generated.APIResponse;
import com.pensio.api.generated.AcquirerTransactionData;
import com.pensio.api.generated.AcquirerAttribute;
import com.pensio.api.generated.AcquirerTransactionDataEntry;
import com.pensio.api.generated.AcquirerTransactionDataGroup;
import com.pensio.api.generated.Transaction;
import com.pensio.api.generated.Terminal;
import com.pensio.api.generated.Metadatas;
import com.pensio.api.generated.Metadata;
import com.pensio.api.generated.KeyValue;
import com.pensio.api.generated.ProfileGroups;
import com.pensio.api.generated.ProfileInstrument;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PensioAPIResponseParserTest {

    @Test
    void parsesAcquirerTransactionDataOnTransaction() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-05-14T11:50:45+02:00</Date>" +
            "    <Path>API/reservation</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>1</TransactionId>" +
            "        <AcquirerTransactionData>" +
            "          <MerchantIdentifier>mid_123456</MerchantIdentifier>" +
            "          <Attribute key=\"someKey\">someValue</Attribute>" +
            "        </AcquirerTransactionData>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction t = parsed.getBody().getTransactions().getTransaction().get(0);

        AcquirerTransactionData atd = t.getAcquirerTransactionData();
        assertNotNull(atd);
        assertEquals("mid_123456", atd.getMerchantIdentifier());
        assertEquals(1, atd.getAttribute().size());

        AcquirerAttribute attribute = atd.getAttribute().get(0);
        assertEquals("someKey", attribute.getKey());
        assertEquals("someValue", attribute.getValue());

    }

    @Test
    void parsesAcquirerTransactionDataDestinationTextGroup() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-10-26T14:04:52+02:00</Date>" +
            "    <Path>API/reservation</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>1</TransactionId>" +
            "        <AcquirerTransactionData>" +
            "          <MerchantIdentifier>1893965</MerchantIdentifier>" +
            "          <Attribute key=\"someKey\">someValue</Attribute>" +
            "          <Group name=\"destinationText\">" +
            "            <Entry key=\"IssuerOption\">003101</Entry>" +
            "            <Entry key=\"IssuerOption\">113101</Entry>" +
            "          </Group>" +
            "        </AcquirerTransactionData>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        AcquirerTransactionData atd = parsed.getBody().getTransactions().getTransaction().get(0).getAcquirerTransactionData();
        assertNotNull(atd);
        assertEquals(1, atd.getAttribute().size());
        assertEquals(1, atd.getGroup().size());

        AcquirerTransactionDataGroup group = atd.getGroup().get(0);
        assertEquals("destinationText", group.getName());
        assertEquals(2, group.getEntry().size());

        AcquirerTransactionDataEntry e0 = group.getEntry().get(0);
        assertEquals("IssuerOption", e0.getKey());
        assertEquals("003101", e0.getValue());

        AcquirerTransactionDataEntry e1 = group.getEntry().get(1);
        assertEquals("IssuerOption", e1.getKey());
        assertEquals("113101", e1.getValue());
    }

    @Test
    void parsesTerminalMetadatas() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"3.1.25\">" +
            "  <Header>" +
            "    <Date>2026-09-21T11:50:45+02:00</Date>" +
            "    <Path>API/getTerminals</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Terminals>" +
            "      <Terminal>" +
            "        <Title>Test Terminal</Title>" +
            "        <ShopName>Test Shop</ShopName>" +
            "        <Country>DK</Country>" +
            "        <Metadatas>" +
            "          <Metadata>" +
            "            <KeyValue key=\"key1\">value1</KeyValue>" +
            "            <KeyValue key=\"key2\">value2</KeyValue>" +
            "          </Metadata>" +
            "        </Metadatas>" +
            "      </Terminal>" +
            "    </Terminals>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        assertNotNull(parsed.getBody().getTerminals());
        assertEquals(1, parsed.getBody().getTerminals().getTerminal().size());

        Terminal terminal = parsed.getBody().getTerminals().getTerminal().get(0);
        assertEquals("Test Terminal", terminal.getTitle());
        assertEquals("Test Shop", terminal.getShopName());
        assertEquals("DK", terminal.getCountry());

        Metadatas metadatas = terminal.getMetadatas();
        assertNotNull(metadatas);
        assertEquals(1, metadatas.getMetadata().size());

        Metadata metadata = metadatas.getMetadata().get(0);
        assertEquals(2, metadata.getKeyValue().size());

        KeyValue kv1 = metadata.getKeyValue().get(0);
        assertEquals("key1", kv1.getKey());
        assertEquals("value1", kv1.getValue());

        KeyValue kv2 = metadata.getKeyValue().get(1);
        assertEquals("key2", kv2.getKey());
        assertEquals("value2", kv2.getValue());
    }

    @Test
    void parsesTerminalProfileGroups() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"3.1.29\">" +
            "  <Header>" +
            "    <Date>2026-09-21T11:50:45+02:00</Date>" +
            "    <Path>API/getTerminals</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Terminals>" +
            "      <Terminal>" +
            "        <Title>Test Terminal</Title>" +
            "        <ShopName>Test Shop</ShopName>" +
            "        <Country>DK</Country>" +
            "        <ProfileGroups>" +
            "          <ProfileGroup>GroupA</ProfileGroup>" +
            "          <ProfileGroup>GroupB</ProfileGroup>" +
            "        </ProfileGroups>" +
            "      </Terminal>" +
            "    </Terminals>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        assertNotNull(parsed.getBody().getTerminals());
        assertEquals(1, parsed.getBody().getTerminals().getTerminal().size());

        Terminal terminal = parsed.getBody().getTerminals().getTerminal().get(0);
        ProfileGroups profileGroups = terminal.getProfileGroups();
        assertNotNull(profileGroups);
        assertEquals(2, profileGroups.getProfileGroup().size());
        assertEquals("GroupA", profileGroups.getProfileGroup().get(0));
        assertEquals("GroupB", profileGroups.getProfileGroup().get(1));
    }

    @Test
    void parsesTerminalProfileGroupsWhenEmptyOrAbsent() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"3.1.29\">" +
            "  <Header>" +
            "    <Date>2026-09-21T11:50:45+02:00</Date>" +
            "    <Path>API/getTerminals</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Terminals>" +
            "      <Terminal>" +
            "        <Title>Terminal Without ProfileGroups</Title>" +
            "      </Terminal>" +
            "      <Terminal>" +
            "        <Title>Terminal With Empty ProfileGroups</Title>" +
            "        <ProfileGroups/>" +
            "      </Terminal>" +
            "    </Terminals>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        assertNotNull(parsed.getBody().getTerminals());
        assertEquals(2, parsed.getBody().getTerminals().getTerminal().size());

        Terminal terminalWithoutProfileGroups = parsed.getBody().getTerminals().getTerminal().get(0);
        assertEquals("Terminal Without ProfileGroups", terminalWithoutProfileGroups.getTitle());
        assertEquals(null, terminalWithoutProfileGroups.getProfileGroups());

        Terminal terminalWithEmptyProfileGroups = parsed.getBody().getTerminals().getTerminal().get(1);
        assertEquals("Terminal With Empty ProfileGroups", terminalWithEmptyProfileGroups.getTitle());
        assertNotNull(terminalWithEmptyProfileGroups.getProfileGroups());
        assertEquals(0, terminalWithEmptyProfileGroups.getProfileGroups().getProfileGroup().size());
    }

    @Test
    void parsesFullProfileInstrumentOnTransaction() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>101</TransactionId>" +
            "        <ProfileInstrument>" +
            "          <ProfileGroup>GroupA</ProfileGroup>" +
            "          <ProfileId>profile-123</ProfileId>" +
            "          <InstrumentId>instrument-456</InstrumentId>" +
            "        </ProfileInstrument>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        ProfileInstrument profileInstrument = transaction.getProfileInstrument();
        assertNotNull(profileInstrument);
        assertEquals("GroupA", profileInstrument.getProfileGroup());
        assertEquals("profile-123", profileInstrument.getProfileId());
        assertEquals("instrument-456", profileInstrument.getInstrumentId());
    }

    @Test
    void parsesPartialProfileInstrumentOnTransaction() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>102</TransactionId>" +
            "        <ProfileInstrument>" +
            "          <InstrumentId>instrument-only</InstrumentId>" +
            "        </ProfileInstrument>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        ProfileInstrument profileInstrument = transaction.getProfileInstrument();
        assertNotNull(profileInstrument);
        assertNull(profileInstrument.getProfileGroup());
        assertNull(profileInstrument.getProfileId());
        assertEquals("instrument-only", profileInstrument.getInstrumentId());
    }

    @Test
    void parsesTransactionWithoutProfileInstrument() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>103</TransactionId>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        assertNull(transaction.getProfileInstrument());
    }

    @Test
    void parsesEmptyProfileInstrumentOnTransaction() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>104</TransactionId>" +
            "        <ProfileInstrument/>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        ProfileInstrument profileInstrument = transaction.getProfileInstrument();
        assertNotNull(profileInstrument);
        assertNull(profileInstrument.getProfileGroup());
        assertNull(profileInstrument.getProfileId());
        assertNull(profileInstrument.getInstrumentId());
    }

    @Test
    void parsesUnorderedProfileInstrumentElementsOnTransaction() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <ProfileInstrument>" +
            "          <InstrumentId>instrument-456</InstrumentId>" +
            "          <ProfileGroup>GroupA</ProfileGroup>" +
            "          <ProfileId>profile-123</ProfileId>" +
            "        </ProfileInstrument>" +
            "        <TransactionId>105</TransactionId>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        assertEquals("105", transaction.getTransactionId());
        ProfileInstrument profileInstrument = transaction.getProfileInstrument();
        assertNotNull(profileInstrument);
        assertEquals("GroupA", profileInstrument.getProfileGroup());
        assertEquals("profile-123", profileInstrument.getProfileId());
        assertEquals("instrument-456", profileInstrument.getInstrumentId());
    }

    @Test
    void parsesEmptyChildTagsInProfileInstrument() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>106</TransactionId>" +
            "        <ProfileInstrument>" +
            "          <ProfileGroup/>" +
            "          <ProfileId></ProfileId>" +
            "          <InstrumentId/>" +
            "        </ProfileInstrument>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        Transaction transaction = parsed.getBody().getTransactions().getTransaction().get(0);
        ProfileInstrument profileInstrument = transaction.getProfileInstrument();
        assertNotNull(profileInstrument);
        assertEquals("", profileInstrument.getProfileGroup());
        assertEquals("", profileInstrument.getProfileId());
        assertEquals("", profileInstrument.getInstrumentId());
    }

    @Test
    void parsesMultipleTransactionsWithMixedProfileInstrumentPresence() throws Exception {
        String xml =
            "<?xml version=\"1.0\"?>" +
            "<APIResponse version=\"20170228\">" +
            "  <Header>" +
            "    <Date>2026-12-09T10:00:00+01:00</Date>" +
            "    <Path>API/payments</Path>" +
            "    <ErrorCode>0</ErrorCode>" +
            "    <ErrorMessage>Success</ErrorMessage>" +
            "  </Header>" +
            "  <Body>" +
            "    <Result>Success</Result>" +
            "    <Transactions>" +
            "      <Transaction>" +
            "        <TransactionId>107</TransactionId>" +
            "        <ProfileInstrument>" +
            "          <ProfileGroup>GroupB</ProfileGroup>" +
            "          <ProfileId>profile-789</ProfileId>" +
            "        </ProfileInstrument>" +
            "      </Transaction>" +
            "      <Transaction>" +
            "        <TransactionId>108</TransactionId>" +
            "      </Transaction>" +
            "      <Transaction>" +
            "        <TransactionId>109</TransactionId>" +
            "        <ProfileInstrument>" +
            "          <InstrumentId>instrument-999</InstrumentId>" +
            "        </ProfileInstrument>" +
            "      </Transaction>" +
            "    </Transactions>" +
            "  </Body>" +
            "</APIResponse>";

        PensioMerchantAPI api = new PensioMerchantAPI("url", "username", "password");
        APIResponse parsed = api.parsePostBackXMLParameter(xml);

        assertEquals(3, parsed.getBody().getTransactions().getTransaction().size());

        Transaction t0 = parsed.getBody().getTransactions().getTransaction().get(0);
        assertNotNull(t0.getProfileInstrument());
        assertEquals("GroupB", t0.getProfileInstrument().getProfileGroup());
        assertEquals("profile-789", t0.getProfileInstrument().getProfileId());
        assertNull(t0.getProfileInstrument().getInstrumentId());

        Transaction t1 = parsed.getBody().getTransactions().getTransaction().get(1);
        assertNull(t1.getProfileInstrument());

        Transaction t2 = parsed.getBody().getTransactions().getTransaction().get(2);
        assertNotNull(t2.getProfileInstrument());
        assertNull(t2.getProfileInstrument().getProfileGroup());
        assertNull(t2.getProfileInstrument().getProfileId());
        assertEquals("instrument-999", t2.getProfileInstrument().getInstrumentId());
    }
}
