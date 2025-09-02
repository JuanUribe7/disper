package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.lang.reflect.Method;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PayoutEntityTest {

    @Test
    void testDefaultConstructor() {
        DisbursementEntity entity = new DisbursementEntity();

        assertNotNull(entity);
        assertNull(entity.getNit());
        assertNull(entity.getRequestId());
        assertNull(entity.getOriginDateTime());
        assertNull(entity.getDispersionDateTime());
        assertNull(entity.getCreatedAtDateTime());
        assertNull(entity.getDispersionReference());
        assertNull(entity.getSprintNumberOfTransactions());
        assertNull(entity.getTotalAmount());
        assertNull(entity.getOrigin());
        assertNull(entity.getxForwarderFor());
        assertNull(entity.getDebtor());
        assertNull(entity.getAccount());
    }

    @Test
    void testParameterizedConstructor() {
        String nit = "123456789";
        String requestId = "req-123";
        String originDateTime = "2025-08-28T10:00:00";
        String dispersionDateTime = "2025-08-28T10:05:00";
        String createdAtDateTime = "2025-08-28T10:10:00";
        String dispersionReference = "ref-123";
        Integer sprintNumberOfTransactions = 5;
        BigDecimal totalAmount = new BigDecimal("1000.00");
        String origin = "test-origin";
        String xForwarderFor = "192.168.1.1";
        ContactEntity debtor = new ContactEntity();
        AccountEntity account = new AccountEntity();

        DisbursementEntity entity = new DisbursementEntity(
            nit, requestId, originDateTime, dispersionDateTime, createdAtDateTime,
            dispersionReference, sprintNumberOfTransactions, totalAmount,
            origin, xForwarderFor, debtor, account
        );

        assertEquals(nit, entity.getNit());
        assertEquals(requestId, entity.getRequestId());
        assertEquals(originDateTime, entity.getOriginDateTime());
        assertEquals(dispersionDateTime, entity.getDispersionDateTime());
        assertEquals(createdAtDateTime, entity.getCreatedAtDateTime());
        assertEquals(dispersionReference, entity.getDispersionReference());
        assertEquals(sprintNumberOfTransactions, entity.getSprintNumberOfTransactions());
        assertEquals(totalAmount, entity.getTotalAmount());
        assertEquals(origin, entity.getOrigin());
        assertEquals(xForwarderFor, entity.getxForwarderFor());
        assertEquals(debtor, entity.getDebtor());
        assertEquals(account, entity.getAccount());
    }

    @Test
    void testNitGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String nit = "987654321";

        entity.setNit(nit);

        assertEquals(nit, entity.getNit());
    }

    @Test
    void testRequestIdGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String requestId = "req-456";

        entity.setRequestId(requestId);

        assertEquals(requestId, entity.getRequestId());
    }

    @Test
    void testOriginDateTimeGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String originDateTime = "2025-08-28T15:30:00";

        entity.setOriginDateTime(originDateTime);

        assertEquals(originDateTime, entity.getOriginDateTime());
    }

    @Test
    void testDispersionDateTimeGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String dispersionDateTime = "2025-08-28T15:35:00";

        entity.setDispersionDateTime(dispersionDateTime);

        assertEquals(dispersionDateTime, entity.getDispersionDateTime());
    }

    @Test
    void testCreatedAtDateTimeGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String createdAtDateTime = "2025-08-28T15:40:00";

        entity.setCreatedAtDateTime(createdAtDateTime);

        assertEquals(createdAtDateTime, entity.getCreatedAtDateTime());
    }

    @Test
    void testDispersionReferenceGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String dispersionReference = "ref-789";

        entity.setDispersionReference(dispersionReference);

        assertEquals(dispersionReference, entity.getDispersionReference());
    }

    @Test
    void testSprintNumberOfTransactionsGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        Integer sprintNumberOfTransactions = 10;

        entity.setSprintNumberOfTransactions(sprintNumberOfTransactions);

        assertEquals(sprintNumberOfTransactions, entity.getSprintNumberOfTransactions());
    }

    @Test
    void testTotalAmountGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        BigDecimal totalAmount = new BigDecimal("2500.75");

        entity.setTotalAmount(totalAmount);

        assertEquals(totalAmount, entity.getTotalAmount());
    }

    @Test
    void testOriginGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String origin = "mobile-app";

        entity.setOrigin(origin);

        assertEquals(origin, entity.getOrigin());
    }

    @Test
    void testXForwarderForGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        String xForwarderFor = "10.0.0.1";

        entity.setxForwarderFor(xForwarderFor);

        assertEquals(xForwarderFor, entity.getxForwarderFor());
    }

    @Test
    void testDebtorGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        ContactEntity debtor = new ContactEntity("Address", "12345", "001", "City", "CO", "123456789", "test@test.com");

        entity.setDebtor(debtor);

        assertEquals(debtor, entity.getDebtor());
    }

    @Test
    void testAccountGetterAndSetter() {
        DisbursementEntity entity = new DisbursementEntity();
        AccountEntity account = new AccountEntity("CU-123", "FI-001", "SAVINGS", "1234567890", "5");

        entity.setAccount(account);

        assertEquals(account, entity.getAccount());
    }

    @Test
    void testNullValues() {
        DisbursementEntity entity = new DisbursementEntity();

        entity.setNit(null);
        entity.setRequestId(null);
        entity.setOriginDateTime(null);
        entity.setDispersionDateTime(null);
        entity.setCreatedAtDateTime(null);
        entity.setDispersionReference(null);
        entity.setSprintNumberOfTransactions(null);
        entity.setTotalAmount(null);
        entity.setOrigin(null);
        entity.setxForwarderFor(null);
        entity.setDebtor(null);
        entity.setAccount(null);

        assertNull(entity.getNit());
        assertNull(entity.getRequestId());
        assertNull(entity.getOriginDateTime());
        assertNull(entity.getDispersionDateTime());
        assertNull(entity.getCreatedAtDateTime());
        assertNull(entity.getDispersionReference());
        assertNull(entity.getSprintNumberOfTransactions());
        assertNull(entity.getTotalAmount());
        assertNull(entity.getOrigin());
        assertNull(entity.getxForwarderFor());
        assertNull(entity.getDebtor());
        assertNull(entity.getAccount());
    }

    @Test
    void testZeroAndNegativeNumbers() {
        DisbursementEntity entity = new DisbursementEntity();

        entity.setSprintNumberOfTransactions(0);
        entity.setTotalAmount(BigDecimal.ZERO);

        assertEquals(0, entity.getSprintNumberOfTransactions());
        assertEquals(BigDecimal.ZERO, entity.getTotalAmount());

        entity.setSprintNumberOfTransactions(-1);
        entity.setTotalAmount(new BigDecimal("-100.00"));

        assertEquals(-1, entity.getSprintNumberOfTransactions());
        assertEquals(new BigDecimal("-100.00"), entity.getTotalAmount());
    }

    @Test
    void testEmptyStrings() {
        DisbursementEntity entity = new DisbursementEntity();

        entity.setNit("");
        entity.setRequestId("");
        entity.setOriginDateTime("");
        entity.setDispersionDateTime("");
        entity.setCreatedAtDateTime("");
        entity.setDispersionReference("");
        entity.setOrigin("");
        entity.setxForwarderFor("");

        assertEquals("", entity.getNit());
        assertEquals("", entity.getRequestId());
        assertEquals("", entity.getOriginDateTime());
        assertEquals("", entity.getDispersionDateTime());
        assertEquals("", entity.getCreatedAtDateTime());
        assertEquals("", entity.getDispersionReference());
        assertEquals("", entity.getOrigin());
        assertEquals("", entity.getxForwarderFor());
    }

    @Test
    void testDynamoDbBeanAnnotation() {
        assertTrue(DisbursementEntity.class.isAnnotationPresent(DynamoDbBean.class));
    }

    @Test
    void testNitPartitionKeyAnnotation() throws NoSuchMethodException {
        Method getNitMethod = DisbursementEntity.class.getMethod("getNit");
        assertTrue(getNitMethod.isAnnotationPresent(DynamoDbPartitionKey.class));
        assertTrue(getNitMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getNitMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("nit", attribute.value());
    }

    @Test
    void testRequestIdSortKeyAnnotation() throws NoSuchMethodException {
        Method getRequestIdMethod = DisbursementEntity.class.getMethod("getRequestId");
        assertTrue(getRequestIdMethod.isAnnotationPresent(DynamoDbSortKey.class));
        assertTrue(getRequestIdMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getRequestIdMethod.getAnnotation(DynamoDbAttribute.class);
        assertNotNull(attribute);
        assertEquals("requestId", attribute.value());
    }

    @Test
    void testOriginDateTimeAnnotation() throws NoSuchMethodException {
        Method getOriginDateTimeMethod = DisbursementEntity.class.getMethod("getOriginDateTime");
        assertTrue(getOriginDateTimeMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getOriginDateTimeMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("originDateTime", attribute.value());
    }

    @Test
    void testDispersionDateTimeAnnotation() throws NoSuchMethodException {
        Method getDispersionDateTimeMethod = DisbursementEntity.class.getMethod("getDispersionDateTime");
        assertTrue(getDispersionDateTimeMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getDispersionDateTimeMethod.getAnnotation(DynamoDbAttribute.class);
        assertNotNull(attribute);
        assertEquals("dispersionDateTime", attribute.value());
    }

    @Test
    void testCreatedAtDateTimeAnnotation() throws NoSuchMethodException {
        Method getCreatedAtDateTimeMethod = DisbursementEntity.class.getMethod("getCreatedAtDateTime");
        assertTrue(getCreatedAtDateTimeMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getCreatedAtDateTimeMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("createdAtDateTime", attribute.value());
    }

    @Test
    void testDispersionReferenceAnnotation() throws NoSuchMethodException {
        Method getDispersionReferenceMethod = DisbursementEntity.class.getMethod("getDispersionReference");
        assertTrue(getDispersionReferenceMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getDispersionReferenceMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("dispersionReference", attribute.value());
    }

    @Test
    void testSprintNumberOfTransactionsAnnotation() throws NoSuchMethodException {
        Method getSprintNumberOfTransactionsMethod = DisbursementEntity.class.getMethod("getSprintNumberOfTransactions");
        assertTrue(getSprintNumberOfTransactionsMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getSprintNumberOfTransactionsMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("sprintNumberOfTransactions", attribute.value());
    }

    @Test
    void testTotalAmountAnnotation() throws NoSuchMethodException {
        Method getTotalAmountMethod = DisbursementEntity.class.getMethod("getTotalAmount");
        assertTrue(getTotalAmountMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getTotalAmountMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("totalAmount", attribute.value());
    }

    @Test
    void testOriginAnnotation() throws NoSuchMethodException {
        Method getOriginMethod = DisbursementEntity.class.getMethod("getOrigin");
        assertTrue(getOriginMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getOriginMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("Origin", attribute.value());
    }

    @Test
    void testXForwarderForAnnotation() throws NoSuchMethodException {
        Method getXForwarderForMethod = DisbursementEntity.class.getMethod("getxForwarderFor");
        assertTrue(getXForwarderForMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getXForwarderForMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("X-Forwarded-For", attribute.value());
    }

    @Test
    void testDebtorAnnotation() throws NoSuchMethodException {
        Method getDebtorMethod = DisbursementEntity.class.getMethod("getDebtor");
        assertTrue(getDebtorMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getDebtorMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("debtor", attribute.value());
    }

    @Test
    void testAccountAnnotation() throws NoSuchMethodException {
        Method getAccountMethod = DisbursementEntity.class.getMethod("getAccount");
        assertTrue(getAccountMethod.isAnnotationPresent(DynamoDbAttribute.class));

        DynamoDbAttribute attribute = getAccountMethod.getAnnotation(DynamoDbAttribute.class);
        assertEquals("digitalToken", attribute.value());
    }

    @Test
    void testLargeNumbers() {
        DisbursementEntity entity = new DisbursementEntity();
        Integer largeSprintNumber = Integer.MAX_VALUE;
        BigDecimal largeTotalAmount = new BigDecimal("999999999999999.99");

        entity.setSprintNumberOfTransactions(largeSprintNumber);
        entity.setTotalAmount(largeTotalAmount);

        assertEquals(largeSprintNumber, entity.getSprintNumberOfTransactions());
        assertEquals(largeTotalAmount, entity.getTotalAmount());
    }

    @Test
    void testSpecialCharactersInStrings() {
        DisbursementEntity entity = new DisbursementEntity();
        String specialChars = "àáâãäåæçèéêëìíîïñòóôõöøùúûüýÿ@#$%^&*()_+{}|:<>?[]\\;'\",./-=`~";

        entity.setNit(specialChars);
        entity.setRequestId(specialChars);
        entity.setOriginDateTime(specialChars);
        entity.setDispersionDateTime(specialChars);
        entity.setCreatedAtDateTime(specialChars);
        entity.setDispersionReference(specialChars);
        entity.setOrigin(specialChars);
        entity.setxForwarderFor(specialChars);

        assertEquals(specialChars, entity.getNit());
        assertEquals(specialChars, entity.getRequestId());
        assertEquals(specialChars, entity.getOriginDateTime());
        assertEquals(specialChars, entity.getDispersionDateTime());
        assertEquals(specialChars, entity.getCreatedAtDateTime());
        assertEquals(specialChars, entity.getDispersionReference());
        assertEquals(specialChars, entity.getOrigin());
        assertEquals(specialChars, entity.getxForwarderFor());
    }

    @Test
    void testBigDecimalPrecision() {
        DisbursementEntity entity = new DisbursementEntity();
        BigDecimal preciseAmount = new BigDecimal("1234567890.123456789");

        entity.setTotalAmount(preciseAmount);

        assertEquals(preciseAmount, entity.getTotalAmount());
        assertEquals(0, preciseAmount.compareTo(entity.getTotalAmount()));
    }
}