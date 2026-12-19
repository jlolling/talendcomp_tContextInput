package de.jlo.talendcomp.context;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;

import org.junit.Test;

public class TestTypeUtil {
	
	@Test
	public void testConvertToDate() throws Exception {
		String dateStr = "2019-02-23 23:44:01.123";
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		Date expected = sdf.parse(dateStr);
		Date actual = TypeUtil.convertToDate(dateStr);
		assertEquals(expected, actual);
		dateStr = "dd.MM.yyyy HH:mm:ss.SSS;23.02.2019 23:44:01.123";
		actual = TypeUtil.convertToDate(dateStr);
		assertEquals(expected, actual);
	}

	private static void assertDate(String expected, String value) throws Exception {
		assertEquals(value, expected, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(TypeUtil.convertToDate(value)));
	}

	@Test
	public void testConvertToDateFormats() throws Exception {
		assertDate("2024-12-25 00:00:00.000", "2024-12-25");
		assertDate("2024-12-25 00:00:00.000", "25/12/2024");
		assertDate("2024-12-25 00:00:00.000", "25.12.24");
		assertDate("2024-12-25 00:00:00.000", "dd-MM-yyyy;2024-12-25");
		assertDate("2024-12-25 12:30:00.000", "2024-12-25 12:30");
		assertDate("2024-12-25 10:15:30.000", "2024-12-25T10:15:30");
		assertDate("2024-12-25 10:15:30.500", "2024-12-25 10:15:30.5");
		// Talend stores the pattern in front of the value
		assertDate("2024-12-25 10:15:30.000", "yyyy-MM-dd HH:mm:ss;2024-12-25 10:15:30");
		assertThrows(Exception.class, () -> TypeUtil.convertToDate("dd.MM.yyyy;31.02.2024"));
		assertThrows(Exception.class, () -> TypeUtil.convertToDate("abc"));
	}

	@Test
	public void testPatternDoesNotInfluenceOtherVariables() throws Exception {
		assertDate("2024-05-04 00:00:00.000", "dd/MM/yyyy;04/05/2024");
		assertDate("2024-04-05 00:00:00.000", "04/05/2024");
	}

	@Test
	public void testConvertToDateWithTimeZone() throws Exception {
		Instant expected = Instant.parse("2024-12-25T10:15:30Z");
		assertEquals(expected, TypeUtil.convertToDate("2024-12-25T10:15:30Z").toInstant());
		assertEquals(expected, TypeUtil.convertToDate("2024-12-25T15:15:30+05:00").toInstant());
		assertEquals(expected, TypeUtil.convertToDate("yyyy-MM-dd'T'HH:mm:ssXXX;2024-12-25T15:15:30+05:00").toInstant());
	}

	@Test
	public void testConvertToNumber() throws Exception {
		assertEquals(Integer.valueOf(42), TypeUtil.convertToInteger("42"));
		assertEquals(Integer.valueOf(-42), TypeUtil.convertToInteger(" -42 "));
		assertEquals(Integer.valueOf(1234), TypeUtil.convertToInteger("1,234"));
		assertEquals(Integer.valueOf(12), TypeUtil.convertToInteger("12.7"));
		assertEquals(Integer.valueOf(Integer.MIN_VALUE), TypeUtil.convertToInteger("-2147483648"));
		assertEquals(Double.valueOf(1.5), TypeUtil.convertToDouble("1.5"));
		assertEquals(Double.valueOf(100000), TypeUtil.convertToDouble("1e5"));
		assertEquals(Double.valueOf(Double.NaN), TypeUtil.convertToDouble("NaN"));
		assertEquals(new BigDecimal("1234.50"), TypeUtil.convertToBigDecimal("1,234.50"));
		assertNull(TypeUtil.convertToInteger(""));
		assertNull(TypeUtil.convertToDouble(""));
		assertNull(TypeUtil.convertToBigDecimal(""));
	}

	@Test
	public void testNotANumberFails() {
		for (String text : new String[] {"abc", "12abc", "1,5", "1.2.3", "-", " "}) {
			assertThrows(text, Exception.class, () -> TypeUtil.convertToInteger(text));
			assertThrows(text, Exception.class, () -> TypeUtil.convertToLong(text));
			assertThrows(text, Exception.class, () -> TypeUtil.convertToShort(text));
			assertThrows(text, Exception.class, () -> TypeUtil.convertToDouble(text));
			assertThrows(text, Exception.class, () -> TypeUtil.convertToFloat(text));
			assertThrows(text, Exception.class, () -> TypeUtil.convertToBigDecimal(text));
		}
	}

	@Test
	public void testOutOfRangeFails() {
		for (Object value : new Object[] {"99999999999", "2147483648", "-2147483649", 99999999999L, Double.NaN}) {
			assertThrows(String.valueOf(value), Exception.class, () -> TypeUtil.convertToInteger(value));
		}
	}

}
