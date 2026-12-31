package org.cytoscape.file_transfer.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Calendar;
import java.util.GregorianCalendar;

import org.junit.Test;

public class SandboxUtilsTest {

	private static String modifiedTime(int year, int month, int day) throws Exception {
		final File file = File.createTempFile("SandboxUtilsTest", null);
		try {
			assertTrue(file.setLastModified(new GregorianCalendar(year, month, day, 13, 5, 9).getTimeInMillis()));
			return SandboxUtils.getModifiedTime(file).substring(0, 19);
		} finally {
			file.delete();
		}
	}

	/** Around New Year, the year a week belongs to is not always the year of the date. */
	@Test
	public void modifiedTimeUsesCalendarYear() throws Exception {
		assertEquals("2025-12-30 13:05:09", modifiedTime(2025, Calendar.DECEMBER, 30));
		assertEquals("2026-12-31 13:05:09", modifiedTime(2026, Calendar.DECEMBER, 31));
		assertEquals("2027-01-01 13:05:09", modifiedTime(2027, Calendar.JANUARY, 1));
		assertEquals("2026-06-15 13:05:09", modifiedTime(2026, Calendar.JUNE, 15));
	}

	@Test
	public void missingFileHasNoModifiedTime() {
		assertEquals("", SandboxUtils.getModifiedTime(new File("/no/such/file")));
	}
}
