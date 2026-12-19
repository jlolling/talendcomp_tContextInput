package de.jlo.talendcomp.context;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import java.io.File;

import org.junit.Before;
import org.junit.Test;

/**
 * Needs test data outside of the project, without them the tests are skipped.
 * Other folder: -Dcontext.testdata=/path/to/testdata/context
 */
public class TestContextLoad {

	private static final String TESTDATA = System.getProperty("context.testdata", "/var/testdata/context");

	@Before
	public void checkTestdata() {
		assumeTrue("No test data in " + TESTDATA, new File(TESTDATA).isDirectory());
	}

	@Test
	public void testContextLoadFilter() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/*.properties", false);
		loader.loadProperties();
		assertEquals(31, loader.countLoadedProperties());
	}

	@Test
	public void testContextLoadFilterPath() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/*.properties", false);
		loader.loadProperties();
		String path = loader.getValueAsString("test_path",false,false);
		assertEquals("path does not match", "c:\\test",  path);
	}

	@Test
	public void testContextCheckMissingFiles() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/missing.properties", false);
		try {
			loader.loadProperties();
			assertTrue("missing file not detected", false);
		} catch (Exception e) {
			assertTrue(true);
		}
	}

	@Test
	public void testContextLoadReplace() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addValueReplacement("{{ph1}}", "ph1-value");
		loader.addValueReplacement("{{ph2}}", "ph2-value");
		loader.addFileFilter(TESTDATA + "/placeholders.properties", false);
		loader.loadProperties();
		String expected = "value ph1-value ph2-value";
		String actual = loader.getValueAsString("key1", false, false);
		assertEquals("Value wrong", expected, actual);
	}

	@Test
	public void testContextLoadDir() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/", false);
		loader.loadProperties();
		for (String n : loader.getVariableNames()) {
			System.out.println(n);
		}
		assertEquals(34, loader.countLoadedProperties());
	}

	@Test
	public void testContextLoadWithIncludes() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/context_includes.properties", false);
		loader.setEnableIncludes(true);
		loader.setIncludeKeyFilter("^file_");
		loader.loadProperties();
		for (String n : loader.getVariableNames()) {
			System.out.println(n);
		}
		assertEquals(20, loader.countLoadedProperties());
	}

	@Test
	public void testContextLoadWithIncludesAndAdditionalVars() throws Exception {
		ContextLoader loader = new ContextLoader();
		loader.addFileFilter(TESTDATA + "/context_includes.properties", false);
		loader.setEnableIncludes(true);
		loader.setIncludeKeyFilter("^file_");
		loader.loadProperties();
		for (String n : loader.getVariableNames()) {
			System.out.println(n);
		}
		loader.addJobContextParameterValue("build_in_1", new Object(), false);
		loader.setupContextParameters();
		assertEquals(20, loader.countLoadedProperties());
		assertEquals(21, loader.countJobContextVars());
	}

}
