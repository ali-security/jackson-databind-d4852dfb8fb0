package com.fasterxml.jackson.databind.deser.dos;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.UUID;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

public class DeepArrayWrappingForDeser3590Test extends BaseMapTest
{
    // 05-Sep-2022, tatu: Before fix, failed with 5000
    private final static int TOO_DEEP_NESTING = 12;
    private final static int NOT_TOO_DEEP_NESTING = 9;
    // Exploit-sized document: before fix, caused StackOverflowError
    private final static int EXPLOIT_NESTING = 9999;

    private final ObjectMapper MAPPER = newObjectMapper()
            .enable(DeserializationFeature.UNWRAP_SINGLE_VALUE_ARRAYS);

    private final static String TOO_DEEP_DOC = _nestedDoc(TOO_DEEP_NESTING, "[ ", "] ", "123");
    private final static String EXPLOIT_DOC = _nestedDoc(EXPLOIT_NESTING, "[ ", "] ", "123");

    public void testArrayWrappingForBoolean() throws Exception
    {
        _testArrayWrappingFor(Boolean.class);
        _testArrayWrappingFor(Boolean.TYPE);
    }

    public void testArrayWrappingForByte() throws Exception
    {
        _testArrayWrappingFor(Byte.class);
        _testArrayWrappingFor(Byte.TYPE);
    }

    public void testArrayWrappingForShort() throws Exception
    {
        _testArrayWrappingFor(Short.class);
        _testArrayWrappingFor(Short.TYPE);
    }

    public void testArrayWrappingForInt() throws Exception
    {
        _testArrayWrappingFor(Integer.class);
        _testArrayWrappingFor(Integer.TYPE);
    }

    public void testArrayWrappingForLong() throws Exception
    {
        _testArrayWrappingFor(Long.class);
        _testArrayWrappingFor(Long.TYPE);
    }

    public void testArrayWrappingForFloat() throws Exception
    {
        _testArrayWrappingFor(Float.class);
        _testArrayWrappingFor(Float.TYPE);
    }

    public void testArrayWrappingForDouble() throws Exception
    {
        _testArrayWrappingFor(Double.class);
        _testArrayWrappingFor(Double.TYPE);
    }

    public void testArrayWrappingForDate() throws Exception
    {
        _testArrayWrappingFor(Date.class);
    }

    public void testArrayWrappingForOtherScalars() throws Exception
    {
        _testArrayWrappingFor(Character.class);
        _testArrayWrappingFor(Character.TYPE);
        _testArrayWrappingFor(String.class);
        _testArrayWrappingFor(BigDecimal.class);
        _testArrayWrappingFor(BigInteger.class);
        _testArrayWrappingFor(Number.class);
        _testArrayWrappingFor(UUID.class);
        _testArrayWrappingFor(ABC.class);
        _testArrayWrappingFor(StackTraceElement.class);
    }

    // Deeply nested wrapper Arrays for elements of primitive arrays
    public void testArrayWrappingForPrimitiveArrayElements() throws Exception
    {
        _testArrayWrappingFor(boolean[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(boolean[].class, "[ " + EXPLOIT_DOC + " ]");
        _testArrayWrappingFor(short[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(short[].class, "[ " + EXPLOIT_DOC + " ]");
        _testArrayWrappingFor(int[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(int[].class, "[ " + EXPLOIT_DOC + " ]");
        _testArrayWrappingFor(long[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(long[].class, "[ " + EXPLOIT_DOC + " ]");
        _testArrayWrappingFor(float[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(float[].class, "[ " + EXPLOIT_DOC + " ]");
        _testArrayWrappingFor(double[].class, "[ " + TOO_DEEP_DOC + " ]");
        _testArrayWrappingFor(double[].class, "[ " + EXPLOIT_DOC + " ]");
    }

    // Deeply nested wrapper Arrays for primitive-valued POJO properties
    public void testArrayWrappingForPointProperty() throws Exception
    {
        _testArrayWrappingFor(Point.class, "{\"x\":" + TOO_DEEP_DOC + ",\"y\":1}");
        _testArrayWrappingFor(Point.class, "{\"x\":" + EXPLOIT_DOC + ",\"y\":1}");
    }

    public void testArrayWrappingForPoint() throws Exception
    {
        try {
            MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[[[[[3]]]]]]]]]]]]]}]]]]]]", Point.class);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }

    public void testArrayWrappingForPointPass() throws Exception
    {
        Point p = MAPPER.readValue("[[[[[[{\"x\":[[[[[[[5]]]]]]],\"y\":[[[[[[[[[3]]]]]]]]]}]]]]]]", Point.class);
        assertEquals(5, p.x);
        assertEquals(3, p.y);
    }

    // Limited nesting must still be supported
    public void testArrayWrappingNotTooDeepPass() throws Exception
    {
        final String doc = _nestedDoc(NOT_TOO_DEEP_NESTING, "[ ", "] ", "123");
        assertEquals(Integer.valueOf(123), MAPPER.readValue(doc, Integer.class));
        assertEquals(Integer.valueOf(123), MAPPER.readValue(doc, Integer.TYPE));
        assertEquals(Long.valueOf(123L), MAPPER.readValue(doc, Long.class));
        assertEquals(Long.valueOf(123L), MAPPER.readValue(doc, Long.TYPE));
        assertEquals(Double.valueOf(123.0), MAPPER.readValue(doc, Double.TYPE));
        assertEquals("123", MAPPER.readValue(doc, String.class));
        assertEquals(new BigDecimal("123"), MAPPER.readValue(doc, BigDecimal.class));
        assertEquals(123L, MAPPER.readValue(doc, Date.class).getTime());
        int[] ints = MAPPER.readValue("[ " + doc + " ]", int[].class);
        assertEquals(1, ints.length);
        assertEquals(123, ints[0]);
        // and limit is not cumulative across sibling values
        Point p = MAPPER.readValue("{\"x\":" + doc + ",\"y\":" + doc + "}", Point.class);
        assertEquals(123, p.x);
        assertEquals(123, p.y);
    }

    private void _testArrayWrappingFor(Class<?> cls) throws Exception
    {
        _testArrayWrappingFor(cls, TOO_DEEP_DOC);
        _testArrayWrappingFor(cls, EXPLOIT_DOC);
    }

    private void _testArrayWrappingFor(Class<?> cls, String doc) throws Exception
    {
        try {
            MAPPER.readValue(doc, cls);
            fail("Should not pass");
        } catch (MismatchedInputException e) {
            verifyException(e, "Cannot deserialize");
            verifyException(e, "nested Arrays not allowed");
        }
    }

    private static String _nestedDoc(int nesting, String open, String close, String content) {
        StringBuilder sb = new StringBuilder(nesting * (open.length() + close.length()));
        for (int i = 0; i < nesting; ++i) {
            sb.append(open);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        sb.append("\n").append(content).append("\n");
        for (int i = 0; i < nesting; ++i) {
            sb.append(close);
            if ((i & 31) == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

}
