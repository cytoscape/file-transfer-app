package org.cytoscape.file_transfer.internal;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.File;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.cytoscape.work.TaskMonitor;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class URLToSandboxTaskTest {

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private File sandbox;
	private File file;

	@Before
	public void setUp() throws Exception {
		sandbox = folder.newFolder("sandbox");
		file = new File(sandbox, "data.txt");
		write(file, "old");
	}

	@Test
	public void testOverwrite() throws Exception {
		File source = folder.newFile("source.txt");
		write(source, "new");

		download(source, true);

		assertEquals("new", read(file));
		assertArrayEquals(new String[] {"data.txt"}, sandbox.list());
	}

	@Test
	public void testFailedDownloadKeepsFile() throws Exception {
		try {
			download(new File(folder.getRoot(), "missing.txt"), true);
			fail("The download should fail");
		} catch (Exception e) {
			// expected
		}

		assertEquals("old", read(file));
		assertArrayEquals(new String[] {"data.txt"}, sandbox.list());
	}

	@Test
	public void testNoOverwrite() throws Exception {
		File source = folder.newFile("source.txt");
		write(source, "new");
		try {
			download(source, false);
			fail("The file already exists");
		} catch (Exception e) {
			// expected
		}

		assertEquals("old", read(file));
	}

	private void download(File source, boolean overwrite) throws Exception {
		URLToSandboxTask task = new URLToSandboxTask(folder.getRoot());
		task.sandboxName = "sandbox";
		task.fileName = "data.txt";
		task.sourceURL = source.toURI().toString();
		task.overwrite = overwrite;
		task.run((TaskMonitor)Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {TaskMonitor.class},
				(proxy, method, args) -> null));
	}

	private static void write(File file, String text) throws Exception {
		Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
	}

	private static String read(File file) throws Exception {
		return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
	}
}
