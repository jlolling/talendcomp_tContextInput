package de.jlo.talendcomp.context;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.talend.core.model.metadata.types.JavaTypesManager;

import de.jlo.talendcomp.javajet.JavaSourceCompiler;
import de.jlo.talendcomp.javajet.JetComponent;
import de.jlo.talendcomp.javajet.mock.FakeNode;
import de.jlo.talendcomp.javajet.mock.FakeProcess;

/**
 * Generates the job code from the templates, compiles it and loads a properties file
 * into typed context variables.
 */
public class TestTemplatesGenerated {

	private static final String[][] VARIABLES = {
			{"v_string", "id_String"}, {"v_int", "id_Integer"}, {"v_long", "id_Long"}, {"v_double", "id_Double"},
			{"v_bd", "id_BigDecimal"}, {"v_bool", "id_Boolean"}, {"v_date", "id_Date"}, {"v_date2", "id_Date"}};

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	/**
	 * Runs the job with the given properties
	 * @return the context variables by name
	 */
	@SuppressWarnings("unchecked")
	private Map<String, Object> runJob(String properties, Map<String, Object> globalMap) throws Exception {
		File file = folder.newFile();
		Files.write(file.toPath(), properties.getBytes(StandardCharsets.ISO_8859_1));
		JetComponent component = JetComponent.load(Paths.get("src/main/components/tContextInput"));
		FakeProcess process = new FakeProcess("context_job");
		StringBuilder fields = new StringBuilder();
		StringBuilder result = new StringBuilder();
		for (String[] v : VARIABLES) {
			process.addContextParameter(v[0], v[1], "");
			fields.append("public ").append(JavaTypesManager.getTypeToGenerate(v[1], true)).append(" ").append(v[0]).append(";\n");
			result.append("result.put(\"").append(v[0]).append("\", context.").append(v[0]).append(");\n");
		}
		FakeNode node = process.addNode(component.createNode("tContextInput_1"));
		node.setParam("LOAD_CONTEXT_FILES", true);
		node.setParam("LOAD_SINGLETON", false); // static, would influence the other tests
		Map<String, String> filter = new HashMap<>();
		filter.put("FILE_FILTER", "\"" + file.getAbsolutePath().replace("\\", "/") + "\"");
		filter.put("IGNORE_MISSING", "false");
		node.addTableRow("CONTEXT_FILE_FILTERS", filter);
		String className = "ContextJob" + System.nanoTime();
		String src = "package jobgen;\n"
				+ "import java.math.BigDecimal;\nimport java.util.List;\n" // Studio adds these imports too
				+ "public class " + className + " implements java.util.function.BiFunction<java.util.Map<String, Object>, Object, java.util.Map<String, Object>> {\n"
				+ "public static class ContextProperties extends java.util.Properties {\n" + fields + "}\n"
				+ "private ContextProperties context = new ContextProperties();\n"
				+ "private String jobName = \"context_job\"; private String jobVersion = \"0.1\"; private String contextStr = \"Default\";\n"
				+ "public java.util.Map<String, Object> apply(java.util.Map<String, Object> globalMap, Object unused) {\n"
				+ "try { return run(globalMap); } catch (Exception e) { throw new RuntimeException(e); }\n}\n"
				+ "private java.util.Map<String, Object> run(java.util.Map<String, Object> globalMap) throws Exception {\n"
				+ component.generate(JetComponent.BEGIN, node) + "\n"
				+ component.generate(JetComponent.END, node) + "\n"
				+ "java.util.Map<String, Object> result = new java.util.HashMap<>();\n" + result
				+ "return result;\n}\n}\n";
		return ((BiFunction<Map<String, Object>, Object, Map<String, Object>>) new JavaSourceCompiler()
				.compile("jobgen." + className, src).getDeclaredConstructor().newInstance()).apply(globalMap, null);
	}

	@Test
	public void testLoadTypedVariables() throws Exception {
		Map<String, Object> globalMap = new HashMap<>();
		Map<String, Object> context = runJob("v_string=1,5\nv_int=42\nv_long=99999999999\nv_double=1.5\nv_bd=0.1\nv_bool=yes\n"
				+ "v_date=dd/MM/yyyy;04/05/2024\nv_date2=2024-12-25 12:30\n", globalMap);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		assertEquals("1,5", context.get("v_string"));
		assertEquals(42, context.get("v_int"));
		assertEquals(99999999999L, context.get("v_long"));
		assertEquals(1.5d, context.get("v_double"));
		assertEquals(new BigDecimal("0.1"), context.get("v_bd"));
		assertEquals(true, context.get("v_bool"));
		assertEquals("2024-05-04 00:00:00", sdf.format(context.get("v_date")));
		assertEquals("2024-12-25 12:30:00", sdf.format(context.get("v_date2")));
		assertEquals(true, globalMap.get("tContextInput_1_CONTEXT_LOADED"));
		assertNull(globalMap.get("tContextInput_1_ERROR_MESSAGE"));
	}

	private void assertFails(String name, String value) {
		Map<String, Object> globalMap = new HashMap<>();
		assertThrows(name + "=" + value, RuntimeException.class, () -> runJob(name + "=" + value + "\n", globalMap));
		String message = (String) globalMap.get("tContextInput_1_ERROR_MESSAGE");
		assertTrue("ERROR_MESSAGE: " + message, message != null && message.contains(name) && message.contains(value));
	}

	@Test
	public void testWrongValuesFail() {
		assertFails("v_int", "12abc");
		assertFails("v_int", "99999999999");
		assertFails("v_double", "1,5");
		assertFails("v_bd", "abc");
		assertFails("v_date", "31.02.2024");
	}

}
