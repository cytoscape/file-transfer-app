package org.cytoscape.file_transfer.internal;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.util.GregorianCalendar;
import java.util.Locale;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SandboxUtilsTest {

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	/** In the US, December 31, 2026 is in the first week of 2027. In Germany, January 1, 2027 is in the last week of 2026. */
	@Test
	public void testModifiedTimeAroundNewYear() throws Exception {
		Locale defaultLocale = Locale.getDefault();
		try {
			File file = folder.newFile("file.txt");
			for (Locale locale : new Locale[] {Locale.US, Locale.GERMANY}) {
				Locale.setDefault(locale);
				file.setLastModified(new GregorianCalendar(2026, 11, 31, 13, 14, 15).getTimeInMillis());
				assertEquals("2026-12-31 13:14:15.0000", SandboxUtils.getModifiedTime(file));
				file.setLastModified(new GregorianCalendar(2027, 0, 1, 13, 14, 15).getTimeInMillis());
				assertEquals("2027-01-01 13:14:15.0000", SandboxUtils.getModifiedTime(file));
			}
		} finally {
			Locale.setDefault(defaultLocale);
		}
	}
}
