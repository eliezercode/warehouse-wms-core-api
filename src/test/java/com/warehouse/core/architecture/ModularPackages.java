package com.warehouse.core.architecture;

public final class ModularPackages {

	public static final String BASE = "com.warehouse.core";

	public static final String SHARED = "shared";
	public static final String PRODUCT = "product";
	public static final String INVENTORY = "inventory";
	public static final String PICKING = "picking";

	public static final String[] BUSINESS_MODULES = {
			PRODUCT,
			INVENTORY,
			PICKING,
	};

	public static final String[] ALL_MODULES = {
			SHARED,
			PRODUCT,
			INVENTORY,
			PICKING,
	};

	private ModularPackages() {
	}

	public static String moduleRoot(String module) {
		return BASE + "." + module + "..";
	}

	public static String internalPackage(String module) {
		return BASE + "." + module + "..internal..";
	}

	public static String servicePackage(String module) {
		return BASE + "." + module + "..service..";
	}

	public static String webPackage(String module) {
		return BASE + "." + module + "..web..";
	}
}