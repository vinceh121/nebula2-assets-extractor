package me.vinceh121.n2ae.script;

import java.util.Arrays;
import java.util.Objects;

public class ClassCommandCall implements ICommandCall {
	private CmdPrototype prototype;
	private NOBClazz clazz;
	private Object[] arguments;
	private String reference;

	public ClassCommandCall() {
	}

	public ClassCommandCall(final CmdPrototype prototype, final NOBClazz clazz, final Object[] arguments) {
		this.prototype = prototype;
		this.clazz = clazz;
		this.arguments = arguments;
	}

	public CmdPrototype getPrototype() {
		return this.prototype;
	}

	public void setPrototype(final CmdPrototype prototype) {
		this.prototype = prototype;
	}

	@Override
	public NOBClazz getClazz() {
		return this.clazz;
	}

	public void setClazz(final NOBClazz clazz) {
		this.clazz = clazz;
	}

	public Object[] getArguments() {
		return this.arguments;
	}

	public void setArguments(final Object[] arguments) {
		this.arguments = arguments;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Arrays.deepHashCode(arguments);
		result = prime * result + Objects.hash(clazz, prototype, reference);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ClassCommandCall other = (ClassCommandCall) obj;
		return Arrays.deepEquals(arguments, other.arguments) && Objects.equals(clazz, other.clazz)
				&& Objects.equals(prototype, other.prototype) && Objects.equals(reference, other.reference);
	}

	@Override
	public String toString() {
		return "ClassCommandCall [prototype=" + prototype + ", clazz=" + clazz + ", arguments="
				+ Arrays.toString(arguments) + ", reference=" + reference + "]";
	}
}
