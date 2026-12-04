package noppes.mpm.constants;

public enum EnumParts {
	HEAD("head"),
	BODY("body"),
	ARMS("arms"),
	LEGS("legs");

	public String name;

	EnumParts(String name) {
		this.name = name;
	}

	public static EnumParts FromName(String name) {
		for (EnumParts e : values()) {
			if (e.name.equals(name))
				return e;
		}
		return null;
	}
}
