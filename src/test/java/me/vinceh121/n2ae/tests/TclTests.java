package me.vinceh121.n2ae.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;

import me.vinceh121.n2ae.script.ClassCommandCall;
import me.vinceh121.n2ae.script.IParser;
import me.vinceh121.n2ae.script.NOBClazz;
import me.vinceh121.n2ae.script.ParseException;
import me.vinceh121.n2ae.script.tcl.TCLParser;

public class TclTests {
	private final ObjectMapper mapper = new ObjectMapper();

	@Test
	public void unquotedString() throws StreamReadException, DatabindException, IOException, ParseException {
		final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
				new TypeReference<Map<String, NOBClazz>>() {
				});

		final IParser tclParser = new TCLParser();
		tclParser.setClassModel(model);
		tclParser.getClassStack().push("nclan");
		tclParser.read("""
				.createandselvehiclewithname j_scout01 j_scout011
				""");

		assertEquals(
				new LinkedList<>(
						List.of(new ClassCommandCall(model.get("nclan").getMethodByName("createandselvehiclewithname"),
								model.get("nclan"),
								new Object[] { "j_scout01", "j_scout011" }))),
				tclParser.getCalls());
	}

	@Test
	public void quotedString() throws StreamReadException, DatabindException, IOException, ParseException {
		final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
				new TypeReference<Map<String, NOBClazz>>() {
				});

		final IParser tclParser = new TCLParser();
		tclParser.setClassModel(model);
		tclParser.getClassStack().push("nclan");
		tclParser.read("""
				.createandselvehiclewithname "j_scout01" "j_scout011"
				""");

		assertEquals(
				new LinkedList<>(
						List.of(new ClassCommandCall(model.get("nclan").getMethodByName("createandselvehiclewithname"),
								model.get("nclan"),
								new Object[] { "j_scout01", "j_scout011" }))),
				tclParser.getCalls());
	}

	@Test
	public void unknownCommandException() {
		assertThrows(ParseException.class, () -> {
			final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
					new TypeReference<Map<String, NOBClazz>>() {
					});

			final IParser tclParser = new TCLParser();
			tclParser.setClassModel(model);
			tclParser.getClassStack().push("nclan");
			tclParser.read("""
					.thismethoddoesnotexist "bla"
					""");
		});
	}

	@Test
	public void ignoreUnknownCommands() throws StreamReadException, DatabindException, IOException, ParseException {
		final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
				new TypeReference<Map<String, NOBClazz>>() {
				});

		final TCLParser tclParser = new TCLParser();
		tclParser.setIgnoreUnknownCommands(true);
		tclParser.setClassModel(model);
		tclParser.getClassStack().push("nclan");
		tclParser.read("""
				.thismethoddoesnotexist "bla"
				""");

		assertTrue(tclParser.getCalls().isEmpty());
	}

	@Test
	public void testMixedStringQuotes() throws StreamReadException, DatabindException, IOException, ParseException {
		final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
				new TypeReference<Map<String, NOBClazz>>() {
				});

		final IParser tclParser = new TCLParser();
		tclParser.setClassModel(model);
		tclParser.getClassStack().push("nclan");
		tclParser.read("""
				.createandselvehiclewithname j_scout01 "j_scout011"
				.createandselvehiclewithname "j_scout01" j_scout011
				""");

		assertEquals(new LinkedList<>(List.of(
				new ClassCommandCall(model.get("nclan").getMethodByName("createandselvehiclewithname"),
						model.get("nclan"),
						new Object[] { "j_scout01", "j_scout011" }),
				new ClassCommandCall(model.get("nclan").getMethodByName("createandselvehiclewithname"),
						model.get("nclan"),
						new Object[] { "j_scout01", "j_scout011" }))),
				tclParser.getCalls());
	}

	@Test
	public void parseEncounter() throws IOException, ParseException {
		final Map<String, NOBClazz> model = this.mapper.readValue(new File("./project-nomads.classmodel.json"),
				new TypeReference<Map<String, NOBClazz>>() {
				});
		final byte[] orig = TclTests.class.getClassLoader().getResourceAsStream("encounter_intro.n").readAllBytes();

		final TCLParser parser = new TCLParser();
		parser.setClassModel(model);
		parser.setIgnoreUnknownCommands(true);

		parser.getClassStack().push("nrealworld");

		parser.setCommandCallListener(call -> {
			if (call instanceof ClassCommandCall c) {
				switch (c.getPrototype().getName()) {
				case "createandselclan":
					parser.getClassStack().push("nclan");
					break;
				case "createandselvehiclewithname":
					parser.getClassStack().push("nvehicle");
					break;
				}
			}
		});

		parser.read(orig);
	}
}
